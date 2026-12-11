package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.i18n.Language
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DoctorAvatar
import com.suncitypolyclinicsa.app.ui.GlossyCard
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.ShineSweep
import com.suncitypolyclinicsa.app.ui.animatedHeaderBrush
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/** v2.1: BIG doctor profile — tap a doctor and their full profile opens:
 *  big photo, name, title, department, duty times and status, then TWO
 *  booking choices: in-person visit, or video consultation. A video
 *  booking means the doctor/clinic calls the patient on WhatsApp video
 *  at the booked time — the app has no in-app video call yet (Phase 2),
 *  and the screen says so plainly. Never a fake video-call screen. */
@Composable
fun DoctorProfileScreen(vm: AppViewModel, nav: NavController, doctorId: String, padding: PaddingValues) {
    val doctor = ClinicData.doctors.firstOrNull { it.id == doctorId } ?: return
    val context = LocalContext.current
    val dept = ClinicData.departments.firstOrNull { it.id == doctor.departmentId }
    val deptName = when (vm.language) {
        Language.ARABIC -> dept?.nameAr ?: ""
        Language.BENGALI -> dept?.nameBn ?: ""
        else -> dept?.nameEn ?: ""
    }
    val title = if (vm.language == Language.ARABIC) doctor.titleAr else doctor.titleEn
    val onDuty = vm.doctorOnDuty[doctor.id] ?: doctor.onDuty

    LazyColumn(
        Modifier.fillMaxSize().padding(padding),
        // v2.3: bottom clearance so the last item clears the bottom bar + FAB.
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Column {
                // v2.3: title bar only — no in-app back button; system back does the work.
                SuncityTopBar(vm.s("doctorProfile"))
                // glossy gradient header with the BIG photo
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(brush = animatedHeaderBrush())
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // matchParentSize: the header height comes from the Column;
                    // fillMaxSize would be unbounded inside a LazyColumn item.
                    ShineSweep(Modifier.matchParentSize())
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(176.dp)
                                .shadow(14.dp, CircleShape)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(SuncityBlue, SuncityTeal, Color.White)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            DoctorAvatar(doctor, 164)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            doctor.name, color = Color.White,
                            fontWeight = FontWeight.ExtraBold, fontSize = 24.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Text(
                            title, color = Color.White.copy(alpha = 0.92f),
                            fontSize = 15.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (onDuty) vm.s("onDutyNow") else vm.s("onLeave"),
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                    }
                }
            }
        }
        item {
            GlossyCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalHospital, null, tint = SuncityBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("${vm.s("department")}: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(deptName, fontSize = 15.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = SuncityBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("${vm.s("duty")}: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "${doctor.dutyStart} – ${doctor.dutyEnd}" +
                                (if (doctor.offDay.isNotEmpty()) " • ${vm.s("offDay")}: ${doctor.offDay}" else ""),
                            fontSize = 15.sp
                        )
                    }
                    if (doctor.note.isNotEmpty()) {
                        Text(doctor.note, color = SuncityDanger, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    if (doctor.phone.isNotEmpty()) {
                        Pressable(onClick = { dial(context, doctor.phone) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Phone, null, tint = SuncityTeal, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(doctor.phone, color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(vm.s("bookInPerson"), onClick = {
                    nav.navigate("booking/${doctor.id}/in_person")
                })
                // video consultation — teal glossy button
                Pressable(onClick = { nav.navigate("booking/${doctor.id}/video") }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SuncityTeal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Row(
                            Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.Videocam, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(vm.s("bookVideo"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
        item {
            // honest video-call note — WhatsApp video at the booked time,
            // no in-app video call yet.
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Videocam, null, tint = SuncityTeal, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.size(10.dp))
                    Text(vm.s("videoCallNote"), fontSize = 14.sp, lineHeight = 20.sp, color = Color(0xFF14213D))
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
