# Suncity Polyclinic — Patient App + Admin Panel (Phase 1)

Native Android app (Kotlin + Jetpack Compose), built for Suncity Polyclinic,
Batha, Riyadh. Patient app + hidden, role-gated admin panel. Arabic-first
(full RTL), English and Bengali.

## Status — v1 (2026-12-10)
- Installable debug APK built by GitHub Actions (see Releases/artifacts).
- **Demo mode:** no Suncity Firebase project exists yet, so the app runs with
  local/sample data and clearly-labelled demo sign-in. Real Firebase OTP,
  Firestore roles and live data need `FIREBASE-SETUP.md` completed first.

## What works in v1
- Patient: mobile sign-in (real Firebase Phone Auth code; demo profile until
  Firebase is linked), profile with Iqama number (collected, NOT verified),
  doctor search across 8 departments with the real 18 doctors and duty times,
  booking with date strip (Gregorian + Hijri), time slots and live token,
  lab/X-ray/ECG reports with verification codes and plain-language explanation,
  prescriptions, sick leave, health packages (Full Body price shows
  "Price confirmed at booking" — the clinic site lists two prices),
  Iqama/Driving/Baladiya medical booking, health wallet, family profiles,
  insurance cards, trilingual AI assistant, one-tap emergency/ambulance calls.
- Admin (hidden, role-gated — patients never see it): KPIs, appointments,
  live token queue, lab release, insurance approval queue, doctor duty toggles.
- Motion: animated screen transitions, staggered card entrances, animated
  counters, shimmer loading, press-scale micro-interactions, pulsing emergency
  button, animated gradient headers — Suncity blue/teal theme.

## Build
Push to `main` (or run the workflow manually) — GitHub Actions builds the
debug APK: `.github/workflows/build-apk.yml`. Local Gradle builds are blocked
on this VM; use the Actions artifact.

## Structure
- `app/src/main/java/com/suncitypolyclinicsa/app/`
  - `data/` — ClinicData (verified clinic facts), Models, Auth (Firebase
    Phone Auth + roles), LocalStore (DataStore persistence)
  - `i18n/` — Arabic/English/Bengali strings
  - `ui/` — theme, motion utilities, shared components, AppViewModel
  - `ui/screens/` — auth, home, doctors, booking, reports, services,
    assistant, admin, more/settings/emergency
- `FIREBASE-SETUP.md` — the checklist that turns demo mode into production.
