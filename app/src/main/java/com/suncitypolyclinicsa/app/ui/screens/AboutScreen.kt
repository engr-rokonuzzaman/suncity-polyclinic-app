package com.suncitypolyclinicsa.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suncitypolyclinicsa.app.R
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.OutlineButton
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.ShineSweep
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.animatedHeaderBrush
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/**
 * v2.3: rich About Suncity screen — clinic story, stats, services,
 * contacts, address, hours and insurance. Facts ONLY from BRAND.md /
 * ClinicData: 18 doctors, 8 departments, 12 services, serving since
 * July 2007, 300+ patients a day, 25+ insurance plans. Nothing invented.
 * No in-app back button — the system back button does the work.
 */
@Composable
fun AboutScreen(vm: AppViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // v2.3: title bar only — no in-app back button.
            SuncityTopBar(vm.s("aboutSuncity"))
        }
        item {
            // Gradient header card: real logo on a white tile + clinic name.
            Box(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(brush = animatedHeaderBrush())
            ) {
                ShineSweep(Modifier.matchParentSize())
                Column(
                    Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.suncity_logo),
                            contentDescription = "Suncity Polyclinic",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        vm.s("appName"), color = Color.White,
                        fontWeight = FontWeight.ExtraBold, fontSize = 22.sp
                    )
                    Text(
                        "شركة شمس المدن الطبية — Polyclinic & Family Clinic",
                        color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${vm.s("since2007")} • ${vm.s("patientsDaily")}",
                        color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                }
            }
        }
        item {
            // Stat row: 18 doctors / 8 departments / 12 services.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard("18", vm.s("statDoctors"), Modifier.weight(1f))
                StatCard("8", vm.s("statDepartments"), Modifier.weight(1f))
                StatCard("12", vm.s("statServices"), Modifier.weight(1f))
            }
        }
        item {
            SectionTitle(vm.s("aboutClinicTitle"))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    vm.s("aboutClinicBody"),
                    fontSize = 14.sp, lineHeight = 21.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        item {
            SectionTitle(vm.s("ourServices"))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClinicData.services.forEach { service ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("•", color = SuncityTeal, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Spacer(Modifier.size(8.dp))
                            Text(service, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        item {
            SectionTitle(vm.s("contactUs"))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(8.dp)) {
                    Pressable(onClick = { dial(context, ClinicData.PHONE_CLINIC) }) {
                        ContactRow(
                            icon = Icons.Filled.Call,
                            label = vm.s("callClinic"),
                            value = ClinicData.PHONE_CLINIC_DISPLAY
                        )
                    }
                    Pressable(onClick = { dial(context, ClinicData.PHONE_EMERGENCY) }) {
                        ContactRow(
                            icon = Icons.Filled.MedicalServices,
                            label = "${vm.s("emergency")} (24/7)",
                            value = ClinicData.PHONE_EMERGENCY_DISPLAY
                        )
                    }
                    Pressable(onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(ClinicData.WHATSAPP_URL))
                        )
                    }) {
                        ContactRow(
                            icon = Icons.Filled.Chat,
                            label = vm.s("whatsappUs"),
                            value = ClinicData.PHONE_CLINIC_DISPLAY
                        )
                    }
                    Pressable(onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${ClinicData.EMAIL}"))
                        )
                    }) {
                        ContactRow(
                            icon = Icons.Filled.Email,
                            label = vm.s("emailUs"),
                            value = ClinicData.EMAIL
                        )
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = SuncityTeal)
                        Spacer(Modifier.size(8.dp))
                        Column {
                            Text(ClinicData.ADDRESS_EN, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(ClinicData.ADDRESS_MAP_EN, color = SuncityMuted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlineButton(vm.s("directionsToClinic"), onClick = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(
                                    "https://maps.google.com/?q=" +
                                        Uri.encode(ClinicData.ADDRESS_MAP_EN)
                                )
                            )
                        )
                    })
                }
            }
        }
        item {
            SectionTitle(vm.s("openingHours"))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(vm.s("hoursDoctors"), fontSize = 14.sp)
                    Text(vm.s("hoursEmergency"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SuncityBlue)
                }
            }
        }
        item {
            SectionTitle(vm.s("insuranceAccepted"))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    vm.s("insuranceNote"),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        // Developer credit — SUBTLE ONLY (user instruction 2026-12-12):
        // About screen bottom, one single line of small muted grey text.
        // No logo, no badge, no colour highlight, no bold, no watermark,
        // and nowhere else in the app.
        item {
            Text(
                vm.s("developerCredit"),
                fontSize = 11.sp,
                color = SuncityMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(
            Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = SuncityBlue)
            Text(label, fontSize = 12.sp, color = SuncityMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = SuncityBlue, modifier = Modifier.size(24.dp))
        Spacer(Modifier.size(12.dp))
        Column {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(value, color = SuncityMuted, fontSize = 13.sp)
        }
    }
}
