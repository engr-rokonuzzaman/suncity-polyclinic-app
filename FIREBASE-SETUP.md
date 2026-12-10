# Suncity Polyclinic — Firebase Setup Checklist (REQUIRED for real OTP)

Status (2026-12-10): **NOT DONE.** No Suncity Firebase project exists yet.
The v1 APK runs in clearly-labelled DEMO mode until this is completed.
The OTP code in the app is the real Firebase Phone Auth implementation
(`data/Auth.kt` — `FirebasePhoneAuthGateway`); nothing about OTP is faked.

## 1. Create the Firebase project (clinic / owner Google account)
- [ ] Create project in Firebase Console (e.g. `suncity-polyclinic`), region
      closest to KSA (europe-west / asia-south1 — confirm with counsel re PDPL).
- [ ] **Upgrade to the Blaze plan (pay-as-you-go) — REQUIRED for SMS OTP.**
      See §3: phone sign-in does NOT work on the Spark plan at all.

## 2. Register the Android app
- [ ] Package name: `com.suncitypolyclinicsa.app`
- [ ] Add SHA-1 and SHA-256 fingerprints of the **release** keystore AND the
      debug keystore (Firebase Console → Project settings → Your apps).
      Without these, Play Integrity / reCAPTCHA verification fails and OTP
      falls back to (or fails at) the reCAPTCHA screen.
- [ ] Download `google-services.json` and place it at `app/google-services.json`.
      (The Gradle plugin is set to WARN without it, so the build still compiles.)
- [ ] Enable **Phone** sign-in provider (Authentication → Sign-in method).
- [ ] Enable **Email/Password** sign-in (used for staff/admin login).
- [ ] Add up to 10 test phone numbers with fixed codes for development
      (Authentication → Phone → test numbers) — these never send real SMS.

## 3. SMS cost — verified 2026-12-10 (search results; confirm on Google's pricing page before budgeting)
- **Phone sign-in (SMS OTP) is NOT available on the Spark plan.**
  Since September 2024 Google requires a Cloud Billing account (Blaze) to send
  verification SMS. Spark shows phone auth as "Not applicable".
- Blaze: first **10 SMS/day free**; then billed **per SMS sent** by destination.
  Saudi Arabia: **~$0.18 per SMS** (~0.68 SAR) per Google's price table.
  Every send is billed, including codes the user never enters.
- Standard project cap: **3,000 SMS/day** (no cap after the Identity Platform upgrade).
- Clinic volume math (300+ outpatients/day — from the clinic site):
  - 50 OTP logins/day → 40 billable × $0.18 ≈ **$7.20/day ≈ $216/month**
  - 100 OTP logins/day → 90 billable × $0.18 ≈ **$16.20/day ≈ $486/month**
  - 300 OTP logins/day → 290 billable × $0.18 ≈ **$52/day ≈ $1,566/month**
  Conclusion: **Blaze is mandatory for production.** Spark cannot run OTP at
  any volume. Set a Cloud Billing budget alert on day one (budgets alert only;
  they do not cap spend — a hard cap needs a budget Pub/Sub → Cloud Function).
- Alternative worth costing later: Firebase Phone Number Verification
  (carrier-based, no SMS, GA May 2026) — per-verification pricing by country.

## 4. Firestore roles (admin gating — SME Printer Hub model)
- [ ] Collection `users/{uid}` with fields: uid, phone, name, iqamaNumber,
      dateOfBirth, gender, insuranceProvider, insuranceMemberId, role, createdAt.
- [ ] New registrations ALWAYS write `role: "patient"` (see `RoleStore.registerPatient`).
- [ ] An existing admin grants `role: "admin"` afterwards (Firestore console or
      admin panel). Nobody can self-grant admin.
- [ ] Firestore rules: users can read/write only their own doc; only `admin`
      role can read/write `bookings`, `reports`, `approvals` collections.
      (Rules file to be added when the project is created — DO NOT ship open rules.)

## 5. Iqama number
- Collected in the patient profile for clinic records only.
- **NOT verified** against any government database. Real verification needs
  Nafath / official verification services via the clinic — after owner approval.
- Never display the full Iqama number in lists; mask it in the UI where possible.

## 6. After setup — verify on a real device
- [ ] Real Saudi number OTP end-to-end (send → receive → verify → profile).
- [ ] Resend flow + 60-second countdown + expired-code path.
- [ ] Wrong-code error message.
- [ ] Staff login with an admin-role account opens the admin dashboard;
      a patient account must NOT see any admin UI.
- [ ] Remove the demo-mode paths from the release build once verified.
