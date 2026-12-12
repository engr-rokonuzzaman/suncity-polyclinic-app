package com.suncitypolyclinicsa.app.data

/** Roles mirror the SME Printer Hub system: everyone registers as PATIENT;
 *  an admin grants a staff role afterwards (Firestore users/{uid}.role).
 *  v3.0: all 15 blueprint roles (Chapter 3). A user NEVER picks their own
 *  role — public registration is always PATIENT; staff roles come only
 *  from admin assignment. The role UI renders ONLY for that role — a
 *  patient never sees staff screens, and staff never see another role's
 *  dashboard. ADMIN is the Hospital Admin; SUPER_ADMIN is the separate
 *  full-system administrator (only an existing Super Admin can grant it). */
enum class Role {
    PATIENT, DOCTOR, SUPER_ADMIN, ADMIN, RECEPTIONIST, LAB_TECHNICIAN,
    PATHOLOGIST, RADIOLOGIST, PHARMACIST, NURSE, ACCOUNTANT,
    INVENTORY_MANAGER, HR_MANAGER, BIOMEDICAL_TECHNICIAN, BRANCH_MANAGER
}

/** Staff roles (every role except PATIENT). */
val STAFF_ROLES = listOf(
    Role.DOCTOR, Role.SUPER_ADMIN, Role.ADMIN, Role.RECEPTIONIST,
    Role.LAB_TECHNICIAN, Role.PATHOLOGIST, Role.RADIOLOGIST, Role.PHARMACIST,
    Role.NURSE, Role.ACCOUNTANT, Role.INVENTORY_MANAGER, Role.HR_MANAGER,
    Role.BIOMEDICAL_TECHNICIAN, Role.BRANCH_MANAGER
)

/** Patient profile. iqamaNumber is COLLECTED for clinic records only — it is
 *  NOT verified against any government database (real Iqama verification needs
 *  Nafath / official verification via the clinic, which does not exist yet). */
data class UserProfile(
    val uid: String,
    val phoneE164: String,          // +9665xxxxxxxx
    val name: String = "",
    val iqamaNumber: String = "",   // collected, NOT verified
    val dateOfBirth: String = "",
    val gender: String = "",
    val insuranceProvider: String = "",
    val insuranceMemberId: String = "",
    val role: Role = Role.PATIENT,
    val profileComplete: Boolean = false
)

data class Department(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val nameBn: String
)

data class Doctor(
    val id: String,
    val name: String,               // as listed on suncitypolyclinicsa.com/doctors
    val departmentId: String,
    val titleEn: String,
    val titleAr: String,
    val dutyStart: String,          // e.g. "04:00 PM"
    val dutyEnd: String,            // e.g. "12:00 AM"
    val offDay: String,             // e.g. "Thursday" or "" when not stated
    val phone: String = "",
    val onDuty: Boolean = true,     // admin can toggle; Dr Sher Rafiq is on leave
    val note: String = "",          // e.g. "On leave" — from the clinic site
    val photoRes: Int = 0           // real doctor photo (R.drawable.doc_dXX); 0 = initials fallback
)

data class HealthPackage(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val nameBn: String,
    val priceSar: Int?,             // null = price NOT settled (see priceNote)
    val priceNote: String,          // "" or "Price confirmed at booking"
    val testsCount: Int,
    val tests: List<String>
)

enum class BookingKind { CONSULTATION, PACKAGE, MEDICAL }

/** v2.1: how the consultation happens — in person at the clinic, or by
 *  video. The video call itself is NOT in the app yet (Phase 2 backend);
 *  a video booking means the doctor/clinic calls the patient on WhatsApp
 *  video at the booked time — the confirmation screen must say so. */
enum class ConsultationMode { IN_PERSON, VIDEO }

enum class BookingStatus { CONFIRMED, COMPLETED, CANCELLED }

data class Booking(
    val id: String,
    val kind: BookingKind,
    val doctorId: String = "",
    val doctorName: String = "",
    val department: String = "",
    val packageId: String = "",
    val packageName: String = "",
    val medicalType: String = "",   // Iqama / Driving licence / Baladiya
    val date: String,               // yyyy-MM-dd (Gregorian)
    val time: String,
    val token: Int,                 // live queue token number
    val patientName: String,
    val phone: String,
    val insurance: String = "",
    val paymentMethod: String = "", // mada / Apple Pay / STC Pay / Pay at clinic
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val consultationMode: ConsultationMode = ConsultationMode.IN_PERSON
)

enum class ReportStatus { READY, PENDING, RELEASED }

data class LabValue(val name: String, val value: String, val unit: String, val flag: String)

data class LabReport(
    val id: String,
    val type: String,               // Lab / X-ray / Ultrasound / ECG
    val title: String,
    val date: String,
    val status: ReportStatus,
    val verificationCode: String,   // shown for verification at reception
    val summary: String,            // plain-language explanation (not a diagnosis)
    val values: List<LabValue> = emptyList()
)

/** Structured prescription (v2): the dose schedule comes from this data
 *  only — the UI builds its chips from `times`/`food`/`days`, never from
 *  hand-written text, so the schedule can never disagree with itself. */
enum class DayPart { MORNING, NOON, NIGHT }
enum class FoodRule { BEFORE_FOOD, AFTER_FOOD, WITH_FOOD }

data class MedicineDose(
    val name: String,            // e.g. "Paracetamol 500mg"
    val form: String,            // "Tablet" / "Syrup" / "Capsule"
    val doseText: String,        // e.g. "1 tablet"
    val times: List<DayPart>,    // [MORNING, NIGHT] = morning + night
    val food: FoodRule,
    val days: Int,               // how many days
    val purpose: String          // what it is for, in plain words
)

data class Prescription(
    val id: String,
    val doctorName: String,
    val date: String,
    val medicines: List<MedicineDose>,
    val refillDue: String,
    val verificationCode: String,   // e.g. "SC-RX-2026-441"
    val verified: Boolean           // verified by the clinic/pharmacy
)

/** Sample catalogue entry (name/strength/form only — NO price, NO stock
 *  claim; the real formulary comes from the clinic after owner approval). */
data class MedicineCatalogItem(
    val name: String,
    val form: String
)

/** v2.2: a prescription the patient photographed with the camera.
 *  Stored ON THE DEVICE in demo (files/scans/<fileName>); real cloud
 *  upload needs Firebase Storage/Blaze (Phase C). The OCR text and the
 *  matched/unmatched lines are kept so the patient (and the pharmacist)
 *  can review what the app read — nothing is silently dropped. */
data class ScannedPrescription(
    val id: String,                 // e.g. "scan-20261211-001"
    val fileName: String,           // image file in files/scans/
    val date: String,               // capture date yyyy-MM-dd
    val ocrText: String,            // raw OCR text (may be empty)
    val matchedNames: List<String>, // medicine names matched to the catalogue
    val unmatchedLines: List<String>, // OCR lines with no catalogue match
    val status: String              // "Saved on device" (demo) — never "verified by pharmacy"
)

/** Home sample collection REQUEST (v2 §5.2): a request only — never a
 *  confirmed booking, because home collection is not a listed clinic
 *  service; the clinic confirms by phone. */
data class SampleCollectionRequest(
    val id: String,
    val name: String,
    val phone: String,
    val address: String,
    val test: String,
    val date: String,
    val time: String
)

data class SickLeave(
    val id: String,
    val doctorName: String,
    val fromDate: String,
    val toDate: String,
    val days: Int,
    val verificationCode: String
)

data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String,
    val iqamaNumber: String = "",
    val dateOfBirth: String = ""
)

data class InsuranceCard(
    val provider: String,
    val memberId: String,
    val validUntil: String,
    val status: String              // Active / Pending approval
)

enum class ApprovalStatus { PENDING, APPROVED, REJECTED }

data class ApprovalRequest(
    val id: String,
    val patientName: String,
    val provider: String,
    val service: String,
    val amountSar: Int,
    val status: ApprovalStatus
)

data class ChatMessage(val fromUser: Boolean, val text: String)
