-- ============================================================================
-- Pathshala — 0004_profile_fields.sql
-- Profile edit completeness: institution + district on profiles.
-- Run FOURTH, after 0003. Idempotent: safe to re-run.
-- The app tolerates this not being applied yet: profile save retries
-- without these columns and tells the user, fetch falls back too.
-- Existing profiles RLS (own row read/update, admin read) already
-- covers the new columns — no policy change needed.
-- ============================================================================

alter table public.profiles
  add column if not exists institution text not null default '';

alter table public.profiles
  add column if not exists district text not null default '';
