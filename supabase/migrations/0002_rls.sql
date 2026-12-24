-- ============================================================================
-- Pathshala — 0002_rls.sql
-- Row Level Security + safe views + RPCs. Run SECOND, right after 0001.
--
-- Security model (read before changing anything):
--   * The anon key in the app is public by design; RLS below is the wall.
--     The service_role key must NEVER be in the app or this repo.
--   * VIDEO/PDF LINKS: RLS is row-level, it cannot hide a column. So
--     students list classes through public.class_catalog (a view with NO
--     link columns), and the base classes table is readable only by
--     admin / enrolled students / free-preview rows. The actual link is
--     handed out by get_class_access() only after an enrollment check.
--   * MCQ ANSWERS: base questions table is admin-only. Students read
--     public.questions_public (no correct_index, no explanation), and
--     scoring happens server-side in submit_attempt(); the review with
--     correct answers is returned only AFTER submit. Score = correct
--     count, no negative marking.
--   * EXAM TIMER: attempts.started_at is server time; submit_attempt()
--     rejects answers after started_at + duration (+120s grace), so
--     changing the phone clock does nothing.
--   * PAYMENTS: a student can only insert a 'pending' payment for
--     themselves with amount = course price; trx_id is UNIQUE. Only
--     admin can approve/reject (approve_payment / reject_payment RPCs),
--     and approval is what creates the enrollment. A future payment
--     gateway callback must run server-side (Edge Function,
--     service_role) — never trust a client saying "paid".
--   * PROFILES: auto-created on signup with role 'student'. A trigger
--     blocks role/id changes by non-admins, so a student cannot promote
--     themselves even though they may update their own name/phone/stage.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Helpers (security definer so policies can check without RLS recursion;
-- they only ever answer about the CALLER, auth.uid()).
-- ----------------------------------------------------------------------------
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1 from public.profiles
    where id = auth.uid() and role = 'admin'
  );
$$;

create or replace function public.is_enrolled(p_course_id uuid)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1 from public.enrollments
    where student_id = auth.uid()
      and course_id = p_course_id
      and status = 'active'
      and (expires_at is null or expires_at > now())
  );
$$;

-- ----------------------------------------------------------------------------
-- Profile auto-create on signup (email / Google; phone later) + role guard
-- ----------------------------------------------------------------------------
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, role, name, phone, stage)
  values (
    new.id,
    'student',
    coalesce(new.raw_user_meta_data ->> 'name',
             new.raw_user_meta_data ->> 'full_name', ''),
    case when new.raw_user_meta_data ->> 'phone' ~ '^01[0-9]{9}$'
         then new.raw_user_meta_data ->> 'phone' end,
    case when new.raw_user_meta_data ->> 'stage'
              in ('ssc', 'hsc', 'admission', 'other')
         then new.raw_user_meta_data ->> 'stage' else 'other' end
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

create or replace function public.guard_profile_role()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if new.id <> old.id then
    raise exception 'profile id cannot be changed';
  end if;
  -- auth.uid() is null only for direct DB access (SQL Editor / service
  -- role), never for app requests — that path stays allowed so the owner
  -- can promote the first admin from the dashboard.
  if new.role <> old.role
     and auth.uid() is not null
     and not public.is_admin()
     and coalesce(auth.role(), '') <> 'service_role' then
    raise exception 'only admin can change role';
  end if;
  return new;
end;
$$;

drop trigger if exists profiles_guard_role on public.profiles;
create trigger profiles_guard_role
  before update on public.profiles
  for each row execute function public.guard_profile_role();

-- ----------------------------------------------------------------------------
-- Enable RLS everywhere
-- ----------------------------------------------------------------------------
alter table public.profiles       enable row level security;
alter table public.courses        enable row level security;
alter table public.chapters       enable row level security;
alter table public.classes        enable row level security;
alter table public.enrollments    enable row level security;
alter table public.payments       enable row level security;
alter table public.exams          enable row level security;
alter table public.questions      enable row level security;
alter table public.exam_questions enable row level security;
alter table public.attempts       enable row level security;
alter table public.notices        enable row level security;
alter table public.class_progress enable row level security;
alter table public.device_tokens  enable row level security;

-- ----------------------------------------------------------------------------
-- profiles: read/update own (role guarded by trigger), admin reads/updates all
-- ----------------------------------------------------------------------------
drop policy if exists profiles_select on public.profiles;
create policy profiles_select on public.profiles
  for select to authenticated
  using (id = auth.uid() or public.is_admin());

drop policy if exists profiles_update on public.profiles;
create policy profiles_update on public.profiles
  for update to authenticated
  using (id = auth.uid() or public.is_admin())
  with check (id = auth.uid() or public.is_admin());
-- no insert/delete policy: rows come from the signup trigger only.

-- ----------------------------------------------------------------------------
-- courses / chapters / exams / notices: published readable, admin writes
-- ----------------------------------------------------------------------------
drop policy if exists courses_select on public.courses;
create policy courses_select on public.courses
  for select to authenticated
  using (published or public.is_admin());

drop policy if exists courses_write on public.courses;
create policy courses_write on public.courses
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

drop policy if exists chapters_select on public.chapters;
create policy chapters_select on public.chapters
  for select to authenticated
  using (
    public.is_admin()
    or exists (select 1 from public.courses c
               where c.id = chapters.course_id and c.published)
  );

drop policy if exists chapters_write on public.chapters;
create policy chapters_write on public.chapters
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

drop policy if exists exams_select on public.exams;
create policy exams_select on public.exams
  for select to authenticated
  using (published or public.is_admin());

drop policy if exists exams_write on public.exams;
create policy exams_write on public.exams
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

drop policy if exists notices_select on public.notices;
create policy notices_select on public.notices
  for select to authenticated
  using (published or public.is_admin());

drop policy if exists notices_write on public.notices;
create policy notices_write on public.notices
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

-- ----------------------------------------------------------------------------
-- classes base table: rows (WITH links) only for admin, free-preview, or
-- enrolled students. Everyone else uses class_catalog view (no links).
-- ----------------------------------------------------------------------------
drop policy if exists classes_select on public.classes;
create policy classes_select on public.classes
  for select to authenticated
  using (
    public.is_admin()
    or (published and (is_free_preview or public.is_enrolled(course_id)))
  );

drop policy if exists classes_write on public.classes;
create policy classes_write on public.classes
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

-- ----------------------------------------------------------------------------
-- enrollments: read own, write admin/RPC only
-- ----------------------------------------------------------------------------
drop policy if exists enrollments_select on public.enrollments;
create policy enrollments_select on public.enrollments
  for select to authenticated
  using (student_id = auth.uid() or public.is_admin());

drop policy if exists enrollments_write on public.enrollments;
create policy enrollments_write on public.enrollments
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

-- ----------------------------------------------------------------------------
-- payments: student inserts own pending payment (amount must equal the
-- course price); only admin updates/deletes (approval via RPC below).
-- ----------------------------------------------------------------------------
drop policy if exists payments_select on public.payments;
create policy payments_select on public.payments
  for select to authenticated
  using (student_id = auth.uid() or public.is_admin());

drop policy if exists payments_insert on public.payments;
create policy payments_insert on public.payments
  for insert to authenticated
  with check (
    student_id = auth.uid()
    and status = 'pending'
    and reviewed_by is null
    and reviewed_at is null
    and reject_reason is null
    and (method not in ('bkash', 'nagad', 'rocket')
         or sender_number is not null)
    and amount = (select price from public.courses
                  where id = payments.course_id and published)
  );

drop policy if exists payments_write on public.payments;
create policy payments_write on public.payments
  for update to authenticated
  using (public.is_admin()) with check (public.is_admin());

drop policy if exists payments_delete on public.payments;
create policy payments_delete on public.payments
  for delete to authenticated
  using (public.is_admin());

-- ----------------------------------------------------------------------------
-- questions / exam_questions base tables: ADMIN ONLY.
-- Students use questions_public view; answers come back after submit.
-- ----------------------------------------------------------------------------
drop policy if exists questions_admin on public.questions;
create policy questions_admin on public.questions
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

drop policy if exists exam_questions_admin on public.exam_questions;
create policy exam_questions_admin on public.exam_questions
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

-- ----------------------------------------------------------------------------
-- attempts: read own; insert/update ONLY through start/submit RPCs
-- (no insert/update policy, and grants below remove direct writes).
-- ----------------------------------------------------------------------------
drop policy if exists attempts_select on public.attempts;
create policy attempts_select on public.attempts
  for select to authenticated
  using (student_id = auth.uid() or public.is_admin());

-- ----------------------------------------------------------------------------
-- class_progress / device_tokens: own rows only
-- ----------------------------------------------------------------------------
drop policy if exists class_progress_own on public.class_progress;
create policy class_progress_own on public.class_progress
  for all to authenticated
  using (student_id = auth.uid() or public.is_admin())
  with check (student_id = auth.uid());

drop policy if exists device_tokens_own on public.device_tokens;
create policy device_tokens_own on public.device_tokens
  for all to authenticated
  using (student_id = auth.uid() or public.is_admin())
  with check (student_id = auth.uid());

-- ----------------------------------------------------------------------------
-- Safe views (owner-run, so they must filter explicitly; NO secret columns)
-- ----------------------------------------------------------------------------

-- Class listing for every logged-in student, locked classes included,
-- but video_url/pdf_url are NOT in this view at all.
create or replace view public.class_catalog as
select
  cl.id,
  cl.course_id,
  cl.chapter_id,
  ch.title as chapter_title,
  cl.title,
  cl.type,
  cl.teacher_name,
  cl.duration_sec,
  cl.page_count,
  cl.question_count,
  cl.is_free_preview,
  cl.is_live,
  cl.live_at,
  cl.live_schedule_label,
  cl.sort_order,
  (cl.video_url is not null) as has_video,
  (cl.pdf_url   is not null) as has_pdf
from public.classes cl
join public.chapters ch on ch.id = cl.chapter_id
join public.courses  co on co.id = cl.course_id
where public.is_admin() or (cl.published and co.published);

-- Exam questions WITHOUT correct_index/explanation. Scheduled exams only
-- open 5 minutes before starts_at, so questions cannot be harvested early.
create or replace view public.questions_public as
select
  eq.exam_id,
  q.id as question_id,
  eq.sort_order,
  q.text,
  q.options,
  q.tag
from public.exam_questions eq
join public.questions q on q.id = eq.question_id
join public.exams     e on e.id = eq.exam_id
where public.is_admin()
   or (e.published
       and (e.starts_at is null
            or now() >= e.starts_at - interval '5 minutes'));

-- Merit list: best submitted score per student per exam. Names only,
-- no phone/email. Score = correct count (no negative marking).
create or replace view public.exam_merit as
select
  b.exam_id,
  b.student_id,
  p.name as student_name,
  b.score,
  b.total_marks,
  rank() over (partition by b.exam_id order by b.score desc) as rank
from (
  select exam_id, student_id, max(score) as score,
         max(total_marks) as total_marks
  from public.attempts
  where submitted_at is not null
  group by exam_id, student_id
) b
join public.profiles p on p.id = b.student_id;

-- ----------------------------------------------------------------------------
-- RPCs
-- ----------------------------------------------------------------------------

-- Hand out a class link only to admin / free-preview / enrolled students.
create or replace function public.get_class_access(p_class_id uuid)
returns jsonb
language plpgsql
stable
security definer
set search_path = public
as $$
declare
  v_class public.classes%rowtype;
  v_allowed boolean;
begin
  if auth.uid() is null then
    raise exception 'not_authenticated';
  end if;

  select * into v_class from public.classes where id = p_class_id;
  if not found then
    return jsonb_build_object('allowed', false, 'reason', 'not_found');
  end if;

  v_allowed := public.is_admin()
    or (v_class.published
        and (v_class.is_free_preview or public.is_enrolled(v_class.course_id)));

  if not v_allowed then
    return jsonb_build_object('allowed', false, 'reason', 'not_enrolled');
  end if;

  return jsonb_build_object(
    'allowed', true,
    'type', v_class.type,
    'video_url', v_class.video_url,
    'pdf_url', v_class.pdf_url,
    'is_live', v_class.is_live,
    'live_at', v_class.live_at
  );
end;
$$;

-- Enroll in a free (price = 0) course without payment.
create or replace function public.enroll_free_course(p_course_id uuid)
returns uuid
language plpgsql
security definer
set search_path = public
as $$
declare
  v_course public.courses%rowtype;
  v_id uuid;
begin
  if auth.uid() is null then
    raise exception 'not_authenticated';
  end if;

  select * into v_course from public.courses
  where id = p_course_id and published;
  if not found then
    raise exception 'course_not_found';
  end if;
  if v_course.price <> 0 then
    raise exception 'course_not_free';
  end if;

  insert into public.enrollments (student_id, course_id, status, expires_at)
  values (
    auth.uid(), p_course_id, 'active',
    case when v_course.validity_days is null then null
         else now() + make_interval(days => v_course.validity_days) end
  )
  on conflict (student_id, course_id)
  do update set status = 'active',
                expires_at = excluded.expires_at
  returning id into v_id;

  return v_id;
end;
$$;

-- Admin approves a manual payment -> enrollment becomes active.
create or replace function public.approve_payment(p_payment_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_payment public.payments%rowtype;
  v_validity_days integer;
begin
  if not public.is_admin() then
    raise exception 'admin_only';
  end if;

  select * into v_payment from public.payments
  where id = p_payment_id for update;
  if not found then
    raise exception 'payment_not_found';
  end if;
  if v_payment.status = 'approved' then
    return jsonb_build_object('status', 'approved', 'already', true);
  end if;

  update public.payments
  set status = 'approved', reviewed_by = auth.uid(),
      reviewed_at = now(), reject_reason = null
  where id = p_payment_id;

  select validity_days into v_validity_days
  from public.courses where id = v_payment.course_id;

  insert into public.enrollments (student_id, course_id, status, expires_at)
  values (
    v_payment.student_id, v_payment.course_id, 'active',
    case when v_validity_days is null then null
         else now() + make_interval(days => v_validity_days) end
  )
  on conflict (student_id, course_id)
  do update set status = 'active',
                enrolled_at = now(),
                expires_at = excluded.expires_at;

  return jsonb_build_object('status', 'approved', 'already', false);
end;
$$;

create or replace function public.reject_payment(p_payment_id uuid, p_reason text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.is_admin() then
    raise exception 'admin_only';
  end if;

  update public.payments
  set status = 'rejected', reviewed_by = auth.uid(),
      reviewed_at = now(), reject_reason = p_reason
  where id = p_payment_id and status = 'pending';

  if not found then
    raise exception 'payment_not_pending';
  end if;

  return jsonb_build_object('status', 'rejected');
end;
$$;

-- Start an exam attempt. Server stamps started_at; the app shows the
-- countdown from the returned deadline, but the server enforces it.
create or replace function public.start_attempt(p_exam_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_exam public.exams%rowtype;
  v_attempt public.attempts%rowtype;
begin
  if auth.uid() is null then
    raise exception 'not_authenticated';
  end if;

  select * into v_exam from public.exams
  where id = p_exam_id and (published or public.is_admin());
  if not found then
    raise exception 'exam_not_found';
  end if;
  if v_exam.starts_at is not null
     and now() < v_exam.starts_at - interval '5 minutes' then
    raise exception 'exam_not_started';
  end if;
  if v_exam.ends_at is not null and now() > v_exam.ends_at then
    raise exception 'exam_closed';
  end if;

  -- One submitted attempt for live/model exams (practice can repeat).
  if v_exam.kind <> 'practice' and exists (
    select 1 from public.attempts
    where student_id = auth.uid() and exam_id = p_exam_id
      and submitted_at is not null
  ) then
    raise exception 'already_attempted';
  end if;

  -- Resume the open attempt instead of creating a new one, so restarting
  -- the exam cannot reset the server-side timer.
  select * into v_attempt from public.attempts
  where student_id = auth.uid() and exam_id = p_exam_id
    and submitted_at is null
  order by started_at desc
  limit 1;

  if found then
    return jsonb_build_object(
      'attempt_id', v_attempt.id,
      'started_at', v_attempt.started_at,
      'deadline', v_attempt.started_at
                  + make_interval(mins => v_exam.duration_minutes),
      'duration_minutes', v_exam.duration_minutes,
      'total_marks', v_attempt.total_marks,
      'resumed', true
    );
  end if;

  insert into public.attempts (student_id, exam_id, total_marks)
  values (auth.uid(), p_exam_id, v_exam.total_marks)
  returning * into v_attempt;

  return jsonb_build_object(
    'attempt_id', v_attempt.id,
    'started_at', v_attempt.started_at,
    'deadline', v_attempt.started_at
                + make_interval(mins => v_exam.duration_minutes),
    'duration_minutes', v_exam.duration_minutes,
    'total_marks', v_exam.total_marks
  );
end;
$$;

-- Submit answers: {"<question_id>": <chosen_index>, ...}
-- Score = correct count ONLY (no negative marking). Correct answers and
-- explanations are returned in 'review' only now, after submit.
create or replace function public.submit_attempt(p_attempt_id uuid, p_answers jsonb)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_attempt public.attempts%rowtype;
  v_duration integer;
  v_score integer;
  v_review jsonb;
begin
  if auth.uid() is null then
    raise exception 'not_authenticated';
  end if;
  if p_answers is null or jsonb_typeof(p_answers) <> 'object' then
    raise exception 'answers_must_be_object';
  end if;

  select * into v_attempt from public.attempts
  where id = p_attempt_id and student_id = auth.uid() for update;
  if not found then
    raise exception 'attempt_not_found';
  end if;
  if v_attempt.submitted_at is not null then
    raise exception 'already_submitted';
  end if;

  select duration_minutes into v_duration
  from public.exams where id = v_attempt.exam_id;

  -- server-side timer: duration + 120s network grace
  if now() > v_attempt.started_at
             + make_interval(mins => v_duration)
             + interval '120 seconds' then
    raise exception 'exam_time_over';
  end if;

  select count(*) into v_score
  from public.exam_questions eq
  join public.questions q on q.id = eq.question_id
  where eq.exam_id = v_attempt.exam_id
    and p_answers ->> q.id::text = q.correct_index::text;

  update public.attempts
  set answers = p_answers, score = v_score, submitted_at = now()
  where id = p_attempt_id;

  select coalesce(jsonb_agg(
           jsonb_build_object(
             'question_id', q.id,
             'sort_order', eq.sort_order,
             'chosen_index',
               case when p_answers ->> q.id::text ~ '^[0-9]+$'
                    then (p_answers ->> q.id::text)::integer end,
             'correct_index', q.correct_index,
             'explanation', q.explanation
           ) order by eq.sort_order), '[]'::jsonb)
    into v_review
  from public.exam_questions eq
  join public.questions q on q.id = eq.question_id
  where eq.exam_id = v_attempt.exam_id;

  return jsonb_build_object(
    'score', v_score,
    'total_marks', v_attempt.total_marks,
    'review', v_review
  );
end;
$$;

-- ----------------------------------------------------------------------------
-- Grants. Nothing for anon (app requires login; phone OTP is UI-only for
-- now). Direct writes to attempts are removed — RPCs only.
-- ----------------------------------------------------------------------------
revoke all on all tables in schema public from anon;
revoke all on public.class_catalog, public.questions_public, public.exam_merit
  from anon;

grant select, update on public.profiles to authenticated;
grant select, insert, update, delete on
  public.courses, public.chapters, public.classes,
  public.enrollments, public.payments,
  public.exams, public.questions, public.exam_questions,
  public.notices, public.class_progress, public.device_tokens
  to authenticated;
grant select on public.attempts to authenticated;
revoke insert, update, delete on public.attempts from authenticated;

grant select on public.class_catalog, public.questions_public, public.exam_merit
  to authenticated;

grant all on all tables in schema public to service_role;

revoke execute on function
  public.is_admin(),
  public.is_enrolled(uuid),
  public.get_class_access(uuid),
  public.enroll_free_course(uuid),
  public.approve_payment(uuid),
  public.reject_payment(uuid, text),
  public.start_attempt(uuid),
  public.submit_attempt(uuid, jsonb)
  from public, anon;

grant execute on function
  public.is_admin(),
  public.is_enrolled(uuid),
  public.get_class_access(uuid),
  public.enroll_free_course(uuid),
  public.approve_payment(uuid),
  public.reject_payment(uuid, text),
  public.start_attempt(uuid),
  public.submit_attempt(uuid, jsonb)
  to authenticated;
