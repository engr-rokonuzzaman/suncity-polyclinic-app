package com.suncitypolyclinicsa.app.data

/** Roles mirror the SME Printer Hub system: everyone registers as PATIENT;
 *  an admin grants the ADMIN role afterwards (Firestore users/{uid}.role).
 *  The admin UI renders ONLY for Role.ADMIN — patients never see it. */
enum class Role { PATIENT, ADMIN }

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
    val note: String = ""           // e.g. "On leave" — from the clinic site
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
    val status: BookingStatus = BookingStatus.CONFIRMED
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

data class Prescription(
    val id: String,
    val doctorName: String,
    val date: String,
    val medicines: List<String>,
    val refillDue: String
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
