-- ============================================================================
-- Pathshala — 0001_init.sql
-- Tables, constraints, indexes. Run FIRST in Supabase SQL Editor.
-- Security (RLS, views, RPCs) is in 0002_rls.sql — do not skip it:
-- until 0002 runs, these tables must not be exposed to the app.
--
-- Rules baked into this schema:
--   * Exam score = number of correct answers. There is NO negative
--     scoring anywhere (no column, no penalty logic).
--   * classes.video_url / pdf_url are admin-only source links. Students
--     never read them from the table directly (see 0002: catalog view
--     without links + get_class_access() RPC).
--   * questions.correct_index / explanation are never readable by
--     students before submit (see 0002: questions_public view +
--     submit_attempt() RPC).
-- ============================================================================

create extension if not exists pgcrypto;

-- ----------------------------------------------------------------------------
-- updated_at helper
-- ----------------------------------------------------------------------------
create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

-- ----------------------------------------------------------------------------
-- profiles — one row per auth.users row, created by trigger in 0002.
-- role is the single source of truth for admin/teacher access.
-- ----------------------------------------------------------------------------
create table if not exists public.profiles (
  id          uuid primary key references auth.users (id) on delete cascade,
  role        text not null default 'student'
              check (role in ('student', 'admin', 'teacher')),
  name        text not null default '',
  phone       text check (phone is null or phone ~ '^01[0-9]{9}$'),
  stage       text not null default 'other'
              check (stage in ('ssc', 'hsc', 'admission', 'other')),
  avatar_url  text,
  created_at  timestamptz not null default now(),
  updated_at  timestamptz not null default now()
);

create unique index if not exists profiles_phone_unique
  on public.profiles (phone) where phone is not null;

drop trigger if exists profiles_set_updated_at on public.profiles;
create trigger profiles_set_updated_at
  before update on public.profiles
  for each row execute function public.set_updated_at();

-- ----------------------------------------------------------------------------
-- courses / chapters / classes
-- ----------------------------------------------------------------------------
create table if not exists public.courses (
  id             uuid primary key default gen_random_uuid(),
  title          text not null,
  teacher_name   text not null default '',
  category       text not null default 'admission'
                 check (category in ('admission', 'hsc', 'ssc', 'free')),
  price          integer not null default 0 check (price >= 0),       -- BDT
  old_price      integer not null default 0 check (old_price >= 0),   -- BDT, 0 = no discount shown
  rating         numeric(2,1) not null default 0 check (rating >= 0 and rating <= 5),
  short_name     text not null default '',
  description    text not null default '',
  thumbnail_url  text,
  validity_label text not null default '',
  validity_days  integer check (validity_days is null or validity_days > 0),
  published      boolean not null default false,
  sort_order     integer not null default 0,
  created_at     timestamptz not null default now(),
  updated_at     timestamptz not null default now()
);

create index if not exists courses_published_idx
  on public.courses (published, sort_order);

drop trigger if exists courses_set_updated_at on public.courses;
create trigger courses_set_updated_at
  before update on public.courses
  for each row execute function public.set_updated_at();

create table if not exists public.chapters (
  id          uuid primary key default gen_random_uuid(),
  course_id   uuid not null references public.courses (id) on delete cascade,
  title       text not null,
  sort_order  integer not null default 0,
  created_at  timestamptz not null default now(),
  updated_at  timestamptz not null default now(),
  -- lets classes use a composite FK so chapter/course can never mismatch
  unique (id, course_id)
);

create index if not exists chapters_course_idx
  on public.chapters (course_id, sort_order);

drop trigger if exists chapters_set_updated_at on public.chapters;
create trigger chapters_set_updated_at
  before update on public.chapters
  for each row execute function public.set_updated_at();

create table if not exists public.classes (
  id                 uuid primary key default gen_random_uuid(),
  course_id          uuid not null,
  chapter_id         uuid not null,
  title              text not null,
  type               text not null check (type in ('video', 'pdf', 'mcq')),
  teacher_name       text not null default '',
  duration_sec       integer not null default 0 check (duration_sec >= 0),
  page_count         integer not null default 0 check (page_count >= 0),
  question_count     integer not null default 0 check (question_count >= 0),
  is_free_preview     boolean not null default false,
  is_live            boolean not null default false,
  live_at            timestamptz,
  live_schedule_label text not null default '',
  -- ADMIN-ONLY source links. Never selected by student clients from this
  -- table; 0002 restricts table reads and serves links via RPC only to
  -- enrolled students / free-preview classes / admin.
  video_url          text,
  pdf_url            text,
  published          boolean not null default true,
  sort_order         integer not null default 0,
  created_at         timestamptz not null default now(),
  updated_at         timestamptz not null default now(),
  foreign key (chapter_id, course_id)
    references public.chapters (id, course_id) on delete cascade,
  check (type <> 'video' or video_url is not null),
  check (type <> 'pdf'   or pdf_url   is not null)
);

create index if not exists classes_course_idx
  on public.classes (course_id, sort_order);
create index if not exists classes_chapter_idx
  on public.classes (chapter_id, sort_order);

drop trigger if exists classes_set_updated_at on public.classes;
create trigger classes_set_updated_at
  before update on public.classes
  for each row execute function public.set_updated_at();

-- ----------------------------------------------------------------------------
-- enrollments / payments
-- Demo: manual bKash/Nagad TrxID + admin approval (approve_payment RPC).
-- Later: BD payment gateway; its callback must be verified server-side
-- (Edge Function with service_role) and only then mark payment approved.
-- ----------------------------------------------------------------------------
create table if not exists public.enrollments (
  id          uuid primary key default gen_random_uuid(),
  student_id  uuid not null references public.profiles (id) on delete cascade,
  course_id   uuid not null references public.courses (id) on delete cascade,
  status      text not null default 'active'
              check (status in ('active', 'expired', 'revoked')),
  enrolled_at timestamptz not null default now(),
  expires_at  timestamptz,
  created_at  timestamptz not null default now(),
  updated_at  timestamptz not null default now(),
  unique (student_id, course_id)
);

create index if not exists enrollments_student_idx
  on public.enrollments (student_id, status);
create index if not exists enrollments_course_idx
  on public.enrollments (course_id, status);

drop trigger if exists enrollments_set_updated_at on public.enrollments;
create trigger enrollments_set_updated_at
  before update on public.enrollments
  for each row execute function public.set_updated_at();

create table if not exists public.payments (
  id             uuid primary key default gen_random_uuid(),
  student_id     uuid not null references public.profiles (id) on delete cascade,
  course_id      uuid not null references public.courses (id) on delete restrict,
  method         text not null
                 check (method in ('bkash', 'nagad', 'rocket', 'card', 'bank', 'gateway')),
  sender_number  text check (sender_number is null or sender_number ~ '^01[0-9]{9}$'),
  -- one TrxID can never unlock two accounts/courses
  trx_id         text not null unique check (char_length(trx_id) >= 6),
  amount         integer not null check (amount > 0),   -- BDT
  status         text not null default 'pending'
                 check (status in ('pending', 'approved', 'rejected')),
  reviewed_by    uuid references public.profiles (id) on delete set null,
  reviewed_at    timestamptz,
  reject_reason  text,
  created_at     timestamptz not null default now(),
  updated_at     timestamptz not null default now()
);

create index if not exists payments_student_idx
  on public.payments (student_id, created_at desc);
create index if not exists payments_status_idx
  on public.payments (status, created_at);

drop trigger if exists payments_set_updated_at on public.payments;
create trigger payments_set_updated_at
  before update on public.payments
  for each row execute function public.set_updated_at();

-- ----------------------------------------------------------------------------
-- exams / questions / attempts
-- Timer is server-side: attempts.started_at is set by the server and
-- submit_attempt() enforces started_at + duration_minutes (+ grace).
-- Score = correct count only. No negative marking.
-- ----------------------------------------------------------------------------
create table if not exists public.exams (
  id               uuid primary key default gen_random_uuid(),
  course_id        uuid references public.courses (id) on delete set null,
  title            text not null,
  kind             text not null default 'practice'
                   check (kind in ('live', 'practice', 'model')),
  duration_minutes integer not null check (duration_minutes > 0),
  total_marks      integer not null check (total_marks > 0),
  starts_at        timestamptz,   -- null = practice, open any time
  ends_at          timestamptz,
  published        boolean not null default false,
  created_at       timestamptz not null default now(),
  updated_at       timestamptz not null default now(),
  check (ends_at is null or starts_at is null or ends_at > starts_at)
);

create index if not exists exams_published_idx
  on public.exams (published, starts_at);
create index if not exists exams_course_idx
  on public.exams (course_id);

drop trigger if exists exams_set_updated_at on public.exams;
create trigger exams_set_updated_at
  before update on public.exams
  for each row execute function public.set_updated_at();

create table if not exists public.questions (
  id            uuid primary key default gen_random_uuid(),
  course_id     uuid references public.courses (id) on delete set null,
  chapter_id    uuid references public.chapters (id) on delete set null,
  text          text not null,
  options       jsonb not null
                check (jsonb_typeof(options) = 'array'
                       and jsonb_array_length(options) >= 2),
  -- NEVER readable by students before submit (see 0002).
  correct_index integer not null check (correct_index >= 0),
  explanation   text not null default '',
  tag           text not null default '',
  created_at    timestamptz not null default now(),
  updated_at    timestamptz not null default now()
);

create index if not exists questions_course_idx
  on public.questions (course_id);
create index if not exists questions_tag_idx
  on public.questions (tag);

drop trigger if exists questions_set_updated_at on public.questions;
create trigger questions_set_updated_at
  before update on public.questions
  for each row execute function public.set_updated_at();

create table if not exists public.exam_questions (
  exam_id     uuid not null references public.exams (id) on delete cascade,
  question_id uuid not null references public.questions (id) on delete cascade,
  sort_order  integer not null default 0,
  primary key (exam_id, question_id)
);

create index if not exists exam_questions_exam_idx
  on public.exam_questions (exam_id, sort_order);

create table if not exists public.attempts (
  id           uuid primary key default gen_random_uuid(),
  student_id   uuid not null references public.profiles (id) on delete cascade,
  exam_id      uuid not null references public.exams (id) on delete cascade,
  -- {"<question_id>": <chosen_index>, ...}
  answers      jsonb not null default '{}'::jsonb
               check (jsonb_typeof(answers) = 'object'),
  -- correct-answer count only; NULL until submitted. No negative scoring.
  score        integer check (score is null or score >= 0),
  total_marks  integer not null check (total_marks > 0),
  started_at   timestamptz not null default now(),  -- server clock, not phone clock
  submitted_at timestamptz,
  created_at   timestamptz not null default now(),
  updated_at   timestamptz not null default now()
);

create index if not exists attempts_student_idx
  on public.attempts (student_id, created_at desc);
create index if not exists attempts_exam_idx
  on public.attempts (exam_id, score desc);

drop trigger if exists attempts_set_updated_at on public.attempts;
create trigger attempts_set_updated_at
  before update on public.attempts
  for each row execute function public.set_updated_at();

-- ----------------------------------------------------------------------------
-- notices / class progress / device tokens (FCM later)
-- ----------------------------------------------------------------------------
create table if not exists public.notices (
  id           uuid primary key default gen_random_uuid(),
  title        text not null,
  body         text not null default '',
  tag          text not null default 'সাধারণ',
  published    boolean not null default true,
  published_at timestamptz not null default now(),
  created_at   timestamptz not null default now(),
  updated_at   timestamptz not null default now()
);

create index if not exists notices_published_idx
  on public.notices (published, published_at desc);

drop trigger if exists notices_set_updated_at on public.notices;
create trigger notices_set_updated_at
  before update on public.notices
  for each row execute function public.set_updated_at();

create table if not exists public.class_progress (
  id           uuid primary key default gen_random_uuid(),
  student_id   uuid not null references public.profiles (id) on delete cascade,
  class_id     uuid not null references public.classes (id) on delete cascade,
  completed    boolean not null default false,
  position_sec integer not null default 0 check (position_sec >= 0),
  completed_at timestamptz,
  created_at   timestamptz not null default now(),
  updated_at   timestamptz not null default now(),
  unique (student_id, class_id)
);

create index if not exists class_progress_student_idx
  on public.class_progress (student_id);

drop trigger if exists class_progress_set_updated_at on public.class_progress;
create trigger class_progress_set_updated_at
  before update on public.class_progress
  for each row execute function public.set_updated_at();

-- FCM tokens for push later (Firebase used ONLY for FCM; data stays here).
create table if not exists public.device_tokens (
  id          uuid primary key default gen_random_uuid(),
  student_id  uuid not null references public.profiles (id) on delete cascade,
  token       text not null,
  platform    text not null default 'android'
              check (platform in ('android', 'ios', 'web')),
  device_id   text,
  created_at  timestamptz not null default now(),
  updated_at  timestamptz not null default now(),
  unique (student_id, token)
);

create index if not exists device_tokens_student_idx
  on public.device_tokens (student_id);

drop trigger if exists device_tokens_set_updated_at on public.device_tokens;
create trigger device_tokens_set_updated_at
  before update on public.device_tokens
  for each row execute function public.set_updated_at();
