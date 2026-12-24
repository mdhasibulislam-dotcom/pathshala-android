# পাঠশালা (Pathshala) — EdTech LMS Android App

Frontend-first project. Kotlin + Jetpack Compose, single activity, manual state navigation.

## Status (Round 1 — frontend only)
- ✅ Frontend code: 12 student screens + notices + 6 admin screens, demo data, local-state interactions
- ⏳ Backend: NOT started. Planned later (Supabase auth/data, FCM push, Cloudflare R2 files, video streaming) — only after owner's approval
- ⏳ Build/APK: intentionally NOT built yet, per owner instruction. No CI workflow in this push. A build will be produced after backend/changes, when the owner asks.

## Demo notes
- Login is demo only (any valid-looking email/phone + 4+ char password, or OTP button)
- Video player is a UI demo — no real streaming, and no external link/channel/branding is shown to students; the link field exists only in Admin → Add Class (masked)
- Payment is a demo bKash/Nagad TrxID flow with pending state; admin approve/reject works locally and unlocks the course
- MCQ exam has a real countdown timer, answer palette, negative marking (-0.25), computed result + explanations + demo merit list
- Admin entry: Login screen or Profile → "Admin Panel (demo)"

## Structure
- `MainActivity.kt` — app state, navigation, bottom tabs
- `StudentScreens.kt` / `StudentScreens2.kt` — student UI
- `AdminScreens.kt` — admin UI
- `Data.kt` — demo models/data
- `Ui.kt` — theme colours + shared components

Package: `com.mdhasibulislam.pathshala` · versionCode 1 · versionName 1.0
