package com.suncitypolyclinicsa.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.LanguagePicker
import com.suncitypolyclinicsa.app.ui.OutlineButton
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.pulseScale
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

@Composable
fun MoreScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    // v2.3: scrollable — on smaller screens the logout button was cut off.
    Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Card(shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(vm.profile?.name?.takeIf { it.isNotBlank() } ?: vm.s("welcome"),
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(vm.profile?.phoneE164 ?: "", color = SuncityMuted)
                if (vm.profile?.iqamaNumber?.isNotBlank() == true) {
                    Text("${vm.s("iqamaNumber")}: ${vm.profile!!.iqamaNumber}", color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        MenuRow(Icons.Filled.Chat, vm.s("aiDoctor")) { nav.navigate("assistant") }
        MenuRow(Icons.Filled.LocalPharmacy, vm.s("pharmacy")) { nav.navigate("pharmacy") }
        MenuRow(Icons.Filled.Verified, vm.s("verifyTitle")) { nav.navigate("verify") }
        // v2.3: About Suncity — rich clinic info screen.
        MenuRow(Icons.Filled.LocationOn, vm.s("aboutSuncity")) { nav.navigate("about") }
        MenuRow(Icons.Filled.Language, vm.s("language")) { nav.navigate("settings") }
        Spacer(Modifier.height(8.dp))
        LanguagePicker(vm)
        Spacer(Modifier.height(16.dp))
        OutlineButton(vm.s("logout"), onClick = {
            vm.signOut()
            nav.navigate("auth_phone") { popUpTo("home") { inclusive = true } }
        })
        // v2.3: bottom clearance so the last item clears the bottom bar + FAB.
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Pressable(onClick = onClick) {
        Card(shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = SuncityBlue)
                Spacer(Modifier.size(12.dp))
                Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    // v2.3: scrollable — content must never be cut off on small screens.
    Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(vm.s("settings"), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Spacer(Modifier.height(12.dp))
        Text(vm.s("language"), fontWeight = FontWeight.Bold)
        LanguagePicker(vm)
        Spacer(Modifier.height(12.dp))
        // v2 §3.2: Owner Demo toggle — this note is NEVER hidden, so the
        // demo state can always be verified from inside the app.
        Card(shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
            modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(vm.s("ownerDemo"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(vm.s("ownerDemoNote"), color = SuncityMuted, fontSize = 13.sp, lineHeight = 18.sp)
                }
                Switch(checked = vm.ownerDemo, onCheckedChange = { vm.changeOwnerDemo(it) })
            }
        }
        Spacer(Modifier.height(12.dp))
        // v2.3: the About card is a tappable entry to the About Suncity screen.
        Pressable(onClick = { nav.navigate("about") }) {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(vm.s("about"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(vm.s("aboutBody"), color = SuncityMuted, fontSize = 14.sp, lineHeight = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(vm.s("version"), color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlineButton(vm.s("logout"), onClick = {
            vm.signOut()
            nav.navigate("auth_phone") { popUpTo("home") { inclusive = true } }
        })
        // v2.3: bottom clearance so the last item clears the bottom bar + FAB.
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
fun EmergencyScreen(vm: AppViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    // v2.3: scrollable — the call buttons and address must stay reachable.
    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(vm.s("emergency"), fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = SuncityDanger)
        Spacer(Modifier.height(8.dp))
        Text(ClinicData.ADDRESS_EN, color = SuncityMuted)
        Spacer(Modifier.height(32.dp))
        Pressable(onClick = { dial(context, ClinicData.PHONE_EMERGENCY) }) {
            Card(
                shape = RoundedCornerShape(100.dp),
                colors = CardDefaults.cardColors(containerColor = SuncityDanger),
                modifier = Modifier.size(200.dp).scale(pulseScale())
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Icon(Icons.Filled.Call, null, tint = Color.White, modifier = Modifier.size(56.dp))
                    Text(vm.s("emergencyCall"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(ClinicData.PHONE_EMERGENCY_DISPLAY, color = Color.White, fontSize = 15.sp)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        PrimaryButton(vm.s("callClinic") + " • ${ClinicData.PHONE_CLINIC_DISPLAY}",
            onClick = { dial(context, ClinicData.PHONE_CLINIC) })
        Spacer(Modifier.height(12.dp))
        OutlineButton(vm.s("ambulanceCall") + " • 997", onClick = {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:997")))
        })
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocationOn, null, tint = SuncityTeal)
            Text(" ${ClinicData.ADDRESS_EN}", color = SuncityMuted, fontSize = 13.sp)
        }
        // v2.3: bottom clearance so the last item clears the bottom bar + FAB.
        Spacer(Modifier.height(88.dp))
    }
}
