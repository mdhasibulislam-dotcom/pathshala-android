# Pathshala — Supabase backend

Project: **Pathshala** (`axijfznlcphenfvkwbzk`, Tokyo, free plan).
Auth providers: Email ✅, Google ✅, Phone ❌ (UI option only, "coming soon" —
enable later with an SMS provider; nothing in this schema blocks it).

## Apply order (Supabase Dashboard → SQL Editor)

Run each file fully, in this order, one at a time. Wait for "Success"
before the next. All three are safe to re-run (idempotent).

1. `migrations/0001_init.sql` — tables, constraints, indexes.
2. `migrations/0002_rls.sql` — RLS policies, safe views, RPCs, signup trigger.
   **Do not expose the app to these tables before this file has run.**
3. `seed.sql` — demo courses/classes/exams/MCQs/notices mirroring the
   frontend demo data. Every demo video class points at the owner's long
   video (demo only). Re-running does not overwrite admin edits.

Then make yourself admin (sign up in the app first with Google/email so a
profile row exists, then run once in SQL Editor with your email):

```sql
update public.profiles
set role = 'admin'
where id = (select id from auth.users where email = 'YOUR_EMAIL');
```

Quick verification queries:

```sql
select count(*) from public.courses;        -- 5
select count(*) from public.classes;        -- 14
select count(*) from public.exam_questions; -- 60
select tablename, rowsecurity from pg_tables
where schemaname = 'public';                -- rowsecurity = true for all
```

## Schema summary

| Table | Purpose |
|---|---|
| `profiles` | 1 row per auth user; `role` student/admin/teacher, name, phone, stage (ssc/hsc/admission/other). Auto-created by trigger on signup. |
| `courses` | title, teacher, category, price/old_price (BDT), rating, validity, published |
| `chapters` | belongs to course; composite FK keeps class chapter/course consistent |
| `classes` | type video/pdf/mcq; `video_url`/`pdf_url` are **admin-only links**; free-preview + live flags |
| `enrollments` | unique student+course, status, expires_at |
| `payments` | manual TrxID demo; `trx_id` UNIQUE; pending → approved/rejected by admin |
| `exams` | kind live/practice/model, duration_minutes, total_marks, starts_at/ends_at |
| `questions` | options jsonb, `correct_index` + explanation (**admin-only table**) |
| `exam_questions` | exam ↔ question join with sort_order |
| `attempts` | answers jsonb, score = **correct count only, no negative marking**, server timestamps |
| `notices` | title/body/tag, published |
| `class_progress` | completed + resume position per student/class |
| `device_tokens` | FCM tokens for push later (Firebase only for FCM) |

## Security model — how links and answers stay hidden

RLS is row-level; it cannot hide a column. So the design is **view + RPC**:

- **Class listing:** students read `class_catalog` view — it has *no*
  `video_url`/`pdf_url` columns at all, so locked classes can be listed
  without leaking links. The base `classes` table is readable only by
  admin, free-preview rows, or students enrolled in that course.
- **Playing a class:** app calls RPC `get_class_access(class_id)`. It
  returns the link only if admin / free-preview / active enrollment;
  otherwise `{allowed:false}`. The student UI still never *shows* the
  link or channel name.
- **MCQ questions:** base `questions` table is admin-only. Students read
  `questions_public` view (no `correct_index`, no explanation), and
  scheduled exams stay hidden until 5 minutes before `starts_at`.
- **Scoring + timer:** `start_attempt(exam_id)` stamps server time and
  returns the deadline. `submit_attempt(attempt_id, answers)` rejects
  late submits (duration + 120s grace), scores server-side as correct
  count only, and only then returns correct answers/explanations in
  `review`. Phone-clock changes do nothing. Direct insert/update on
  `attempts` is revoked — RPCs are the only write path.
- **Payments:** a student can insert only their own `pending` payment,
  amount must equal the course price, sender number required for
  bKash/Nagad/Rocket, and `trx_id` is unique so one TrxID cannot unlock
  two accounts. Only admin `approve_payment()` creates the enrollment;
  `reject_payment()` records the reason. Free courses use
  `enroll_free_course()`.
- **Profiles:** students update own name/phone/stage; a trigger blocks
  role/id changes by non-admins (no self-promotion to admin).
- **Merit:** `exam_merit` view = best submitted score per student per
  exam with rank; names only, no phone/email.
- **Keys:** the anon/publishable key in the app is public by design; RLS
  is the wall. The `service_role` key must **never** go in the app or
  this repo. Nothing is granted to `anon` — the app requires login.

## App-side calls (Supabase Kotlin SDK)

```kotlin
// list classes (no links in payload)
supabase.from("class_catalog").select { filter { eq("course_id", courseId) } }

// play: link only if enrolled / free preview
supabase.postgrest.rpc("get_class_access", buildJsonObject { put("p_class_id", classId) })

// exam flow
supabase.postgrest.rpc("start_attempt", buildJsonObject { put("p_exam_id", examId) })
supabase.from("questions_public").select { filter { eq("exam_id", examId) } }
supabase.postgrest.rpc("submit_attempt", buildJsonObject {
    put("p_attempt_id", attemptId); put("p_answers", answersJson) // {"<question_id>": 2}
})

// manual payment (demo), then admin approves in admin panel
supabase.from("payments").insert(payment)          // status must be 'pending'
supabase.postgrest.rpc("approve_payment", buildJsonObject { put("p_payment_id", id) })
supabase.postgrest.rpc("reject_payment", buildJsonObject {
    put("p_payment_id", id); put("p_reason", reason) })
```

## Later (not in this round)

- **Payment gateway** (SSLCommerz/aamarPay type): callback/IPN must be
  verified in an Edge Function with `service_role`, then mark the payment
  approved + create enrollment server-side. Never trust the client.
- **Phone OTP:** enable Phone provider + SMS provider in dashboard;
  profile trigger already handles phone metadata.
- **Push:** Firebase project only for FCM; store tokens in
  `device_tokens`, send from an Edge Function (FCM secret server-side).
- **Files/video:** PDF/thumbnails to Cloudflare R2, video to a streaming
  host with signed short-lived links; `get_class_access()` is the single
  place to swap raw links for signed URLs.
- **Free-plan pause:** project pauses after ~7 days idle; data is kept,
  restart from dashboard. Keep-alive or paid plan before real students.
