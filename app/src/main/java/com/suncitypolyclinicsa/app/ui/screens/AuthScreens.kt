package com.suncitypolyclinicsa.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.FirebasePhoneAuthGateway
import com.suncitypolyclinicsa.app.data.OtpOutcome
import com.suncitypolyclinicsa.app.data.PhoneNumberUtils
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.data.RoleStore
import com.suncitypolyclinicsa.app.data.STAFF_ROLES
import com.suncitypolyclinicsa.app.data.UserProfile
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.LanguagePicker
import com.suncitypolyclinicsa.app.ui.LogoHeader
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import kotlinx.coroutines.launch

@Composable
fun AuthPhoneScreen(vm: AppViewModel, nav: NavController) {
    val context = LocalContext.current
    val activity = context as Activity
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoHeader(vm.s("welcomeSub"))
        Spacer(Modifier.height(16.dp))
        Text(vm.s("enterMobile"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 12) phone = it.filter { c -> c.isDigit() || c == '+' } },
            label = { Text(vm.s("enterMobile")) },
            placeholder = { Text(vm.s("mobileHint")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = SuncityDanger, fontSize = 14.sp)
        }
        Spacer(Modifier.height(16.dp))
        if (vm.isDemoMode) {
            DemoBanner(vm.s("demoModeTitle") + "\n" + vm.s("demoModeBody"))
            Spacer(Modifier.height(8.dp))
            PrimaryButton(vm.s("demoContinue"), enabled = !sending, onClick = {
                val e164 = PhoneNumberUtils.normalizeSaudi(phone)
                if (e164 == null) { error = vm.s("invalidMobile"); return@PrimaryButton }
                vm.demoSignIn(e164)
                nav.navigate("profile") { popUpTo("auth_phone") { inclusive = true } }
            })
        } else {
            PrimaryButton(vm.s("continueBtn"), enabled = !sending, onClick = {
                val e164 = PhoneNumberUtils.normalizeSaudi(phone)
                if (e164 == null) { error = vm.s("invalidMobile"); return@PrimaryButton }
                error = ""
                sending = true
                FirebasePhoneAuthGateway(context).sendCode(activity, e164) { outcome ->
                    sending = false
                    when (outcome) {
                        is OtpOutcome.CodeSent -> nav.navigate("otp/${e164}/${outcome.verificationId}")
                        is OtpOutcome.AutoVerified -> {
                            scope.launch {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: e164
                                val p = UserProfile(uid = uid, phoneE164 = e164)
                                vm.setSignedInProfile(p)
                                RoleStore(context).registerPatient(uid, p)
                                nav.navigate("profile") { popUpTo("auth_phone") { inclusive = true } }
                            }
                        }
                        is OtpOutcome.Error -> error = outcome.message
                    }
                }
            })
        }
        Spacer(Modifier.height(24.dp))
        Pressable(onClick = { nav.navigate("staff_login") }) {
            Text(vm.s("staffLogin"), color = SuncityBlue, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(16.dp))
        LanguagePicker(vm)
    }
}

@Composable
fun OtpScreen(vm: AppViewModel, nav: NavController, phoneE164: String, verificationId: String) {
    val context = LocalContext.current
    val activity = context as Activity
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var verifying by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(60) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            kotlinx.coroutines.delay(1000)
            secondsLeft -= 1
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoHeader("")
        Text(vm.s("otpTitle"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("${vm.s("otpHint")} $phoneE164", color = SuncityMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = code,
            onValueChange = { if (it.length <= 6) code = it.filter { c -> c.isDigit() } },
            label = { Text("• • • • • •") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center, letterSpacing = 8.sp)
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = SuncityDanger)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(vm.s("verify"), enabled = code.length == 6 && !verifying, onClick = {
            verifying = true
            FirebasePhoneAuthGateway(context).verifyCode(verificationId, code,
                onSuccess = { uid ->
                    scope.launch {
                        val role = RoleStore(context).getRole(uid)
                        if (role == Role.ADMIN) {
                            // Admin accounts sign in via staff login; a patient
                            // number must never open the admin panel.
                            error = vm.s("adminOnlyNote")
                            verifying = false
                            return@launch
                        }
                        vm.setSignedInProfile(UserProfile(uid = uid, phoneE164 = phoneE164))
                        RoleStore(context).registerPatient(uid, UserProfile(uid = uid, phoneE164 = phoneE164))
                        nav.navigate("profile") { popUpTo("auth_phone") { inclusive = true } }
                    }
                },
                onError = { msg -> error = msg; verifying = false }
            )
        })
        Spacer(Modifier.height(16.dp))
        if (secondsLeft > 0) {
            Text("${vm.s("resendIn")} ${secondsLeft}${vm.s("sec")}", color = SuncityMuted)
        } else {
            TextButton(onClick = {
                secondsLeft = 60
                FirebasePhoneAuthGateway(context).resendCode(activity, phoneE164) { outcome ->
                    if (outcome is OtpOutcome.CodeSent) {
                        nav.navigate("otp/${phoneE164}/${outcome.verificationId}") {
                            popUpTo("otp") { inclusive = true }
                        }
                    } else if (outcome is OtpOutcome.Error) error = outcome.message
                }
            }) { Text(vm.s("resendCode"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: AppViewModel, nav: NavController) {
    var name by remember { mutableStateOf(vm.profile?.name ?: "") }
    var iqama by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var insurance by remember { mutableStateOf("") }
    var memberId by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        LogoHeader(vm.s("profileSub"))
        Text(vm.s("profileTitle"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(vm.s("yourName")) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = iqama, onValueChange = { if (it.length <= 10) iqama = it.filter { c -> c.isDigit() } },
            label = { Text(vm.s("iqamaNumber")) }, placeholder = { Text(vm.s("iqamaHint")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Text(vm.s("iqamaNotVerified"), color = SuncityMuted, fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text(vm.s("dob")) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(vm.s("gender"), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Pressable(onClick = { gender = "Male" }) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = if (gender == "Male") SuncityBlue else MaterialTheme.colorScheme.surfaceVariant
                ), modifier = Modifier.padding(4.dp)) {
                    Text(vm.s("male"), modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (gender == "Male") androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
            Pressable(onClick = { gender = "Female" }) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = if (gender == "Female") SuncityBlue else MaterialTheme.colorScheme.surfaceVariant
                ), modifier = Modifier.padding(4.dp)) {
                    Text(vm.s("female"), modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (gender == "Female") androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = insurance, onValueChange = {}, readOnly = true,
                label = { Text(vm.s("insuranceProvider")) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                ClinicData.insurers.forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = { insurance = item; expanded = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = memberId, onValueChange = { memberId = it },
            label = { Text(vm.s("memberIdOptional")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(20.dp))
        PrimaryButton(vm.s("saveAndContinue"), enabled = name.isNotBlank(), onClick = {
            vm.completeProfile(name.trim(), iqama.trim(), dob.trim(), gender, insurance, memberId.trim())
            nav.navigate("home") { popUpTo("auth_phone") { inclusive = true } }
        })
    }
}

@Composable
fun StaffLoginScreen(vm: AppViewModel, nav: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoHeader(vm.s("adminOnlyNote"))
        Text(vm.s("staffLoginTitle"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        if (vm.isDemoMode) {
            DemoBanner(vm.s("demoModeTitle") + "\n" + vm.s("demoModeBody"))
            Spacer(Modifier.height(8.dp))
            // v3.0: demo preview of ANY staff role — clearly labelled, no
            // fake login. In production, roles come only from admin
            // assignment after invitation + verification (blueprint Ch. 4);
            // nobody picks their own role.
            Text(vm.s("chooseDemoRole"), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            var demoRole by remember { mutableStateOf(Role.ADMIN) }
            STAFF_ROLES.forEach { role ->
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = demoRole == role, onCheckedChange = { demoRole = role })
                    Text(vm.s(roleKey(role)), fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton(vm.s("previewDashboard") + " (${vm.s("demo")})", onClick = {
                vm.demoStaffPreview(demoRole)
                nav.navigate(vm.routeForRole(demoRole)) { popUpTo("auth_phone") { inclusive = true } }
            })
        } else {
            OutlinedTextField(value = email, onValueChange = { email = it },
                label = { Text(vm.s("staffEmail")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = password, onValueChange = { password = it },
                label = { Text(vm.s("staffPassword")) }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth())
            if (error.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = SuncityDanger)
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(vm.s("staffLoginBtn"), enabled = !busy, onClick = {
                busy = true
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener { result ->
                        scope.launch {
                            val uid = result.user?.uid ?: ""
                            // v3.0: any staff role may sign in here; the
                            // Firestore role decides the dashboard. Patients
                            // are NOT staff — they use the OTP patient flow.
                            val role = RoleStore(context).getRole(uid)
                            if (role == Role.PATIENT) {
                                error = vm.s("adminOnlyNote")
                                FirebaseAuth.getInstance().signOut()
                            } else {
                                vm.setSignedInProfile(
                                    UserProfile(
                                        uid = uid, phoneE164 = "",
                                        name = email.substringBefore("@"),
                                        role = role, profileComplete = true
                                    )
                                )
                                nav.navigate(vm.routeForRole(role)) { popUpTo("auth_phone") { inclusive = true } }
                            }
                            busy = false
                        }
                    }
                    .addOnFailureListener { e -> error = e.message ?: "Sign-in failed"; busy = false }
            })
        }
    }
}
