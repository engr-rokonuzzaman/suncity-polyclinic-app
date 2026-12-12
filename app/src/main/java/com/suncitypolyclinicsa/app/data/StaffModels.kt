package com.suncitypolyclinicsa.app.data

/**
 * v3.0 — Super-app staff models.
 *
 * Roles come from the Master Product Blueprint (Chapter 3): 15 roles, each
 * with its own dashboard. A user NEVER picks their own role: public
 * registrations default to PATIENT and an admin assigns staff roles
 * (RoleStore.grantRole). In demo mode (no Firebase yet) the staff-login
 * screen offers a clearly-labelled demo role preview only.
 *
 * All staff data below is SAMPLE/DEMO data until the clinic HIS / backend
 * is connected. Nothing here is real patient data.
 */

/** Lab order workflow (blueprint Chapter 9 Detail A). A report reaches the
 *  patient ONLY after a pathologist approves it — approval releases the
 *  matching LabReport (see AppViewModel.approveLabOrder). */
enum class LabOrderStatus { COLLECTED, IN_LAB, TESTING, RESULT_ENTERED, APPROVED, RETURNED }

data class LabOrder(
    val id: String,
    val patientName: String,
    val testName: String,
    val reportId: String,           // "" when no patient report exists yet
    val status: LabOrderStatus,
    val resultText: String = "",
    val returnReason: String = "",
    val critical: Boolean = false
)

enum class ImagingStatus { ORDERED, REPORTED, APPROVED }

data class ImagingOrder(
    val id: String,
    val patientName: String,
    val studyName: String,          // e.g. "Chest X-ray", "Abdomen Ultrasound"
    val status: ImagingStatus,
    val reportText: String = ""
)

/** A staff account. In production these come from the server (admin-managed);
 *  in demo they are the sample roster in StaffData. `active = false` means
 *  access revoked (staff exit) — the account cannot sign in. */
data class StaffAccount(
    val id: String,
    val name: String,
    val role: Role,
    val department: String,
    val branch: String,
    val phone: String,
    val active: Boolean = true
)

/**
 * Append-only audit entry (blueprint Chapter 8/16). The audit log only
 * grows: there is NO delete or edit API anywhere in the app — not even
 * for an admin. Entries are persisted in LocalStore.
 */
data class AuditEntry(
    val id: String,
    val timeMillis: Long,
    val actor: String,
    val actorRole: Role,
    val action: String,
    val details: String
)

data class VitalRecord(
    val id: String,
    val patientName: String,
    val bloodPressure: String,
    val pulse: String,
    val temperature: String,
    val spo2: String,
    val weight: String,
    val date: String
)

data class InventoryItem(
    val id: String,
    val name: String,
    val category: String,           // Medicine / Reagent / Consumable / Equipment
    val quantity: Int,
    val unit: String,
    val expiry: String,
    val lowAt: Int                  // alert when quantity <= lowAt
)

data class EquipmentItem(
    val id: String,
    val name: String,
    val department: String,
    val lastService: String,
    val nextService: String,
    val status: String              // Working / Needs service / Out of order
)

data class LeaveRequest(
    val id: String,
    val staffName: String,
    val days: Int,
    val reason: String,
    val status: ApprovalStatus
)

data class Requisition(
    val id: String,
    val item: String,
    val quantity: Int,
    val department: String,
    val status: ApprovalStatus
)

data class RegisteredPatient(
    val id: String,
    val name: String,
    val phone: String,
    val healthId: String,           // generated demo Health ID, e.g. SC-2026-0001
    val date: String
)

data class Announcement(
    val id: String,
    val title: String,
    val body: String,
    val date: String
)

// ---------------------------------------------------------------------------
// HIS integration — DEFERRED (user decision 2026-12-12).
// ---------------------------------------------------------------------------
/**
 * The hospital runs its own data-management / HIS system. Access to it has
 * NOT been granted yet, so NO real sync is built in v3.0. This interface is
 * the clean integration layer the real adapter will implement once the
 * clinic gives access; until then [DeferredHisIntegration] is the only
 * implementation and it never pretends to connect. Do NOT invent an HIS
 * name, vendor, API or connection here.
 *
 * Open questions (also shown on the HIS Integration screen):
 *  1. HIS name / vendor — which system does the hospital run?
 *  2. API availability — does it expose an API for sync?
 *  3. Permission — owner + vendor permission to share data.
 */
interface HisIntegrationAdapter {
    /** True only when a real HIS connection is configured and authorised. */
    val isConnected: Boolean
    /** Attempts a sync. Returns NotConnected until a real adapter exists. */
    suspend fun syncNow(): HisSyncResult
}

sealed interface HisSyncResult {
    /** No HIS access yet — nothing was synced, nothing was faked. */
    data object NotConnected : HisSyncResult
    /** A real sync ran (only possible with a real adapter). */
    data class Success(val reportsSynced: Int, val registrationsSynced: Int) : HisSyncResult
    data class Failed(val reason: String) : HisSyncResult
}

/** The only HIS adapter in v3.0: honestly disconnected. */
object DeferredHisIntegration : HisIntegrationAdapter {
    override val isConnected: Boolean = false
    override suspend fun syncNow(): HisSyncResult = HisSyncResult.NotConnected
}
