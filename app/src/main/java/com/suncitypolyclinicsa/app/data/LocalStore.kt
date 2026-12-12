package com.suncitypolyclinicsa.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "suncity_prefs")

/**
 * On-device store (DataStore). Used for: language, the signed-in profile,
 * the local role copy, and the patient's own bookings. Firestore replaces
 * this as the source of truth once the clinic Firebase project is linked;
 * the repository layer is written so the swap is a one-file change.
 */
class LocalStore(private val context: Context) {
    companion object {
        private val KEY_LANG = stringPreferencesKey("language")
        private val KEY_UID = stringPreferencesKey("uid")
        private val KEY_PHONE = stringPreferencesKey("phone")
        private val KEY_NAME = stringPreferencesKey("name")
        private val KEY_IQAMA = stringPreferencesKey("iqama")
        private val KEY_DOB = stringPreferencesKey("dob")
        private val KEY_GENDER = stringPreferencesKey("gender")
        private val KEY_INSURANCE = stringPreferencesKey("insurance")
        private val KEY_MEMBER = stringPreferencesKey("member_id")
        private val KEY_PROFILE_DONE = booleanPreferencesKey("profile_complete")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_BOOKINGS = stringPreferencesKey("bookings_json")
        private val KEY_FAMILY = stringPreferencesKey("family_json")
        private val KEY_OWNER_DEMO = booleanPreferencesKey("owner_demo")
        private val KEY_SCANS = stringPreferencesKey("scans_json")
        private val KEY_AUDIT = stringPreferencesKey("audit_json")
        private const val SEP = "§"
        private const val ROW = "\n"
    }

    suspend fun saveOwnerDemo(on: Boolean) {
        context.dataStore.edit { it[KEY_OWNER_DEMO] = on }
    }

    suspend fun getOwnerDemo(): Boolean? =
        context.dataStore.data.map { it[KEY_OWNER_DEMO] }.first()

    suspend fun saveLanguage(code: String) {
        context.dataStore.edit { it[KEY_LANG] = code }
    }

    suspend fun getLanguage(): String? =
        context.dataStore.data.map { it[KEY_LANG] }.first()

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit {
            it[KEY_UID] = profile.uid
            it[KEY_PHONE] = profile.phoneE164
            it[KEY_NAME] = profile.name
            it[KEY_IQAMA] = profile.iqamaNumber
            it[KEY_DOB] = profile.dateOfBirth
            it[KEY_GENDER] = profile.gender
            it[KEY_INSURANCE] = profile.insuranceProvider
            it[KEY_MEMBER] = profile.insuranceMemberId
            it[KEY_PROFILE_DONE] = profile.profileComplete
            it[KEY_ROLE] = profile.role.name
        }
    }

    suspend fun loadProfile(): UserProfile? {
        val p = context.dataStore.data.first()
        val phone = p[KEY_PHONE] ?: return null
        return UserProfile(
            uid = p[KEY_UID] ?: "local-user",
            phoneE164 = phone,
            name = p[KEY_NAME] ?: "",
            iqamaNumber = p[KEY_IQAMA] ?: "",
            dateOfBirth = p[KEY_DOB] ?: "",
            gender = p[KEY_GENDER] ?: "",
            insuranceProvider = p[KEY_INSURANCE] ?: "",
            insuranceMemberId = p[KEY_MEMBER] ?: "",
            role = runCatching { Role.valueOf(p[KEY_ROLE] ?: "PATIENT") }.getOrDefault(Role.PATIENT),
            profileComplete = p[KEY_PROFILE_DONE] ?: false
        )
    }

    suspend fun clearProfile() {
        context.dataStore.edit {
            it.remove(KEY_UID); it.remove(KEY_PHONE); it.remove(KEY_NAME)
            it.remove(KEY_IQAMA); it.remove(KEY_DOB); it.remove(KEY_GENDER)
            it.remove(KEY_INSURANCE); it.remove(KEY_MEMBER)
            it.remove(KEY_PROFILE_DONE); it.remove(KEY_ROLE)
        }
    }

    suspend fun saveRole(uid: String, role: Role) {
        context.dataStore.edit { it[KEY_ROLE] = role.name }
    }

    suspend fun getRole(@Suppress("UNUSED_PARAMETER") uid: String): Role {
        val p = context.dataStore.data.first()
        return runCatching { Role.valueOf(p[KEY_ROLE] ?: "PATIENT") }.getOrDefault(Role.PATIENT)
    }

    // ---- Bookings (patient's own, persisted as simple delimited rows) ----
    // v2.1: field 17 = consultationMode (IN_PERSON/VIDEO); older rows
    // without it load as IN_PERSON.
    suspend fun saveBookings(list: List<Booking>) {
        val text = list.joinToString(ROW) { b ->
            listOf(
                b.id, b.kind.name, b.doctorId, b.doctorName, b.department,
                b.packageId, b.packageName, b.medicalType, b.date, b.time,
                b.token.toString(), b.patientName, b.phone, b.insurance,
                b.paymentMethod, b.status.name, b.consultationMode.name
            ).joinToString(SEP)
        }
        context.dataStore.edit { it[KEY_BOOKINGS] = text }
    }

    suspend fun loadBookings(): List<Booking> {
        val text = context.dataStore.data.map { it[KEY_BOOKINGS] ?: "" }.first()
        if (text.isBlank()) return emptyList()
        return text.split(ROW).mapNotNull { row ->
            val f = row.split(SEP)
            if (f.size < 16) return@mapNotNull null
            runCatching {
                Booking(
                    id = f[0], kind = BookingKind.valueOf(f[1]), doctorId = f[2],
                    doctorName = f[3], department = f[4], packageId = f[5],
                    packageName = f[6], medicalType = f[7], date = f[8], time = f[9],
                    token = f[10].toInt(), patientName = f[11], phone = f[12],
                    insurance = f[13], paymentMethod = f[14],
                    status = BookingStatus.valueOf(f[15]),
                    consultationMode = if (f.size >= 17) runCatching {
                        ConsultationMode.valueOf(f[16])
                    }.getOrDefault(ConsultationMode.IN_PERSON) else ConsultationMode.IN_PERSON
                )
            }.getOrNull()
        }
    }

    suspend fun saveFamily(list: List<FamilyMember>) {
        val text = list.joinToString(ROW) { m ->
            listOf(m.id, m.name, m.relation, m.iqamaNumber, m.dateOfBirth).joinToString(SEP)
        }
        context.dataStore.edit { it[KEY_FAMILY] = text }
    }

    // ---- v2.2: scanned prescriptions (on-device demo storage) ----
    // Free text (OCR text, unmatched lines) is Base64-encoded so newlines
    // and separators inside it can never break the delimited rows.
    private fun b64(s: String): String =
        android.util.Base64.encodeToString(s.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)

    private fun unb64(s: String): String = runCatching {
        String(android.util.Base64.decode(s, android.util.Base64.NO_WRAP), Charsets.UTF_8)
    }.getOrDefault("")

    suspend fun saveScans(list: List<ScannedPrescription>) {
        val text = list.joinToString(ROW) { s ->
            listOf(
                s.id, s.fileName, s.date, b64(s.ocrText),
                s.matchedNames.joinToString("|"),
                b64(s.unmatchedLines.joinToString("\n")),
                s.status
            ).joinToString(SEP)
        }
        context.dataStore.edit { it[KEY_SCANS] = text }
    }

    suspend fun loadScans(): List<ScannedPrescription> {
        val text = context.dataStore.data.map { it[KEY_SCANS] ?: "" }.first()
        if (text.isBlank()) return emptyList()
        return text.split(ROW).mapNotNull { row ->
            val f = row.split(SEP)
            if (f.size < 7) return@mapNotNull null
            runCatching {
                ScannedPrescription(
                    id = f[0], fileName = f[1], date = f[2], ocrText = unb64(f[3]),
                    matchedNames = f[4].split("|").filter { it.isNotBlank() },
                    unmatchedLines = unb64(f[5]).split("\n").filter { it.isNotBlank() },
                    status = f[6]
                )
            }.getOrNull()
        }
    }

    suspend fun loadFamily(): List<FamilyMember> {
        val text = context.dataStore.data.map { it[KEY_FAMILY] ?: "" }.first()
        if (text.isBlank()) return emptyList()
        return text.split(ROW).mapNotNull { row ->
            val f = row.split(SEP)
            if (f.size < 5) return@mapNotNull null
            FamilyMember(f[0], f[1], f[2], f[3], f[4])
        }
    }

    // ---- v3.0: append-only audit log ----
    // There is deliberately NO delete/clear function: the audit log only
    // grows. Entries are persisted so they survive app restarts; the newest
    // 200 entries are kept on-device (older entries remain the server's
    // job once the real backend exists).
    suspend fun saveAudit(list: List<AuditEntry>) {
        val text = list.takeLast(200).joinToString(ROW) { e ->
            listOf(
                e.id, e.timeMillis.toString(), e.actor,
                e.actorRole.name, b64(e.action), b64(e.details)
            ).joinToString(SEP)
        }
        context.dataStore.edit { it[KEY_AUDIT] = text }
    }

    suspend fun loadAudit(): List<AuditEntry> {
        val text = context.dataStore.data.map { it[KEY_AUDIT] ?: "" }.first()
        if (text.isBlank()) return emptyList()
        return text.split(ROW).mapNotNull { row ->
            val f = row.split(SEP)
            if (f.size < 6) return@mapNotNull null
            runCatching {
                AuditEntry(
                    id = f[0], timeMillis = f[1].toLong(), actor = f[2],
                    actorRole = runCatching { Role.valueOf(f[3]) }.getOrDefault(Role.PATIENT),
                    action = unb64(f[4]), details = unb64(f[5])
                )
            }.getOrNull()
        }
    }
}
