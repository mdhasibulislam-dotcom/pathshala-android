# পাঠশালা (Pathshala) — EdTech LMS Android App

Frontend-first project. Kotlin + Jetpack Compose, single activity, manual state navigation.

## Status (Round 1 — frontend only)
- ✅ Frontend code: 12 student screens + notices + 6 admin screens, demo data, local-state interactions
- ⏳ Backend: NOT started. Planned later (Supabase auth/data, FCM push, Cloudflare R2 files, video streaming) — only after owner's approval
- ⏳ Build/APK: intentionally NOT built yet, per owner instruction. No CI workflow in this push. A build will be produced after backend/changes, when the owner asks.

## Demo notes
- Login is demo only (any valid-looking email/phone + 4+ char password, or OTP button)
- Video player is a UI demo — no real streaming, and no external link/channel/branding is shown to students; the link field exists only in Admin → Add Class (masked). Every demo video class carries the owner's long video (https://youtu.be/Lx_aDB_ezfU) as its `videoUrl` in the data layer only (`DEMO_VIDEO_URL` in Data.kt) — never rendered on the student side
- Payment is a demo bKash/Nagad flow (sender number + TrxID) with pending state; admin approve unlocks by student/course ID, reject frees the student to resubmit with a reason shown
- MCQ exam (including practice) has a real countdown timer with auto-submit, answer palette, score = correct answers, computed result + explanations + computed demo merit rank
- Admin entry: Login screen or Profile → "Admin Panel (demo)" — demo only, must be role-gated/removed before release
- Free-preview classes are flagged (`isFreePreview`); paid classes/PDFs stay locked without enrollment
- Admin Add Class saves the (masked) video/PDF link on the class item; students never see link/channel
- State lives in a ViewModel (rotation-safe); navigation/session/exam (kind, duration, wall-clock start — dead time is deducted from the timer, answers) and playback positions also use rememberSaveable (process-death-safe for essentials). Demo lists/admin additions (courses/classes/payments/question bank edits) are in-memory only until backend
- Gradle wrapper (8.9) is committed; still no CI workflow and no build yet, per owner instruction

## Structure
- `MainActivity.kt` — app state, navigation, bottom tabs
- `StudentScreens.kt` / `StudentScreens2.kt` — student UI
- `AdminScreens.kt` — admin UI
- `Data.kt` — demo models/data
- `Ui.kt` — theme colours + shared components

Package: `com.mdhasibulislam.pathshala` · versionCode 1 · versionName 1.0
