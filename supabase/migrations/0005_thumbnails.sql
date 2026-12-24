-- ============================================================================
-- Pathshala — 0005_thumbnails.sql
-- Course/class thumbnails: photo upload from Admin (Supabase Storage
-- bucket 'thumbnails', public read, admin-only write) + thumbnail_url
-- columns. Run FIFTH, after 0004 (and after any live-schema alignment
-- migration). Idempotent: safe to re-run.
-- The app tolerates this not being applied yet: class fetch falls back
-- to the old column set, class save retries without thumbnail_url and
-- tells the admin honestly. courses.thumbnail_url already exists in
-- 0001; the add-column below is a no-op there and creates it on any
-- live schema that lacks it.
-- ============================================================================

alter table public.courses
  add column if not exists thumbnail_url text not null default '';
alter table public.classes
  add column if not exists thumbnail_url text not null default '';

-- Students read classes through class_catalog; expose the thumbnail
-- there (still NO video/pdf link columns). New column goes last so
-- CREATE OR REPLACE VIEW stays valid on the existing view.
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
  (cl.pdf_url   is not null) as has_pdf,
  cl.thumbnail_url
from public.classes cl
join public.chapters ch on ch.id = cl.chapter_id
join public.courses  co on co.id = cl.course_id
where public.is_admin() or (cl.published and co.published);

alter view public.class_catalog set (security_invoker = false);
revoke all on public.class_catalog from anon;
grant select on public.class_catalog to authenticated;

-- Storage bucket for uploaded thumbnail photos. Public read so the
-- app can show images without signed URLs; only admin may write.
insert into storage.buckets (id, name, public)
values ('thumbnails', 'thumbnails', true)
on conflict (id) do update set public = true;

drop policy if exists thumbnails_public_read on storage.objects;
create policy thumbnails_public_read on storage.objects
  for select to public
  using (bucket_id = 'thumbnails');

drop policy if exists thumbnails_admin_insert on storage.objects;
create policy thumbnails_admin_insert on storage.objects
  for insert to authenticated
  with check (bucket_id = 'thumbnails' and public.is_admin());

drop policy if exists thumbnails_admin_update on storage.objects;
create policy thumbnails_admin_update on storage.objects
  for update to authenticated
  using (bucket_id = 'thumbnails' and public.is_admin())
  with check (bucket_id = 'thumbnails' and public.is_admin());

drop policy if exists thumbnails_admin_delete on storage.objects;
create policy thumbnails_admin_delete on storage.objects
  for delete to authenticated
  using (bucket_id = 'thumbnails' and public.is_admin());
