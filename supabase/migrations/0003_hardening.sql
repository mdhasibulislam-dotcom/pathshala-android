-- ============================================================================
-- Pathshala — 0003_hardening.sql
-- Security hardening after live-round review. Run THIRD, after 0002.
-- Idempotent: safe to re-run.
--
-- What changes:
--   1. Base `classes` table becomes ADMIN-ONLY for SELECT. Before this,
--      enrolled / free-preview students could query PostgREST directly
--      (classes?select=video_url,pdf_url) and bulk-harvest links,
--      bypassing get_class_access(). Students now only ever read
--      class_catalog (no link columns) + get_class_access() RPC.
--      class_catalog is an owner-run view (security_invoker = false)
--      with explicit published filters, so it keeps working.
--   2. questions_public is no longer directly selectable. Questions are
--      served only by get_exam_questions(), which requires an OPEN
--      (unsubmitted, unexpired) attempt for that exam — so the question
--      bank cannot be harvested without starting the exam.
--   3. start_attempt() auto-closes expired open attempts (marked
--      expired, excluded from merit and from the one-attempt rule), so
--      an abandoned attempt no longer bricks the exam; practice can
--      repeat. It also checks course enrollment for course exams and
--      caps the deadline at ends_at.
--   4. set_exam_questions() replaces an exam's question set atomically
--      (delete + insert + total_marks sync in one transaction).
--   5. questions.correct_index must point inside options.
-- Score stays correct-count only — no negative marking anywhere.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. classes base table: SELECT admin-only (writes already admin-only).
-- ----------------------------------------------------------------------------
drop policy if exists classes_select on public.classes;
create policy classes_select on public.classes
  for select to authenticated
  using (public.is_admin());

-- class_catalog stays owner-run so students can list classes (without
-- link columns) even though the base table is now admin-only. The view
-- body filters published course/class explicitly; is_admin() inside it
-- still answers about the caller via auth.uid().
alter view public.class_catalog set (security_invoker = false);
revoke all on public.class_catalog from anon;
grant select on public.class_catalog to authenticated;

-- get_class_access() is already security definer; restate it unchanged
-- so this file is self-contained proof the RPC path still works.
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

-- ----------------------------------------------------------------------------
-- 2. Questions only through get_exam_questions() with an open attempt.
-- ----------------------------------------------------------------------------
revoke all on public.questions_public from anon, authenticated;

create or replace function public.get_exam_questions(p_exam_id uuid)
returns table (
  question_id uuid,
  sort_order  integer,
  text        text,
  options     jsonb,
  tag         text
)
language plpgsql
stable
security definer
set search_path = public
as $$
declare
  v_exam public.exams%rowtype;
begin
  if auth.uid() is null then
    raise exception 'not_authenticated';
  end if;

  select * into v_exam from public.exams where id = p_exam_id;
  if not found or (not v_exam.published and not public.is_admin()) then
    raise exception 'exam_not_found';
  end if;

  if not public.is_admin() then
    -- Scheduled exams stay hidden until 5 minutes before starts_at.
    if v_exam.starts_at is not null
       and now() < v_exam.starts_at - interval '5 minutes' then
      raise exception 'exam_not_started';
    end if;
    -- Caller must hold an open, unexpired attempt for THIS exam.
    if not exists (
      select 1 from public.attempts a
      where a.student_id = auth.uid()
        and a.exam_id = p_exam_id
        and a.submitted_at is null
        and now() < least(
              a.started_at + make_interval(mins => v_exam.duration_minutes),
              coalesce(v_exam.ends_at, 'infinity'::timestamptz)
            )
    ) then
      raise exception 'no_open_attempt';
    end if;
  end if;

  return query
  select q.id, eq.sort_order, q.text, q.options, q.tag
  from public.exam_questions eq
  join public.questions q on q.id = eq.question_id
  where eq.exam_id = p_exam_id
  order by eq.sort_order;
end;
$$;

-- ----------------------------------------------------------------------------
-- 3. Expired-attempt handling + enrollment check in start_attempt().
--    `expired` marks attempts auto-closed after their deadline: they do
--    not count as the one allowed live/model attempt and stay out of
--    the merit list.
-- ----------------------------------------------------------------------------
alter table public.attempts
  add column if not exists expired boolean not null default false;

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
  where submitted_at is not null and not expired
  group by exam_id, student_id
) b
join public.profiles p on p.id = b.student_id;

alter view public.exam_merit set (security_invoker = false);
revoke all on public.exam_merit from anon;
grant select on public.exam_merit to authenticated;

create or replace function public.start_attempt(p_exam_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_exam public.exams%rowtype;
  v_attempt public.attempts%rowtype;
  v_deadline timestamptz;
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

  -- Course exams require an active enrollment (free or paid).
  if v_exam.course_id is not null
     and not public.is_admin()
     and not public.is_enrolled(v_exam.course_id) then
    raise exception 'not_enrolled';
  end if;

  -- Auto-close open attempts whose deadline has passed, so an abandoned
  -- attempt never bricks the exam (practice repeat / fresh start works).
  update public.attempts a
  set submitted_at = now(),
      expired = true,
      score = coalesce(a.score, 0)
  where a.student_id = auth.uid()
    and a.exam_id = p_exam_id
    and a.submitted_at is null
    and now() >= least(
          a.started_at + make_interval(mins => v_exam.duration_minutes),
          coalesce(v_exam.ends_at, 'infinity'::timestamptz)
        );

  -- One genuinely submitted attempt for live/model exams (practice can
  -- repeat; auto-expired attempts do not consume the one attempt).
  if v_exam.kind <> 'practice' and exists (
    select 1 from public.attempts
    where student_id = auth.uid() and exam_id = p_exam_id
      and submitted_at is not null and not expired
  ) then
    raise exception 'already_attempted';
  end if;

  -- Resume the still-open attempt instead of creating a new one, so
  -- restarting the exam cannot reset the server-side timer.
  select * into v_attempt from public.attempts
  where student_id = auth.uid() and exam_id = p_exam_id
    and submitted_at is null
  order by started_at desc
  limit 1;

  if not found then
    insert into public.attempts (student_id, exam_id, total_marks)
    values (auth.uid(), p_exam_id, v_exam.total_marks)
    returning * into v_attempt;
  end if;

  v_deadline := least(
    v_attempt.started_at + make_interval(mins => v_exam.duration_minutes),
    coalesce(v_exam.ends_at, 'infinity'::timestamptz)
  );

  return jsonb_build_object(
    'attempt_id', v_attempt.id,
    'started_at', v_attempt.started_at,
    'deadline', v_deadline,
    'duration_minutes', v_exam.duration_minutes,
    'total_marks', v_attempt.total_marks,
    'resumed', v_attempt.started_at < now() - interval '5 seconds'
  );
end;
$$;

-- ----------------------------------------------------------------------------
-- 4. Atomic exam-question replacement (admin only). total_marks follows
--    the attached count; 0 questions keeps total_marks at the >= 1 floor
--    the exams check constraint requires.
-- ----------------------------------------------------------------------------
create or replace function public.set_exam_questions(
  p_exam_id uuid,
  p_question_ids uuid[]
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_count integer;
begin
  if not public.is_admin() then
    raise exception 'admin_only';
  end if;
  if not exists (select 1 from public.exams where id = p_exam_id) then
    raise exception 'exam_not_found';
  end if;

  -- De-duplicate while preserving the admin's chosen order.
  with deduped as (
    select qid, min(ord) as ord
    from unnest(coalesce(p_question_ids, array[]::uuid[]))
         with ordinality as t(qid, ord)
    group by qid
  )
  select count(*) into v_count from deduped;

  delete from public.exam_questions where exam_id = p_exam_id;

  insert into public.exam_questions (exam_id, question_id, sort_order)
  select p_exam_id, qid, (ord - 1)::integer
  from (
    select qid, min(ord) as ord
    from unnest(coalesce(p_question_ids, array[]::uuid[]))
         with ordinality as t(qid, ord)
    group by qid
  ) d;

  update public.exams
  set total_marks = greatest(v_count, 1)
  where id = p_exam_id;

  return jsonb_build_object(
    'exam_id', p_exam_id,
    'question_count', v_count,
    'total_marks', greatest(v_count, 1)
  );
end;
$$;

-- ----------------------------------------------------------------------------
-- 5. correct_index must point inside the options array.
-- ----------------------------------------------------------------------------
do $$
begin
  if not exists (
    select 1 from pg_constraint
    where conname = 'questions_correct_index_in_range'
      and conrelid = 'public.questions'::regclass
  ) then
    alter table public.questions
      add constraint questions_correct_index_in_range
      check (correct_index < jsonb_array_length(options));
  end if;
end $$;

-- ----------------------------------------------------------------------------
-- Grants for the new/changed RPCs. Nothing for anon.
-- ----------------------------------------------------------------------------
revoke execute on function
  public.get_class_access(uuid),
  public.get_exam_questions(uuid),
  public.start_attempt(uuid),
  public.set_exam_questions(uuid, uuid[])
  from public, anon;

grant execute on function
  public.get_class_access(uuid),
  public.get_exam_questions(uuid),
  public.start_attempt(uuid),
  public.set_exam_questions(uuid, uuid[])
  to authenticated;

-- ----------------------------------------------------------------------------
-- 6. Payment review is pending-only. Before this, approve_payment()
--    could approve an already-REJECTED payment. Now both approve and
--    reject refuse anything that is not still 'pending' (approving an
--    already-approved payment stays a harmless no-op).
-- ----------------------------------------------------------------------------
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
  if v_payment.status <> 'pending' then
    raise exception 'payment_not_pending';
  end if;

  update public.payments
  set status = 'approved', reviewed_by = auth.uid(),
      reviewed_at = now(), reject_reason = null
  where id = p_payment_id and status = 'pending';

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

revoke execute on function
  public.approve_payment(uuid),
  public.reject_payment(uuid, text)
  from public, anon;
grant execute on function
  public.approve_payment(uuid),
  public.reject_payment(uuid, text)
  to authenticated;

-- ----------------------------------------------------------------------------
-- 7. app_settings: admin-set payment receiver numbers shown at checkout.
--    Only the two receiver-number keys can exist; logged-in students may
--    read them (checkout needs them), only admin may write. No number
--    is seeded — unset means the app honestly says to ask the admin.
-- ----------------------------------------------------------------------------
create table if not exists public.app_settings (
  key        text primary key
             check (key in ('bkash_receiver', 'nagad_receiver')),
  value      text not null default ''
             check (value = '' or value ~ '^01[0-9]{9}$'),
  updated_at timestamptz not null default now(),
  updated_by uuid
);

alter table public.app_settings enable row level security;

drop policy if exists app_settings_select on public.app_settings;
create policy app_settings_select on public.app_settings
  for select to authenticated
  using (key in ('bkash_receiver', 'nagad_receiver'));

drop policy if exists app_settings_write on public.app_settings;
create policy app_settings_write on public.app_settings
  for all to authenticated
  using (public.is_admin()) with check (public.is_admin());

revoke all on public.app_settings from anon;
grant select, insert, update, delete on public.app_settings to authenticated;
grant all on public.app_settings to service_role;
