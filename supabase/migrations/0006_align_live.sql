-- ============================================================================
-- Pathshala — 0006_align_live.sql
-- Aligns the LIVE database (whose first schema apply was transcribed
-- with different columns than repo 0001) to what the app + demo
-- content actually select/insert. This mismatch was the real root
-- cause of "course add fails" + "data load error" on Sir's phone.
--
-- APPLY ORDER (parent): 0006_align_live -> demo_content ->
-- 0005_thumbnails (columns+bucket) -> demo_thumbnails.
-- Idempotent: safe to re-run. Nothing is dropped except two check
-- constraints that reject app values (replaced with wider ones) and
-- NOT NULL on courses.validity_days / payments.transaction_id.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- courses: app needs teacher_name/short_name/description/validity_label;
-- live-only NOT NULL columns get defaults so app inserts never fail.
-- ----------------------------------------------------------------------------
alter table public.courses add column if not exists teacher_name   text not null default '';
alter table public.courses add column if not exists short_name     text not null default '';
alter table public.courses add column if not exists description    text not null default '';
alter table public.courses add column if not exists validity_label text not null default '';
alter table public.courses add column if not exists thumbnail_url  text not null default '';

alter table public.courses alter column subtitle       set default '';
alter table public.courses alter column stage          set default 'other';
alter table public.courses alter column subject        set default '';
alter table public.courses alter column category       set default 'admission';
alter table public.courses alter column board          set default '';
alter table public.courses alter column price          set default 0;
alter table public.courses alter column old_price      set default 0;
alter table public.courses alter column rating         set default 0;
alter table public.courses alter column students       set default 0;
alter table public.courses alter column gradient_start set default '#0B6E4F';
alter table public.courses alter column gradient_end   set default '#14532D';
alter table public.courses alter column published      set default false;
alter table public.courses alter column sort_order     set default 0;
-- App/demo insert NULL validity_days for lifetime courses.
alter table public.courses alter column validity_days drop not null;

-- Category check on live may not include app values (admission/hsc/ssc/free).
do $$
declare c record;
begin
  for c in
    select conname from pg_constraint
    where conrelid = 'public.courses'::regclass and contype = 'c'
      and pg_get_constraintdef(oid) ilike '%category%'
  loop
    execute format('alter table public.courses drop constraint %I', c.conname);
  end loop;
  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.courses'::regclass
      and conname = 'courses_category_app_check'
  ) then
    alter table public.courses add constraint courses_category_app_check
      check (category in ('admission', 'hsc', 'ssc', 'free'));
  end if;
end $$;

-- ----------------------------------------------------------------------------
-- classes: app/demo type values are video/pdf/mcq; live check only had
-- recorded/live/pdf/note/exam/solve. Widen, keep old values valid.
-- ----------------------------------------------------------------------------
alter table public.classes add column if not exists thumbnail_url text not null default '';
alter table public.classes alter column teacher_name        set default '';
alter table public.classes alter column duration_sec        set default 0;
alter table public.classes alter column page_count          set default 0;
alter table public.classes alter column question_count      set default 0;
alter table public.classes alter column is_free_preview     set default false;
alter table public.classes alter column is_live             set default false;
alter table public.classes alter column live_schedule_label set default '';
alter table public.classes alter column published           set default true;
alter table public.classes alter column sort_order          set default 0;

do $$
declare c record;
begin
  for c in
    select conname from pg_constraint
    where conrelid = 'public.classes'::regclass and contype = 'c'
      and pg_get_constraintdef(oid) ilike '%recorded%'
  loop
    execute format('alter table public.classes drop constraint %I', c.conname);
  end loop;
  if not exists (
    select 1 from pg_constraint
    where conrelid = 'public.classes'::regclass
      and conname = 'classes_type_app_check'
  ) then
    alter table public.classes add constraint classes_type_app_check
      check (type in ('video', 'pdf', 'mcq',
                      'recorded', 'live', 'note', 'exam', 'solve'));
  end if;
end $$;

-- ----------------------------------------------------------------------------
-- chapters
-- ----------------------------------------------------------------------------
alter table public.chapters alter column sort_order set default 0;

-- ----------------------------------------------------------------------------
-- notices: app uses tag + published_at; live has audience_stage.
-- ----------------------------------------------------------------------------
alter table public.notices add column if not exists tag          text not null default 'সাধারণ';
alter table public.notices add column if not exists published_at timestamptz not null default now();
alter table public.notices alter column audience_stage set default 'other';
alter table public.notices alter column published      set default false;
update public.notices set published_at = coalesce(created_at, now())
where published_at is null;

-- ----------------------------------------------------------------------------
-- payments: app uses trx_id; live has transaction_id (UNIQUE, NOT NULL).
-- Add trx_id, backfill both ways, keep them in sync by trigger, unique
-- index on trx_id, relax transaction_id NOT NULL.
-- ----------------------------------------------------------------------------
alter table public.payments add column if not exists trx_id text;
update public.payments set trx_id = transaction_id where trx_id is null;
update public.payments set transaction_id = trx_id
where transaction_id is null and trx_id is not null;
alter table public.payments alter column transaction_id drop not null;
alter table public.payments alter column sender_number set default '';
alter table public.payments alter column status        set default 'pending';
alter table public.payments alter column amount        set default 0;
create unique index if not exists payments_trx_id_unique
  on public.payments (trx_id) where trx_id is not null;

create or replace function public.sync_payment_trx()
returns trigger language plpgsql as $$
begin
  if new.trx_id is null then new.trx_id := new.transaction_id; end if;
  if new.transaction_id is null then new.transaction_id := new.trx_id; end if;
  return new;
end $$;
drop trigger if exists payments_sync_trx on public.payments;
create trigger payments_sync_trx
  before insert or update on public.payments
  for each row execute function public.sync_payment_trx();

-- ----------------------------------------------------------------------------
-- class_progress: app uses completed + position_sec; live has
-- position_seconds. Add both app columns, sync position by trigger,
-- unique (student_id, class_id) for the app upsert.
-- ----------------------------------------------------------------------------
alter table public.class_progress add column if not exists completed    boolean not null default false;
alter table public.class_progress add column if not exists position_sec integer not null default 0;
alter table public.class_progress alter column position_seconds set default 0;
update public.class_progress set position_sec = position_seconds
where position_sec = 0 and position_seconds <> 0;

create or replace function public.sync_progress_position()
returns trigger language plpgsql as $$
begin
  if tg_op = 'INSERT' then
    if new.position_sec <> 0 then
      new.position_seconds := new.position_sec;
    elsif new.position_seconds <> 0 then
      new.position_sec := new.position_seconds;
    end if;
  elsif new.position_sec is distinct from old.position_sec then
    new.position_seconds := new.position_sec;
  elsif new.position_seconds is distinct from old.position_seconds then
    new.position_sec := new.position_seconds;
  end if;
  return new;
end $$;
drop trigger if exists class_progress_sync_position on public.class_progress;
create trigger class_progress_sync_position
  before insert or update on public.class_progress
  for each row execute function public.sync_progress_position();

delete from public.class_progress a
using public.class_progress b
where a.student_id = b.student_id and a.class_id = b.class_id
  and a.ctid < b.ctid;
create unique index if not exists class_progress_student_class_unique
  on public.class_progress (student_id, class_id);

-- ----------------------------------------------------------------------------
-- attempts / exams: defaults so start_attempt/submit_attempt/app
-- inserts never fail on live NOT NULL columns.
-- ----------------------------------------------------------------------------
alter table public.attempts alter column score            set default 0;
alter table public.attempts alter column total_marks      set default 0;
alter table public.attempts alter column correct_count    set default 0;
alter table public.attempts alter column wrong_count      set default 0;
alter table public.attempts alter column skipped_count    set default 0;
alter table public.attempts alter column duration_seconds set default 0;
alter table public.attempts alter column answers          set default '{}'::jsonb;
alter table public.attempts alter column started_at       set default now();
alter table public.attempts alter column expired          set default false;

alter table public.exams alter column stage            set default 'other';
alter table public.exams alter column subject          set default '';
alter table public.exams alter column kind             set default 'practice';
alter table public.exams alter column total_marks      set default 0;
alter table public.exams alter column negative_marking set default false;
alter table public.exams alter column published        set default false;
alter table public.exams alter column sort_order       set default 0;
-- duration_minutes keeps its > 0 check; app always sends a value.

-- ----------------------------------------------------------------------------
-- enrollments: approve_payment/enroll_free_course upsert on
-- (student_id, course_id); defaults for live NOT NULL columns.
-- ----------------------------------------------------------------------------
alter table public.enrollments alter column status           set default 'active';
alter table public.enrollments alter column progress_percent set default 0;
alter table public.enrollments alter column enrolled_at      set default now();
delete from public.enrollments a
using public.enrollments b
where a.student_id = b.student_id and a.course_id = b.course_id
  and a.ctid < b.ctid;
create unique index if not exists enrollments_student_course_unique
  on public.enrollments (student_id, course_id);

-- ----------------------------------------------------------------------------
-- profiles / questions: defaults for live-only columns.
-- ----------------------------------------------------------------------------
alter table public.profiles alter column name            set default '';
alter table public.profiles alter column role            set default 'student';
alter table public.profiles alter column stage           set default 'other';
alter table public.profiles alter column class_name      set default '';
alter table public.profiles alter column institution     set default '';
alter table public.profiles alter column target          set default '';
alter table public.profiles alter column onboarding_done set default false;
alter table public.profiles alter column is_active       set default true;
alter table public.profiles alter column district        set default '';

alter table public.questions alter column stage         set default 'other';
alter table public.questions alter column subject       set default '';
alter table public.questions alter column chapter       set default '';
alter table public.questions alter column tag           set default '';
alter table public.questions alter column options       set default '[]'::jsonb;
alter table public.questions alter column correct_index set default 0;
alter table public.questions alter column explanation   set default '';
