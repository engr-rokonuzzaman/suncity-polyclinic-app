package com.suncitypolyclinicsa.app.data

import android.app.Activity
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

/**
 * Firebase configuration state. No Suncity Firebase project exists yet
 * (see FIREBASE-SETUP.md): google-services.json is absent, so
 * FirebaseApp has no configured app and the real OTP flow cannot run.
 * The app detects this and runs in clearly-labelled DEMO mode — it never
 * pretends an SMS was sent.
 */
fun isFirebaseConfigured(context: Context): Boolean = try {
    FirebaseApp.getApps(context).isNotEmpty()
} catch (_: Exception) {
    false
}

/** Saudi mobile normalisation. Patients type the local format 05xxxxxxxx;
 *  Firebase needs E.164 (+9665xxxxxxxx). Accepts 05xxxxxxxx, 5xxxxxxxx,
 *  +9665xxxxxxxx and 9665xxxxxxxx. Returns null when invalid. */
object PhoneNumberUtils {
    fun normalizeSaudi(raw: String): String? {
        val digits = raw.trim().replace("[\\s\\-()]".toRegex(), "")
        val national = when {
            digits.startsWith("+966") -> digits.removePrefix("+966")
            digits.startsWith("966") -> digits.removePrefix("966")
            digits.startsWith("0") -> digits.removePrefix("0")
            else -> digits
        }
        // Saudi mobile: 5 + 8 digits
        if (!national.matches(Regex("^5[0-9]{8}$"))) return null
        return "+966$national"
    }

    fun displayLocal(e164: String): String {
        val d = e164.removePrefix("+966")
        return if (d.length == 9) "0$d" else e164
    }
}

/** Result of an OTP send/verify step. */
sealed interface OtpOutcome {
    data class CodeSent(val verificationId: String) : OtpOutcome
    object AutoVerified : OtpOutcome
    data class Error(val message: String) : OtpOutcome
}

interface PhoneAuthGateway {
    val isConfigured: Boolean
    fun sendCode(activity: Activity, phoneE164: String, onResult: (OtpOutcome) -> Unit)
    fun resendCode(activity: Activity, phoneE164: String, onResult: (OtpOutcome) -> Unit)
    fun verifyCode(verificationId: String, code: String, onSuccess: (String) -> Unit, onError: (String) -> Unit)
}

/**
 * REAL Firebase Phone Auth implementation (Blaze plan required — see
 * FIREBASE-SETUP.md: SMS OTP is NOT available on the Spark plan since
 * Sept 2024; Saudi SMS costs ~$0.18 each, first 10/day free).
 * 60-second timeout, resend via ForceResendingToken, auto-retrieval supported.
 */
class FirebasePhoneAuthGateway(private val context: Context) : PhoneAuthGateway {
    override val isConfigured: Boolean get() = isFirebaseConfigured(context)
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    private fun callbacks(onResult: (OtpOutcome) -> Unit) =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Instant verification / auto-retrieval (Play Integrity / SMS retriever).
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnSuccessListener { onResult(OtpOutcome.AutoVerified) }
                    .addOnFailureListener { e -> onResult(OtpOutcome.Error(e.message ?: "Sign-in failed")) }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                onResult(OtpOutcome.Error(e.message ?: "Verification failed"))
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                resendToken = token
                onResult(OtpOutcome.CodeSent(verificationId))
            }
        }

    override fun sendCode(activity: Activity, phoneE164: String, onResult: (OtpOutcome) -> Unit) {
        if (!isConfigured) { onResult(OtpOutcome.Error("Firebase not configured")); return }
        val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
            .setPhoneNumber(phoneE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks(onResult))
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override fun resendCode(activity: Activity, phoneE164: String, onResult: (OtpOutcome) -> Unit) {
        if (!isConfigured) { onResult(OtpOutcome.Error("Firebase not configured")); return }
        val builder = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
            .setPhoneNumber(phoneE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks(onResult))
        resendToken?.let { builder.setForceResendingToken(it) }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    override fun verifyCode(verificationId: String, code: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        if (!isConfigured) { onError("Firebase not configured"); return }
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnSuccessListener { result ->
                onSuccess(result.user?.uid ?: "firebase-user")
            }
            .addOnFailureListener { e -> onError(e.message ?: "Wrong code — please try again") }
    }
}

/**
 * Role store — SME Printer Hub model: users/{uid}.role in Firestore,
 * default PATIENT on registration; an admin grants a staff role
 * afterwards. When Firebase is not configured, roles live in local
 * DataStore (demo).
 *
 * v3.0: all 15 blueprint roles. The CLIENT only displays what the role
 * allows — real enforcement is server-side on every request (blueprint
 * Ch. 16): the backend must re-check the role on each API call, because
 * hiding a menu in the UI is not security. Until the backend exists,
 * role assignment here is demo-local and admin-gated in the UI.
 */
class RoleStore(private val context: Context) {
    /** Firestore role string <-> Role. Unknown / missing -> PATIENT. */
    private fun roleFromString(raw: String?): Role = when (raw) {
        "super_admin" -> Role.SUPER_ADMIN
        "admin", "hospital_admin" -> Role.ADMIN
        "doctor" -> Role.DOCTOR
        "receptionist" -> Role.RECEPTIONIST
        "lab_technician" -> Role.LAB_TECHNICIAN
        "pathologist" -> Role.PATHOLOGIST
        "radiologist" -> Role.RADIOLOGIST
        "pharmacist" -> Role.PHARMACIST
        "nurse" -> Role.NURSE
        "accountant" -> Role.ACCOUNTANT
        "inventory_manager" -> Role.INVENTORY_MANAGER
        "hr_manager" -> Role.HR_MANAGER
        "biomedical_technician" -> Role.BIOMEDICAL_TECHNICIAN
        "branch_manager" -> Role.BRANCH_MANAGER
        else -> Role.PATIENT
    }

    private fun roleToString(role: Role): String = when (role) {
        Role.SUPER_ADMIN -> "super_admin"
        Role.ADMIN -> "admin"
        Role.DOCTOR -> "doctor"
        Role.RECEPTIONIST -> "receptionist"
        Role.LAB_TECHNICIAN -> "lab_technician"
        Role.PATHOLOGIST -> "pathologist"
        Role.RADIOLOGIST -> "radiologist"
        Role.PHARMACIST -> "pharmacist"
        Role.NURSE -> "nurse"
        Role.ACCOUNTANT -> "accountant"
        Role.INVENTORY_MANAGER -> "inventory_manager"
        Role.HR_MANAGER -> "hr_manager"
        Role.BIOMEDICAL_TECHNICIAN -> "biomedical_technician"
        Role.BRANCH_MANAGER -> "branch_manager"
        Role.PATIENT -> "patient"
    }

    suspend fun getRole(uid: String): Role {
        if (isFirebaseConfigured(context)) {
            return try {
                val snap = kotlinx.coroutines.suspendCancellableCoroutine<com.google.firebase.firestore.DocumentSnapshot?> { cont ->
                    FirebaseFirestore.getInstance().collection("users").document(uid).get()
                        .addOnSuccessListener { cont.resume(it) {} }
                        .addOnFailureListener { cont.resume(null) {} }
                }
                roleFromString(snap?.getString("role"))
            } catch (_: Exception) { Role.PATIENT }
        }
        return LocalStore(context).getRole(uid)
    }

    suspend fun registerPatient(uid: String, profile: UserProfile) {
        if (isFirebaseConfigured(context)) {
            try {
                FirebaseFirestore.getInstance().collection("users").document(uid)
                    .set(mapOf(
                        "uid" to uid,
                        "phone" to profile.phoneE164,
                        "name" to profile.name,
                        "iqamaNumber" to profile.iqamaNumber,
                        "dateOfBirth" to profile.dateOfBirth,
                        "gender" to profile.gender,
                        "insuranceProvider" to profile.insuranceProvider,
                        "insuranceMemberId" to profile.insuranceMemberId,
                        // New users are ALWAYS patients. An admin grants the
                        // admin role afterwards — never self-granted.
                        "role" to "patient",
                        "createdAt" to System.currentTimeMillis()
                    ))
            } catch (_: Exception) { /* offline: local store below still applies */ }
        }
        LocalStore(context).saveRole(uid, Role.PATIENT)
    }

    suspend fun grantAdmin(uid: String) {
        grantRole(uid, Role.ADMIN)
    }

    /**
     * v3.0: grant ANY staff role. Called only from the admin command
     * center, which enforces the blueprint rules BEFORE calling here:
     * only an admin may grant, only an existing Super Admin may grant
     * SUPER_ADMIN, and nobody may change their own role. This function
     * itself never grants from a patient self-service path — new public
     * registrations always go through registerPatient (PATIENT only).
     */
    suspend fun grantRole(uid: String, role: Role) {
        if (isFirebaseConfigured(context)) {
            try {
                FirebaseFirestore.getInstance().collection("users").document(uid)
                    .update("role", roleToString(role))
            } catch (_: Exception) { /* fall through to local */ }
        }
        LocalStore(context).saveRole(uid, role)
    }

}
