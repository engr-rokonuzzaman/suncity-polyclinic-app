package com.suncitypolyclinicsa.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.suncitypolyclinicsa.app.data.ApprovalRequest
import com.suncitypolyclinicsa.app.data.ApprovalStatus
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.BookingStatus
import com.suncitypolyclinicsa.app.data.ChatMessage
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.DayPart
import com.suncitypolyclinicsa.app.data.Doctor
import com.suncitypolyclinicsa.app.data.FamilyMember
import com.suncitypolyclinicsa.app.data.FoodRule
import com.suncitypolyclinicsa.app.data.LabReport
import com.suncitypolyclinicsa.app.data.LocalStore
import com.suncitypolyclinicsa.app.data.ReportStatus
import com.suncitypolyclinicsa.app.data.Announcement
import com.suncitypolyclinicsa.app.data.AuditEntry
import com.suncitypolyclinicsa.app.data.EquipmentItem
import com.suncitypolyclinicsa.app.data.ImagingOrder
import com.suncitypolyclinicsa.app.data.ImagingStatus
import com.suncitypolyclinicsa.app.data.InventoryItem
import com.suncitypolyclinicsa.app.data.LabOrder
import com.suncitypolyclinicsa.app.data.LabOrderStatus
import com.suncitypolyclinicsa.app.data.LeaveRequest
import com.suncitypolyclinicsa.app.data.Prescription
import com.suncitypolyclinicsa.app.data.RegisteredPatient
import com.suncitypolyclinicsa.app.data.Requisition
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.data.StaffAccount
import com.suncitypolyclinicsa.app.data.StaffData
import com.suncitypolyclinicsa.app.data.VitalRecord
import com.suncitypolyclinicsa.app.data.SampleCollectionRequest
import com.suncitypolyclinicsa.app.data.ScannedPrescription
import com.suncitypolyclinicsa.app.data.SickLeave
import com.suncitypolyclinicsa.app.data.UserProfile
import com.suncitypolyclinicsa.app.data.isFirebaseConfigured
import com.suncitypolyclinicsa.app.i18n.I18n
import com.suncitypolyclinicsa.app.i18n.Language
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LocalStore(app)

    var language by mutableStateOf(Language.ARABIC) // Arabic-first
        private set
    val t: Map<String, String> get() = I18n.strings(language)
    fun s(key: String): String = t[key] ?: key

    var firebaseConfigured by mutableStateOf(isFirebaseConfigured(app))
        private set
    val isDemoMode: Boolean get() = !firebaseConfigured

    var profile by mutableStateOf<UserProfile?>(null)
        private set

    // v2.3: QR scanner open state, hoisted so the root system-back handler
    // can close the scanner first (before leaving the Verify screen).
    var qrScannerOpen by mutableStateOf(true)

    val isSignedIn: Boolean get() = profile != null
    val isAdmin: Boolean get() = profile?.role == Role.ADMIN || profile?.role == Role.SUPER_ADMIN
    val isStaff: Boolean get() = profile?.role != null && profile?.role != Role.PATIENT

    var bookings = mutableStateListOf<Booking>()
        private set
    var family = mutableStateListOf<FamilyMember>()
        private set
    var reports = mutableStateListOf<LabReport>()
        private set
    var approvals = mutableStateListOf<ApprovalRequest>()
        private set
    var doctorOnDuty = mutableStateMapOf<String, Boolean>()
        private set
    var chatMessages = mutableStateListOf<ChatMessage>()
        private set

    // v2: Owner Demo mode — hides "Sample"/"Demo" labels from the owner's
    // eyes (the data inside is still demo; রোকন knows). Default ON for the
    // owner demo; the Settings screen always shows the toggle + note.
    var ownerDemo by mutableStateOf(true)
        private set
    val hideSampleLabels: Boolean get() = isDemoMode && ownerDemo

    // v2 §5.2: home sample collection requests (requests only, never bookings)
    var sampleRequests = mutableStateListOf<SampleCollectionRequest>()
        private set

    // v2 §5.3: report-ready notices (report ids released by the admin in demo)
    var reportNotices = mutableStateListOf<String>()
        private set

    // v2 §5.2: admin can switch home sample collection requests off (UI only)
    var homeSampleEnabled by mutableStateOf(true)

    // v2.2: prescriptions the patient photographed (on-device demo storage)
    var scannedPrescriptions = mutableStateListOf<ScannedPrescription>()
        private set

    // ---- v3.0: super-app staff state (SAMPLE data — see StaffData) ----
    var labOrders = mutableStateListOf<LabOrder>()
        private set
    var imagingOrders = mutableStateListOf<ImagingOrder>()
        private set
    var staffAccounts = mutableStateListOf<StaffAccount>()
        private set
    var inventoryItems = mutableStateListOf<InventoryItem>()
        private set
    var equipmentItems = mutableStateListOf<EquipmentItem>()
        private set
    var leaveRequests = mutableStateListOf<LeaveRequest>()
        private set
    var requisitions = mutableStateListOf<Requisition>()
        private set
    var registeredPatients = mutableStateListOf<RegisteredPatient>()
        private set
    var vitalRecords = mutableStateListOf<VitalRecord>()
        private set
    var writtenPrescriptions = mutableStateListOf<Prescription>()
        private set
    var dispensingLog = mutableStateListOf<String>()
        private set
    var announcements = mutableStateListOf<Announcement>()
        private set
    /** Append-only audit log (v3.0, blueprint Ch. 8/16). No delete API. */
    var auditLog = mutableStateListOf<AuditEntry>()
        private set

    var booted by mutableStateOf(false)
        private set

    // Booking draft
    var draftDoctorId by mutableStateOf("")
    var draftDate by mutableStateOf(LocalDate.now().plusDays(1))
    var draftTime by mutableStateOf("")
    var draftKind by mutableStateOf(BookingKind.CONSULTATION)
    var draftPackageId by mutableStateOf("")
    var draftMedicalType by mutableStateOf("")

    init {
        viewModelScope.launch {
            store.getLanguage()?.let { code ->
                language = Language.entries.firstOrNull { it.code == code } ?: Language.ARABIC
            }
            store.getOwnerDemo()?.let { ownerDemo = it }
            profile = store.loadProfile()
            bookings.addAll(store.loadBookings())
            family.addAll(store.loadFamily())
            scannedPrescriptions.addAll(store.loadScans())
            auditLog.addAll(store.loadAudit())
            booted = true
        }
        reports.addAll(ClinicData.sampleReports)
        approvals.addAll(ClinicData.sampleApprovals)
        // v3.0: staff sample data (demo only — StaffData).
        labOrders.addAll(StaffData.sampleLabOrders)
        imagingOrders.addAll(StaffData.sampleImagingOrders)
        staffAccounts.addAll(StaffData.sampleStaff)
        inventoryItems.addAll(StaffData.sampleInventory)
        equipmentItems.addAll(StaffData.sampleEquipment)
        leaveRequests.addAll(StaffData.sampleLeaveRequests)
        requisitions.addAll(StaffData.sampleRequisitions)
        ClinicData.doctors.forEach { doctorOnDuty[it.id] = it.onDuty }
    }

    /** Changes the UI language (and persists it). Named changeLanguage
     *  because the `language` property already generates setLanguage(). */
    fun changeLanguage(lang: Language) {
        language = lang
        viewModelScope.launch { store.saveLanguage(lang.code) }
    }

    /** Sets the signed-in profile (real Firebase UID path). */
    fun setSignedInProfile(p: UserProfile) {
        profile = p
        viewModelScope.launch { store.saveProfile(p) }
    }

    /** Demo sign-in (used ONLY while Firebase is not linked). No OTP is
     *  faked: the profile is created locally and labelled demo in the UI. */
    fun demoSignIn(phoneE164: String) {
        val uid = "demo-${phoneE164.filter { it.isDigit() }}"
        profile = UserProfile(uid = uid, phoneE164 = phoneE164)
        viewModelScope.launch { store.saveProfile(profile!!) }
    }

    fun completeProfile(
        name: String, iqama: String, dob: String, gender: String,
        insurance: String, memberId: String
    ) {
        val current = profile ?: return
        profile = current.copy(
            name = name, iqamaNumber = iqama, dateOfBirth = dob, gender = gender,
            insuranceProvider = insurance, insuranceMemberId = memberId,
            profileComplete = true
        )
        viewModelScope.launch { store.saveProfile(profile!!) }
    }

    /** Demo admin preview (Firebase not linked yet). Clearly labelled demo;
     *  when Firebase is linked, staff sign-in goes through Firebase Auth and
     *  the Firestore role check instead. */
    fun demoAdminPreview() {
        demoStaffPreview(Role.ADMIN)
    }

    /** v3.0: demo preview of ANY staff role (demo mode only — the staff
     *  login screen labels this clearly; production roles come only from
     *  admin assignment, never from a picker). The demo profile takes the
     *  matching sample staff account's id/name so the own-role rule in
     *  assignRole() can be exercised honestly in the demo. */
    fun demoStaffPreview(role: Role) {
        val account = StaffData.sampleStaff.firstOrNull { it.role == role }
        profile = UserProfile(
            uid = account?.id ?: "demo-${role.name.lowercase()}",
            phoneE164 = account?.phone ?: "+966500000000",
            name = account?.name ?: role.name,
            role = role, profileComplete = true
        )
        viewModelScope.launch { store.saveProfile(profile!!) }
        audit("Demo staff sign-in", "Preview as ${role.name}")
    }

    /** v3.0: landing route for a role after sign-in. Patients go to the
     *  patient home; admins to the command center; every other staff role
     *  to its own dashboard (staff_home). */
    fun routeForRole(role: Role): String = when (role) {
        Role.PATIENT -> "home"
        Role.ADMIN, Role.SUPER_ADMIN -> "admin"
        else -> "staff_home"
    }

    fun signOut() {
        profile = null
        viewModelScope.launch { store.clearProfile() }
    }

    fun nextToken(): Int = (bookings.maxOfOrNull { it.token } ?: 0) + 1

    fun addBooking(booking: Booking) {
        bookings.add(0, booking)
        viewModelScope.launch { store.saveBookings(bookings) }
    }

    fun changeOwnerDemo(on: Boolean) {
        ownerDemo = on
        viewModelScope.launch { store.saveOwnerDemo(on) }
    }

    fun cancelBooking(id: String) {
        val idx = bookings.indexOfFirst { it.id == id }
        if (idx >= 0) {
            bookings[idx] = bookings[idx].copy(status = BookingStatus.CANCELLED)
            viewModelScope.launch { store.saveBookings(bookings) }
        }
    }

    /** v2 §3.6: move a CONFIRMED booking to a new date/time (status stays). */
    fun rescheduleBooking(id: String, date: LocalDate, time: String) {
        val idx = bookings.indexOfFirst { it.id == id }
        if (idx >= 0 && bookings[idx].status == BookingStatus.CONFIRMED) {
            bookings[idx] = bookings[idx].copy(date = date.toString(), time = time)
            viewModelScope.launch { store.saveBookings(bookings) }
        }
    }

    /** v2 §5.2: file a home sample collection REQUEST (not a booking). */
    fun requestSampleCollection(req: SampleCollectionRequest) {
        sampleRequests.add(0, req)
    }

    // ---- v2.2: Verify (QR scan + ID lookup) against on-device records ----
    // The records are DEMO records on this phone until the clinic backend
    // is connected (Phase C). An unknown code is NEVER a pass — it is a
    // clear NOT VERIFIED result.

    sealed interface VerifyResult {
        data class Report(val report: LabReport) : VerifyResult
        data class Prescription(val rx: com.suncitypolyclinicsa.app.data.Prescription) : VerifyResult
        data class SickLeave(val leave: com.suncitypolyclinicsa.app.data.SickLeave) : VerifyResult
        data class Booking(val booking: com.suncitypolyclinicsa.app.data.Booking) : VerifyResult
        data object NotFound : VerifyResult
    }

    /** Looks a report / prescription / sick leave / booking up by report
     *  id, verification code (SC-2026-XXXX / SC-RX-2026-XXX /
     *  SC-SL-2026-XXX) or booking reference (SC-<token>-<date>) / token. */
    fun lookupId(queryRaw: String): VerifyResult {
        val q = queryRaw.trim().uppercase()
        if (q.isEmpty()) return VerifyResult.NotFound
        ClinicData.sampleReports.firstOrNull {
            it.id.equals(q, ignoreCase = true) || it.verificationCode.equals(q, ignoreCase = true)
        }?.let { return VerifyResult.Report(it) }
        ClinicData.samplePrescriptions.firstOrNull {
            it.id.equals(q, ignoreCase = true) || it.verificationCode.equals(q, ignoreCase = true)
        }?.let { return VerifyResult.Prescription(it) }
        ClinicData.sampleSickLeaves.firstOrNull {
            it.verificationCode.equals(q, ignoreCase = true)
        }?.let { return VerifyResult.SickLeave(it) }
        (bookings + ClinicData.sampleAdminBookings).firstOrNull { b ->
            b.id.equals(q, ignoreCase = true) ||
                b.token.toString() == q ||
                ("SC-${b.token}-${b.date}").equals(q, ignoreCase = true)
        }?.let { return VerifyResult.Booking(it) }
        return VerifyResult.NotFound
    }

    /** Verifies a scanned QR payload: pulls the Suncity code out of the
     *  text (the QR contains the verification sentence, not just the code)
     *  and looks it up. Anything without a known code is NOT VERIFIED. */
    fun verifyScanned(raw: String): VerifyResult {
        val code = Regex("SC-(?:RX-|SL-)?2026-\\d{4}", RegexOption.IGNORE_CASE)
            .find(raw)?.value ?: return VerifyResult.NotFound
        return lookupId(code)
    }

    /** v2.2: save a scanned prescription (photo already stored on-device). */
    fun addScannedPrescription(scan: ScannedPrescription) {
        scannedPrescriptions.add(0, scan)
        viewModelScope.launch { store.saveScans(scannedPrescriptions) }
    }

    fun addFamilyMember(member: FamilyMember) {
        family.add(member)
        viewModelScope.launch { store.saveFamily(family) }
    }

    fun releaseReport(id: String) {
        val idx = reports.indexOfFirst { it.id == id }
        if (idx >= 0) {
            reports[idx] = reports[idx].copy(status = ReportStatus.RELEASED)
            // v2 §5.3: the patient sees an in-app "your report is ready" notice.
            if (id !in reportNotices) reportNotices.add(id)
        }
    }

    fun decideApproval(id: String, approved: Boolean) {
        val idx = approvals.indexOfFirst { it.id == id }
        if (idx >= 0) approvals[idx] = approvals[idx].copy(
            status = if (approved) ApprovalStatus.APPROVED else ApprovalStatus.REJECTED
        )
    }

    fun toggleDoctorDuty(id: String) {
        doctorOnDuty[id] = !(doctorOnDuty[id] ?: true)
    }

    // ---- v3.0: super-app staff domain ----
    // Audit: append-only. There is no delete/clear anywhere in the app.

    /** Records one audit entry (actor = current profile). Persists to
     *  LocalStore. Called by every staff action that changes data. */
    fun audit(action: String, details: String) {
        val me = profile
        auditLog.add(
            AuditEntry(
                id = "au-${System.currentTimeMillis()}-${auditLog.size}",
                timeMillis = System.currentTimeMillis(),
                actor = me?.name?.ifBlank { "System" } ?: "System",
                actorRole = me?.role ?: Role.PATIENT,
                action = action, details = details
            )
        )
        viewModelScope.launch { store.saveAudit(auditLog) }
    }

    /**
     * Assigns a staff role (blueprint Ch. 3, unchangeable rules).
     * Returns null on success, or a string KEY for the error message.
     * - Only ADMIN / SUPER_ADMIN may assign.
     * - SUPER_ADMIN may be granted only by an existing SUPER_ADMIN.
     * - Nobody may change their own role.
     * Real enforcement is server-side on every request (Ch. 16); this is
     * the client-side gate for the demo until the backend exists.
     */
    fun assignRole(accountId: String, newRole: Role): String? {
        val me = profile ?: return "adminOnlyNote"
        if (me.role != Role.ADMIN && me.role != Role.SUPER_ADMIN) return "adminOnlyNote"
        val idx = staffAccounts.indexOfFirst { it.id == accountId }
        if (idx < 0) return "notFoundText"
        val account = staffAccounts[idx]
        if (account.id == me.uid) return "ownRoleDenied"
        if (newRole == Role.SUPER_ADMIN && me.role != Role.SUPER_ADMIN) return "grantSuperAdminDenied"
        if (account.role == newRole) return null
        staffAccounts[idx] = account.copy(role = newRole)
        audit("Role assigned", "${account.name} → ${newRole.name} (by ${me.name})")
        return null
    }

    /** Revokes / restores a staff account's access (staff exit, Ch. 16).
     *  Only admins. Revoked accounts cannot sign in (demo: shown inactive). */
    fun setStaffActive(accountId: String, active: Boolean): String? {
        val me = profile ?: return "adminOnlyNote"
        if (me.role != Role.ADMIN && me.role != Role.SUPER_ADMIN) return "adminOnlyNote"
        val idx = staffAccounts.indexOfFirst { it.id == accountId }
        if (idx < 0) return "notFoundText"
        if (staffAccounts[idx].id == me.uid) return "ownRoleDenied"
        staffAccounts[idx] = staffAccounts[idx].copy(active = active)
        audit(if (active) "Staff access restored" else "Staff access revoked", staffAccounts[idx].name)
        return null
    }

    // ---- Lab flow (blueprint Ch. 9 Detail A) ----
    fun advanceLabOrder(id: String, next: LabOrderStatus) {
        val idx = labOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        labOrders[idx] = labOrders[idx].copy(status = next)
        audit("Lab order ${next.name}", "${labOrders[idx].patientName} — ${labOrders[idx].testName}")
    }

    fun enterLabResult(id: String, result: String, critical: Boolean) {
        val idx = labOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        labOrders[idx] = labOrders[idx].copy(
            status = LabOrderStatus.RESULT_ENTERED, resultText = result, critical = critical
        )
        audit("Lab result entered", "${labOrders[idx].patientName} — ${labOrders[idx].testName}")
        if (critical) audit(
            "Critical value alert",
            "${labOrders[idx].patientName} — ${labOrders[idx].testName}: pathologist and doctor notified (demo)"
        )
    }

    /**
     * Pathologist approves a lab order: the linked patient report is
     * RELEASED (so it appears in the patient's Reports with QR
     * verification). Without approval no report reaches the patient.
     */
    fun approveLabOrder(id: String) {
        val idx = labOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        val order = labOrders[idx]
        labOrders[idx] = order.copy(status = LabOrderStatus.APPROVED)
        if (order.reportId.isNotEmpty()) releaseReport(order.reportId)
        audit("Lab report approved & released", "${order.patientName} — ${order.testName}")
    }

    fun returnLabOrder(id: String, reason: String) {
        val idx = labOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        labOrders[idx] = labOrders[idx].copy(status = LabOrderStatus.RETURNED, returnReason = reason)
        audit("Lab report returned for correction", "${labOrders[idx].patientName} — ${labOrders[idx].testName}: $reason")
    }

    // ---- Imaging flow (blueprint Ch. 9 Detail A) ----
    fun submitImagingReport(id: String, text: String) {
        val idx = imagingOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        imagingOrders[idx] = imagingOrders[idx].copy(status = ImagingStatus.REPORTED, reportText = text)
        audit("Imaging report written", "${imagingOrders[idx].patientName} — ${imagingOrders[idx].studyName}")
    }

    fun approveImaging(id: String) {
        val idx = imagingOrders.indexOfFirst { it.id == id }
        if (idx < 0) return
        imagingOrders[idx] = imagingOrders[idx].copy(status = ImagingStatus.APPROVED)
        audit("Imaging report approved & signed", "${imagingOrders[idx].patientName} — ${imagingOrders[idx].studyName}")
    }

    // ---- Doctor workspace ----
    fun addWrittenPrescription(rx: Prescription) {
        writtenPrescriptions.add(0, rx)
        audit("E-prescription written", "${rx.doctorName} — ${rx.verificationCode}")
    }

    // ---- Pharmacy ----
    fun dispensePrescription(rxId: String) {
        val label = "$rxId • ${s("dispensed")} • ${profile?.name ?: ""}"
        if (label !in dispensingLog) dispensingLog.add(0, label)
        audit("Prescription dispensed", rxId)
    }

    // ---- Reception ----
    fun registerPatient(name: String, phone: String): RegisteredPatient {
        val healthId = "SC-2026-%04d".format(1000 + registeredPatients.size + 1)
        val p = RegisteredPatient(
            id = "reg-${System.currentTimeMillis()}",
            name = name, phone = phone, healthId = healthId,
            date = LocalDate.now().toString()
        )
        registeredPatients.add(0, p)
        audit("Patient registered", "$name — $healthId")
        return p
    }

    // ---- Nursing ----
    fun addVitalRecord(record: VitalRecord) {
        vitalRecords.add(0, record)
        audit("Vitals recorded", "${record.patientName} — BP ${record.bloodPressure}")
    }

    // ---- HR / Inventory back office ----
    fun decideLeave(id: String, approved: Boolean) {
        val idx = leaveRequests.indexOfFirst { it.id == id }
        if (idx < 0) return
        leaveRequests[idx] = leaveRequests[idx].copy(
            status = if (approved) ApprovalStatus.APPROVED else ApprovalStatus.REJECTED
        )
        audit("Leave ${if (approved) "approved" else "rejected"}",
            "${leaveRequests[idx].staffName} — ${leaveRequests[idx].days} days")
    }

    fun decideRequisition(id: String, approved: Boolean) {
        val idx = requisitions.indexOfFirst { it.id == id }
        if (idx < 0) return
        requisitions[idx] = requisitions[idx].copy(
            status = if (approved) ApprovalStatus.APPROVED else ApprovalStatus.REJECTED
        )
        audit("Requisition ${if (approved) "approved" else "rejected"}",
            "${requisitions[idx].item} × ${requisitions[idx].quantity}")
    }

    fun addAnnouncement(title: String, body: String) {
        announcements.add(
            0,
            Announcement("an-${System.currentTimeMillis()}", title, body, LocalDate.now().toString())
        )
        audit("Announcement sent", title)
    }

    // ---- Dates: Gregorian + Hijri (both shown on the booking date strip) ----
    fun nextDays(count: Int = 14): List<LocalDate> =
        (0 until count).map { LocalDate.now().plusDays(it.toLong()) }

    fun formatGregorian(date: LocalDate): String {
        val locale = when (language) {
            Language.ARABIC -> Locale("ar")
            Language.BENGALI -> Locale("bn")
            Language.ENGLISH -> Locale.ENGLISH
        }
        return date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale))
    }

    fun formatHijri(date: LocalDate): String {
        return try {
            val hijri = HijrahDate.from(date)
            val locale = when (language) {
                Language.ARABIC -> Locale("ar")
                Language.BENGALI -> Locale("bn")
                Language.ENGLISH -> Locale.ENGLISH
            }
            hijri.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
        } catch (_: Exception) { "" }
    }

    // ---- AI Doctor (v2 §6): rule-based answers built ONLY from ClinicData
    //      and verified clinic facts. Never a diagnosis, never treatment
    //      advice, never a guessed dose. Unknown question -> clinic number.
    fun sendChat(text: String) {
        chatMessages.add(ChatMessage(fromUser = true, text = text))
        chatMessages.add(ChatMessage(fromUser = false, text = answerFor(text)))
    }

    private fun pkgName(pkg: com.suncitypolyclinicsa.app.data.HealthPackage): String = when (language) {
        Language.ARABIC -> pkg.nameAr
        Language.BENGALI -> pkg.nameBn
        else -> pkg.nameEn
    }

    private fun doctorDutyLine(d: Doctor): String {
        val off = if (d.offDay.isNotEmpty()) " • ${s("offDay")}: ${d.offDay}" else ""
        val leave = if (!d.onDuty) " • ${s("onLeave")}" else ""
        return "${d.name} — ${s("duty")}: ${d.dutyStart} – ${d.dutyEnd}$off$leave"
    }

    /** Word/phrase matcher: single words match whole words only (so the
     *  Arabic greeting "السلام عليكم" does not match the doctor "علي"). */
    private fun matches(q: String, kw: String): Boolean {
        return if (' ' in kw) kw in q
        else q.split(' ', '،', '؟', '?', '.', ',', '!', '۔', '।').any { it == kw }
    }

    private fun has(q: String, vararg kws: String): Boolean = kws.any { matches(q, it) }

    private val doctorNameKeywords = mapOf(
        "d01" to listOf("mujibur", "rahman", "মুজিবুর", "مجيب"),
        "d02" to listOf("anwarul", "আনোয়ারুল", "أنوار"),
        "d03" to listOf("tariq", "তারিক", "طارق"),
        "d04" to listOf("mahmudul", "মাহমুদুল", "محمود"),
        "d05" to listOf("imran ahmad", "imran", "ahmad", "ইমরান আহমদ", "ইমরান", "أحمد"),
        "d06" to listOf("shafqat", "ali", "শাফকাত", "شفقت"),
        "d07" to listOf("ansary", "আনসারি", "أنصاري"),
        "d08" to listOf("afroza khanum", "afroza", "khanum", "আফরোজা খানম", "আফরোজা", "أفروزا"),
        "d09" to listOf("afroza ahmed", "আফরোজা আহমেদ", "أفروزا"),
        "d10" to listOf("zeb", "জেব", "زيب"),
        "d11" to listOf("shahanoor", "শাহানুর", "شهانور"),
        "d12" to listOf("sidra", "সিদরা", "سدرة"),
        "d13" to listOf("ilyas", "ইলিয়াস", "إلياس"),
        "d14" to listOf("ijaz", "ইজাজ", "إعجاز"),
        "d15" to listOf("imran khan", "ইমরান খান", "عمران"),
        "d16" to listOf("sher", "rafiq", "শের", "شير"),
        "d17" to listOf("raja", "ahmed", "রাজা", "راجا"),
        "d18" to listOf("mousumi", "মৌসুমী", "موسومي")
    )

    private fun answerFor(text: String): String {
        val q = text.lowercase()
        val bn = language == Language.BENGALI
        val en = language == Language.ENGLISH
        fun pick(ar: String, enT: String, bnT: String) = when {
            bn -> bnT; en -> enT; else -> ar
        }
        val info = s("generalInfoOnly")
        fun wrap(body: String) = "$body\n\n$info"
        val clinicCall = pick(
            "لأي سؤال آخر اتصل بالعيادة على 053 453 4808.",
            "For anything else, call the clinic on 053 453 4808.",
            "আর কিছু জানতে ক্লিনিকে কল করুন 053 453 4808।"
        )

        // 1. Urgent symptoms — always first.
        if (has(q, "chest pain", "বুকে ব্যথা", "ألم في الصدر", "breath", "শ্বাসকষ্ট", "ضيق تنفس",
                "unconscious", "অজ্ঞান", "إغماء", "heavy bleeding", "ভারী রক্তপাত", "نزيف")) {
            return wrap(pick(
                "هذه أعراض خطيرة — اتصل الآن بالإسعاف على 997 أو بالطوارئ على 055 885 1003، وتوجّه إلى أقرب طوارئ فورًا.",
                "These can be serious symptoms — call an ambulance on 997 or emergency on 055 885 1003 now, and go to the nearest emergency department immediately.",
                "এগুলো গুরুতর লক্ষণ হতে পারে — এখনই অ্যাম্বুলেন্স 997 বা জরুরি নম্বর 055 885 1003-এ কল করুন, আর নিকটস্থ জরুরি বিভাগে যান।"
            ))
        }

        // 2. A doctor's duty hours by name.
        val matchedDoctors = ClinicData.doctors.filter { d ->
            (doctorNameKeywords[d.id] ?: emptyList()).any { matches(q, it) }
        }
        if (matchedDoctors.isNotEmpty()) {
            return wrap(matchedDoctors.joinToString("\n") { doctorDutyLine(it) })
        }

        // 3. Department -> its doctors.
        val deptId = when {
            has(q, "family", "ফ্যামিলি", "الأسرة") -> "family"
            has(q, "pediatric", "child", "শিশু", "الأطفال") -> "peds"
            has(q, "internal", "ইন্টারনাল", "الباطني") -> "internal"
            has(q, "eye", "ophthalm", "চক্ষু", "العيون") -> "ophth"
            has(q, "ortho", "bone", "অর্থো", "العظام") -> "ortho"
            has(q, "gyn", "women", "obstetric", "প্রসূতি", "স্ত্রী", "النساء", "التوليد") -> "obgyn"
            has(q, "dental", "tooth", "teeth", "ডেন্টাল", "দাঁত", "الأسنان") -> "dental"
            has(q, "general medicine", "general", "জেনারেল", "الطب العام") -> "gp"
            else -> null
        }
        if (deptId != null) {
            val dept = ClinicData.departments.firstOrNull { it.id == deptId }
            val docs = ClinicData.doctors.filter { it.departmentId == deptId }
            val deptName = when (language) {
                Language.ARABIC -> dept?.nameAr ?: ""
                Language.BENGALI -> dept?.nameBn ?: ""
                else -> dept?.nameEn ?: ""
            }
            return wrap("$deptName:\n" + docs.joinToString("\n") { doctorDutyLine(it) })
        }

        // 4. Who is on duty today / next free slot.
        if (has(q, "today", "আজ", "اليوم", "on duty now", "এখন ডিউটিতে", "يعمل الآن")) {
            val onDuty = doctorsOnDutyToday()
            val slot = nextFreeSlot()
            val body = if (onDuty.isEmpty()) {
                pick("لا يوجد طبيب مناوب الآن. الطوارئ تعمل ٢٤ ساعة على 055 885 1003.",
                    "No doctor is on duty right now. Emergency runs 24 hours on 055 885 1003.",
                    "এখন কোনো ডাক্তার ডিউটিতে নেই। জরুরি সেবা ২৪ ঘণ্টা চলে — 055 885 1003।")
            } else {
                val lines = onDuty.joinToString("\n") { doctorDutyLine(it) }
                val slotLine = slot?.let { "\n${s("nextFreeSlot")}: $it" } ?: "\n${s("noSlotToday")}"
                "${s("doctorsOnDutyToday")}:\n$lines$slotLine"
            }
            return wrap(body)
        }

        // 5. Package prices (only when the question is about a package/price).
        val packageContext = has(q, "package", "price", "cost", "প্যাকেজ", "দাম", "باقة", "سعر",
            "profile", "প্রোফাইল", "চেকআপ", "فحص")
        val pkgId = when {
            has(q, "full body", "ফুল বডি", "فحص شامل") -> "pkg_fullbody"
            packageContext && has(q, "diabetes", "ডায়াবেটিস", "السكري") -> "pkg_diabetes"
            packageContext && has(q, "liver", "লিভার", "الكبد") -> "pkg_liver"
            packageContext && has(q, "kidney", "কিডনি", "الكلى") -> "pkg_kidney"
            packageContext && has(q, "basic health", "বেসিক হেলথ", "الأساسية") -> "pkg_basic"
            packageContext && has(q, "thyroid", "থাইরয়েড", "الغدة") -> "pkg_thyroid"
            packageContext && has(q, "cbc", "সিবিসি", "صورة الدم") -> "pkg_cbc"
            packageContext && has(q, "fever", "জ্বর", "الحمى") -> "pkg_fever"
            packageContext && has(q, "vitamin", "ভিটামিন", "فيتامين") -> "pkg_vitamin"
            else -> null
        }
        if (pkgId != null) {
            val pkg = ClinicData.packages.first { it.id == pkgId }
            val price = if (pkg.priceSar != null) "${pkg.priceSar} ${s("sar")}" else s("priceConfirmedAtBooking")
            val tests = pkg.tests.take(5).joinToString(", ")
            return wrap("${pkgName(pkg)} — $price • ${pkg.testsCount} ${s("testsIncluded")}\n$tests")
        }

        // 6. Compare packages.
        if (has(q, "compare", "তুলনা", "قارن", "مقارنة")) {
            return wrap(pick(
                "يمكنك مقارنة ٢–٣ باقات من صفحة «باقات الفحص»: اختر الباقات وسترى السعر وعدد الفحوصات جنبًا إلى جنب.",
                "You can compare 2–3 packages from the Health packages page: pick the packages and see price and test count side by side.",
                "হেলথ প্যাকেজ পেজ থেকে ২–৩টা প্যাকেজ তুলনা করতে পারেন: প্যাকেজ বেছে নিলেই দাম আর টেস্টের সংখ্যা পাশাপাশি দেখা যাবে।"
            ))
        }

        // 7. Medical certificates: Iqama / Baladiya / Driving.
        if (has(q, "iqama", "ইকামা", "إقامة")) {
            return wrap(pick(
                "فحص الإقامة متاح في العيادة للرجال والنساء. احجزه من قسم «الشهادات الطبية» وسيصلك إشعار عند صدور الشهادة.",
                "Iqama medical is available at the clinic for men and women. Book it from Medical certificates and you will be notified when the certificate is ready.",
                "ইকামা মেডিকেল ক্লিনিকে পুরুষ ও মহিলা সবার জন্য আছে। মেডিকেল সার্টিফিকেট বিভাগ থেকে বুক করুন — সার্টিফিকেট তৈরি হলে জানিয়ে দেওয়া হবে।"
            ))
        }
        if (has(q, "baladiya", "বালাদিয়া", "البلدية")) {
            return wrap(pick(
                "فحص البلدية متاح في العيادة. احجزه من قسم «الشهادات الطبية».",
                "Baladiya medical is available at the clinic. Book it from Medical certificates.",
                "বালাদিয়া মেডিকেল ক্লিনিকে আছে। মেডিকেল সার্টিফিকেট বিভাগ থেকে বুক করুন।"
            ))
        }
        if (has(q, "driving", "ড্রাইভিং", "رخصة", "قيادة")) {
            return wrap(pick(
                "فحص رخصة القيادة متاح في العيادة. احجزه من قسم «الشهادات الطبية».",
                "Driving licence medical is available at the clinic. Book it from Medical certificates.",
                "ড্রাইভিং লাইসেন্স মেডিকেল ক্লিনিকে আছে। মেডিকেল সার্টিফিকেট বিভাগ থেকে বুক করুন।"
            ))
        }

        // 8. Insurance.
        if (has(q, "insurance", "ইন্স্যুরেন্স", "বীমা", "تأمين")) {
            return wrap(pick(
                "نقبل أكثر من ٢٥ خطة تأمين، منها بوبا والتعاونية وشيلد وسايكو وسلامة. أضف بطاقة التأمين من المحفظة وتابع حالة الموافقة.",
                "We accept 25+ insurance plans, including Bupa, Tawuniya, Arabian Shield, SAICO and Salama. Add your insurance card in the Wallet and follow the approval status there.",
                "আমরা ২৫টির বেশি ইন্স্যুরেন্স প্ল্যান নিই — বুপা, তাউনিয়া, অ্যারাবিয়ান শিল্ড, সাইকো, সালামাসহ। ওয়ালেটে কার্ড যোগ করুন, অ্যাপ্রুভালের অবস্থা ওখানেই দেখতে পাবেন।"
            ))
        }

        // 9. Reports / verification.
        if (has(q, "report", "রিপোর্ট", "تقرير", "result", "রেজাল্ট", "نتيجة")) {
            return wrap(pick(
                "تقارير المختبر والأشعة في تبويب «التقارير» مع شرح مبسّط ورمز تحقق ورمز QR. أظهر الرمز عند الاستقبال للتحقق من التقرير.",
                "Lab and radiology reports are in the Reports tab, with a plain-language explanation, a verification code and a QR code. Show the code at the reception to verify the report.",
                "ল্যাব ও রেডিওলজি রিপোর্ট রিপোর্ট ট্যাবে আছে — সহজ ব্যাখ্যা, যাচাইকরণ কোড আর QR কোডসহ। রিপোর্ট যাচাই করতে রিসেপশনে কোডটি দেখান।"
            ))
        }

        // 10. Test preparation / fasting.
        if (has(q, "fasting", "খালি পেটে", "صائم", "صيام", "preparation", "প্রস্তুতি", "تحضير", "before test", "পরীক্ষার আগে")) {
            return wrap(pick(
                "تحضير الفحوصات: لفحص السكر الصائم والدهون والكوليسترول تعالَ صائمًا ٨–١٢ ساعة (الماء مسموح). للموجات فوق الصوتية للبطن يُفضَّل الصيام أيضًا. للأشعة أزل الأشياء المعدنية. للتأكيد اتصل بالعيادة 053 453 4808.",
                "Test preparation: for fasting sugar, lipids and cholesterol, come fasting 8–12 hours (water is fine). Fasting is also better for an abdomen ultrasound. For X-ray, remove metal items. Call the clinic on 053 453 4808 to confirm.",
                "টেস্টের প্রস্তুতি: খালি পেটের সুগার, লিপিড আর কোলেস্টেরলের জন্য ৮–১২ ঘণ্টা না খেয়ে আসুন (পানি খাওয়া যাবে)। পেটের আল্ট্রাসাউন্ডের জন্যও খালি পেটে আসা ভালো। এক্স-রের জন্য ধাতব জিনিস খুলে আসুন। নিশ্চিত হতে ক্লিনিকে কল করুন 053 453 4808।"
            ))
        }

        // 11. Home sample collection.
        if (has(q, "home sample", "হোম স্যাম্পল", "عينة منزلية", "home collection", "বাড়িতে নমুনা")) {
            return wrap(pick(
                "يمكنك طلب جمع عينة من المنزل من صفحة الباقات — هذا طلب فقط، وليس حجزًا مؤكدًا. ستتصل بك العيادة للتأكيد.",
                "You can request a home sample collection from the Packages page — this is a request only, not a confirmed booking. The clinic will call you to confirm.",
                "প্যাকেজ পেজ থেকে হোম স্যাম্পল সংগ্রহের অনুরোধ করতে পারেন — এটা শুধু অনুরোধ, নিশ্চিত বুকিং নয়। ক্লিনিক ফোনে নিশ্চিত করবে।"
            ))
        }

        // 12. Family.
        if (has(q, "family", "পরিবার", "عائلة")) {
            return wrap(pick(
                "يمكنك إضافة أفراد عائلتك من المحفظة الصحية ومتابعة تاريخ فحوصاتهم هناك.",
                "You can add family members in the Health wallet and see their test history there.",
                "হেলথ ওয়ালেটে পরিবারের সদস্য যোগ করতে পারেন, আর তাঁদের টেস্টের হিস্ট্রি ওখানেই দেখতে পাবেন।"
            ))
        }

        // 13. Pharmacy / prescription / medicine timing — from structured data.
        if (has(q, "prescription", "medicine", "pharmacy", "dose", "প্রেসক্রিপশন", "ওষুধ", "ফার্মেসি", "وصفة", "دواء", "صيدلية", "جرعة")) {
            val rxLines = ClinicData.samplePrescriptions.joinToString("\n") { rx ->
                val meds = rx.medicines.joinToString("\n") { m ->
                    val times = m.times.joinToString(" + ") { part ->
                        when (part) {
                            DayPart.MORNING -> s("takeMorning")
                            DayPart.NOON -> s("takeNoon")
                            DayPart.NIGHT -> s("takeNight")
                        }
                    }
                    val food = when (m.food) {
                        FoodRule.BEFORE_FOOD -> s("beforeFood")
                        FoodRule.AFTER_FOOD -> s("afterFood")
                        FoodRule.WITH_FOOD -> s("withFood")
                    }
                    "• ${m.name} — ${m.doseText}, $times, $food, ${m.days} ${s("daysCourse")}"
                }
                val status = if (rx.verified) s("prescriptionVerified") else s("prescriptionPendingVerification")
                "${rx.doctorName} (${rx.date}) — $status: ${rx.verificationCode}\n$meds"
            }
            return wrap(rxLines + "\n" + pick(
                "التفاصيل الكاملة في تبويب «الصيدلية». لا تغيّر أي جرعة دون سؤال الطبيب أو الصيدلي.",
                "Full details are in the Pharmacy tab. Never change a dose without asking the doctor or pharmacist.",
                "পুরো বিবরণ ফার্মেসি ট্যাবে আছে। ডাক্তার বা ফার্মাসিস্টকে না জিজ্ঞেস করে কোনো ডোজ বদলাবেন না।"
            ))
        }

        // 14. Emergency / ambulance.
        if (has(q, "emergency", "ambulance", "জরুরি", "অ্যাম্বুলেন্স", "طوارئ", "إسعاف")) {
            return wrap(pick(
                "للطوارئ اتصل الآن على ٠٥٥٨٨٥١٠٠٣، أو على العيادة ٠٥٣٤٥٣٤٨٠٨، أو بالإسعاف على ٩٩٧. زر الطوارئ في الصفحة الرئيسية يتصل مباشرة.",
                "For emergencies call 055 885 1003 now, or the clinic on 053 453 4808, or ambulance on 997. The emergency button on the home screen calls directly.",
                "জরুরি হলে এখনই 055 885 1003 নম্বরে কল করুন, অথবা ক্লিনিকে 053 453 4808, অথবা অ্যাম্বুলেন্স 997। হোম স্ক্রিনের জরুরি বোতাম সরাসরি কল করে।"
            ))
        }

        // 15. Address / map.
        if (has(q, "address", "location", "map", "ঠিকানা", "কোথায়", "عنوان", "خريطة", "where")) {
            return wrap(pick(
                "عنوان العيادة: سوق كيرالا، مقابل مركز جمال، البطحاء، الرياض. زر «الاتجاهات إلى العيادة» يفتح خرائط Google.",
                "Clinic address: Kerala Market, Opposite Markaz Jamal, Batha, Riyadh. The \"Directions to clinic\" button opens Google Maps.",
                "ক্লিনিকের ঠিকানা: কেরালা মার্কেট, মারকাজ জামালের বিপরীতে, বাথা, রিয়াদ। \"ক্লিনিকে যান\" বোতামে Google Maps খুলবে।"
            ))
        }

        // 16. Opening hours.
        if (has(q, "open", "hours", "timing", "খোলা", "সময়", "دوام", "ساعات")) {
            return wrap(pick(
                "أوقات الأطباء تظهر في صفحة كل طبيب. الطوارئ والإسعاف يعملان ٢٤ ساعة طوال أيام الأسبوع.",
                "Each doctor's duty hours are shown on their page. Emergency and ambulance run 24 hours, 7 days a week.",
                "প্রত্যেক ডাক্তারের ডিউটির সময় তাঁর পেজে দেখানো আছে। জরুরি ও অ্যাম্বুলেন্স সপ্তাহে ৭ দিন, ২৪ ঘণ্টা চলে।"
            ))
        }

        // 17. Contact / WhatsApp.
        if (has(q, "contact", "phone", "call", "whatsapp", "যোগাযোগ", "ফোন", "اتصال", "واتساب", "رقم")) {
            return wrap(pick(
                "هاتف العيادة: 053 453 4808 — والطوارئ: 055 885 1003 — والبريد: infosuncitypolyclinic@gmail.com. يمكنك أيضًا مراسلتنا على واتساب.",
                "Clinic phone: 053 453 4808 — emergency: 055 885 1003 — email: infosuncitypolyclinic@gmail.com. You can also message us on WhatsApp.",
                "ক্লিনিকের ফোন: 053 453 4808 — জরুরি: 055 885 1003 — ইমেইল: infosuncitypolyclinic@gmail.com। হোয়াটসঅ্যাপেও মেসেজ করতে পারেন।"
            ))
        }

        // 18. Cancel / reschedule.
        if (has(q, "cancel", "reschedule", "বাতিল", "পরিবর্তন", "إلغاء", "تغيير")) {
            return wrap(pick(
                "يمكنك إلغاء حجزك أو تغيير موعده من صفحة «حجوزاتي». اختر الحجز ثم «إلغاء» أو «إعادة جدولة».",
                "You can cancel or reschedule your booking from the My bookings page. Pick the booking, then Cancel or Reschedule.",
                "আমার বুকিং পেজ থেকে বুকিং বাতিল বা সময় বদলাতে পারেন। বুকিংটি বেছে নিয়ে বাতিল বা Reschedule করুন।"
            ))
        }

        // 19. Token / queue.
        if (has(q, "token", "টোকেন", "queue", "কিউ", "دور")) {
            val serving = nowServingToken()
            val line = serving?.let {
                pick("الدور الحالي في الانتظار: $it.", "Now serving token: $it.", "এখন চলছে টোকেন: $it।")
            } ?: ""
            return wrap(pick(
                "رقم الدور يظهر بعد تأكيد الحجز — أظهره عند الاستقبال. $line",
                "Your token number appears after the booking is confirmed — show it at the reception. $line",
                "বুকিং নিশ্চিত হলে টোকেন নম্বর দেখা যাবে — রিসেপশনে দেখান। $line"
            ))
        }

        // 20. Language.
        if (has(q, "language", "ভাষা", "لغة")) {
            return wrap(pick(
                "يمكنك تغيير اللغة (العربية / الإنجليزية / البنغالية) من صفحة «الإعدادات» أو من تبويب «المزيد».",
                "You can change the language (Arabic / English / Bengali) from the Settings page or the More tab.",
                "সেটিংস পেজ বা আরও ট্যাব থেকে ভাষা বদলাতে পারেন (আরবি / ইংরেজি / বাংলা)।"
            ))
        }

        // 21. Booking (generic). v2.1: also mention video consultations.
        if (has(q, "book", "বুক", "حجز", "موعد", "অ্যাপয়েন্টমেন্ট")) {
            return wrap(pick(
                "يمكنك الحجز من تبويب «الأطباء»: اختر الطبيب ثم التاريخ والوقت، وأدخل اسمك ورقم جوالك السعودي (05xxxxxxxx)، وستحصل على رقم دور مباشرة.",
                "You can book from the Doctors tab: pick a doctor, then a date and time, enter your name and Saudi mobile (05xxxxxxxx), and you will get a token number straight away.",
                "ডাক্তার ট্যাব থেকে বুক করতে পারেন: ডাক্তার বেছে নিন, তারপর তারিখ ও সময়, আপনার নাম আর সৌদি মোবাইল (05xxxxxxxx) দিন — সাথে সাথেই টোকেন নম্বর পাবেন।"
            ) + " " + s("bookVideoInfo"))
        }

        // 22. Symptoms — never diagnose; send to a doctor.
        if (has(q, "i have", "i feel", "আমার", "عندي", "أشعر", "pain", "ব্যথা", "ألم", "وجع",
                "cough", "কাশি", "سعال", "headache", "মাথা ব্যথা", "صداع", "dizzy", "মাথা ঘোরা", "دوخة",
                "vomit", "বমি", "قيء", "diarrhea", "ডায়রিয়া", "إسهال", "rash", "طفح",
                "sick", "অসুস্থ", "مريض", "fever", "জ্বর", "حمى")) {
            return wrap(pick(
                "لا أستطيع تشخيص المرض من الأعراض — يُرجى مراجعة طبيب في العيادة لفحصك. إذا ساءت الأعراض فجأة اتصل بالطوارئ 055 885 1003.",
                "I can't diagnose an illness from symptoms — please see a doctor at the clinic to be examined. If symptoms suddenly get worse, call emergency on 055 885 1003.",
                "লক্ষণ দেখে আমি রোগ নির্ণয় করতে পারি না — পরীক্ষার জন্য ক্লিনিকে ডাক্তার দেখান। লক্ষণ হঠাৎ খারাপ হলে জরুরি নম্বর 055 885 1003-এ কল করুন।"
            ))
        }

        // Default: what I can do.
        return wrap(pick(
            "أنا مايا، طبيب سون سيتي الذكي. أستطيع مساعدتك في: الحجوزات، أوقات الأطباء، الباقات وأسعارها، التقارير، التأمين، فحص الإقامة، الصيدلية والوصفات، والطوارئ. اسألني عن أي منها! $clinicCall",
            "I'm Maya, Suncity's AI Doctor. I can help with: bookings, doctors' duty hours, packages and prices, reports, insurance, Iqama medical, pharmacy and prescriptions, and emergency. Ask me about any of these! $clinicCall",
            "আমি মায়া, সানসিটির AI Doctor। সাহায্য করতে পারি: বুকিং, ডাক্তারের ডিউটির সময়, প্যাকেজ ও দাম, রিপোর্ট, ইন্স্যুরেন্স, ইকামা মেডিকেল, ফার্মেসি ও প্রেসক্রিপশন, জরুরি সেবা। যেকোনো একটা বিষয়ে জিজ্ঞেস করুন! $clinicCall"
        ))
    }

    // ---- v2 §3.4 / §5.6: Live Today helpers ----
    private val timeFmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)

    private fun parseTimeMinutes(text: String): Int? = runCatching {
        val t = LocalTime.parse(text.trim(), timeFmt)
        t.hour * 60 + t.minute
    }.getOrNull()

    private fun Doctor.isOnDutyAt(nowMin: Int): Boolean {
        val start = parseTimeMinutes(dutyStart) ?: return false
        var end = parseTimeMinutes(dutyEnd) ?: return false
        if (end <= start) end += 24 * 60 // window crosses midnight (04:00 PM – 12:00 AM)
        val n = if (nowMin < start && end > 24 * 60) nowMin + 24 * 60 else nowMin
        return n in start until end
    }

    fun isOnDutyToday(doctor: Doctor): Boolean {
        if (doctor.offDay.isNotBlank() &&
            doctor.offDay.equals(LocalDate.now().dayOfWeek.name, ignoreCase = true)) return false
        if (!(doctorOnDuty[doctor.id] ?: doctor.onDuty)) return false
        val now = LocalTime.now()
        return doctor.isOnDutyAt(now.hour * 60 + now.minute)
    }

    fun doctorsOnDutyToday(): List<Doctor> = ClinicData.doctors.filter { isOnDutyToday(it) }

    fun nextFreeSlot(): String? {
        val nowMin = LocalTime.now().let { it.hour * 60 + it.minute }
        return doctorsOnDutyToday()
            .flatMap { ClinicData.timeSlotsFor(it) }
            .mapNotNull { slot -> parseTimeMinutes(slot)?.let { it to slot } }
            .filter { it.first > nowMin }
            .minByOrNull { it.first }?.second
    }

    /** Demo queue head: the smallest CONFIRMED token among today's demo queue
     *  (admin sample bookings + the patient's own bookings). Never presented
     *  as the real live queue. */
    fun nowServingToken(): Int? =
        (ClinicData.sampleAdminBookings + bookings)
            .filter { it.status == BookingStatus.CONFIRMED }
            .minOfOrNull { it.token }
}
