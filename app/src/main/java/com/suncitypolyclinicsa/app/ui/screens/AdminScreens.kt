package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ApprovalStatus
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.ReportStatus
import com.suncitypolyclinicsa.app.ui.AnimatedCounter
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.DoctorAvatar
import com.suncitypolyclinicsa.app.ui.OutlineButton
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/**
 * Admin dashboard — rendered ONLY when the signed-in profile has Role.ADMIN.
 * Patients never see this screen or any link to it (no tab, no menu entry).
 * Data here is SAMPLE until the clinic HIS/Firestore feed is connected.
 */
@Composable
fun AdminScreen(vm: AppViewModel, nav: NavController) {
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf(
        vm.s("adminDashboard"), vm.s("appointmentsToday"), vm.s("releaseLab"),
        vm.s("insuranceQueue"), vm.s("doctorDuty")
    )
    Column(Modifier.fillMaxSize()) {
        if (vm.isDemoMode && !vm.hideSampleLabels) {
            DemoBanner("${vm.s("demo")} • ${vm.s("sample")} — ${vm.s("aboutBody")}")
        }
        Text(vm.s("adminDashboard"), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { i, label ->
                item {
                    Pressable(onClick = { tab = i }) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (tab == i) SuncityBlue else Color.White
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                color = if (tab == i) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp, fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        when (tab) {
            0 -> AdminDashboardTab(vm, nav)
            1 -> AdminAppointmentsTab(vm)
            2 -> AdminLabTab(vm)
            3 -> AdminInsuranceTab(vm)
            4 -> AdminDoctorsTab(vm)
        }
        Spacer(Modifier.height(12.dp))
        OutlineButton(vm.s("logout"), modifier = Modifier.padding(horizontal = 16.dp), onClick = {
            vm.signOut()
            nav.navigate("auth_phone") { popUpTo("admin") { inclusive = true } }
        })
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AdminDashboardTab(vm: AppViewModel, nav: NavController) {
    val todayCount = ClinicData.sampleAdminBookings.size + vm.bookings.size
    val pending = vm.approvals.count { it.status == ApprovalStatus.PENDING }
    val ready = vm.reports.count { it.status == ReportStatus.READY || it.status == ReportStatus.RELEASED }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(vm.s("kpiAppointments"), AnimatedCounter(todayCount), Modifier.weight(1f))
                KpiCard(vm.s("kpiPatients"), AnimatedCounter(300), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(vm.s("kpiPendingApprovals"), AnimatedCounter(pending), Modifier.weight(1f))
                KpiCard(vm.s("kpiReports"), AnimatedCounter(ready), Modifier.weight(1f))
            }
        }
        item {
            if (!vm.hideSampleLabels) {
                Text("${vm.s("sample")} • ${vm.s("aboutBody")}", color = SuncityMuted, fontSize = 12.sp)
            }
        }
        // v3.0: the 8-panel command center + HIS Integration status.
        item {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(vm.s("commandCenter"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(vm.s("commandCenterDesc"), color = SuncityMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(vm.s("commandCenter"), onClick = { nav.navigate("command_center") })
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E6)),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(vm.s("hisIntegration"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(vm.s("hisPending"), color = SuncityMuted, fontSize = 12.sp)
                    }
                    Pressable(onClick = { nav.navigate("his_integration") }) {
                        Text(vm.s("viewDetails"), color = SuncityBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            // v2 §5.2: admin can switch home sample collection requests off.
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(vm.s("homeSampleEnabled"), fontWeight = FontWeight.Bold,
                        fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = vm.homeSampleEnabled,
                        onCheckedChange = { vm.homeSampleEnabled = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text("$value", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
            Text(label, fontSize = 13.sp, color = SuncityMuted)
        }
    }
}

@Composable
private fun AdminAppointmentsTab(vm: AppViewModel) {
    val all = ClinicData.sampleAdminBookings + vm.bookings
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text(vm.s("liveQueue"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${vm.s("tokenNumber")}: ${all.size}", color = SuncityBlue, fontWeight = FontWeight.Bold)
            }
        }
        itemsIndexed(all) { index, b ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(b.patientName, fontWeight = FontWeight.Bold)
                        Text("${b.doctorName.ifBlank { b.packageName.ifBlank { b.medicalType } }} • ${b.time}",
                            color = SuncityMuted, fontSize = 13.sp)
                        Text("${vm.s("tokenNumber")}: ${b.token} • ${b.phone}", color = SuncityBlue, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLabTab(vm: AppViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(vm.reports) { index, report ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(report.title, fontWeight = FontWeight.Bold)
                            Text("${report.type} • ${report.date}", color = SuncityMuted, fontSize = 13.sp)
                            Text(report.verificationCode, color = SuncityBlue, fontSize = 13.sp)
                        }
                        if (report.status == ReportStatus.RELEASED) {
                            Text(vm.s("released"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                        } else {
                            Pressable(onClick = { vm.releaseReport(report.id) }) {
                                Text(vm.s("markReleased"), color = SuncityBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminInsuranceTab(vm: AppViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(vm.approvals) { index, ap ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(ap.patientName, fontWeight = FontWeight.Bold)
                        Text("${ap.provider} • ${ap.service} • ${ap.amountSar} ${vm.s("sar")}",
                            color = SuncityMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        when (ap.status) {
                            ApprovalStatus.PENDING -> Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Pressable(onClick = { vm.decideApproval(ap.id, true) }) {
                                    Text(vm.s("approve"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                                }
                                Pressable(onClick = { vm.decideApproval(ap.id, false) }) {
                                    Text(vm.s("reject"), color = SuncityDanger, fontWeight = FontWeight.Bold)
                                }
                            }
                            ApprovalStatus.APPROVED -> Text(vm.s("approved"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                            ApprovalStatus.REJECTED -> Text(vm.s("rejected"), color = SuncityDanger, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDoctorsTab(vm: AppViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(ClinicData.doctors) { index, doctor ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(doctor, 48)
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(doctor.name, fontWeight = FontWeight.Bold)
                            Text("${doctor.dutyStart} – ${doctor.dutyEnd}" +
                                (if (doctor.offDay.isNotEmpty()) " • ${vm.s("offDay")}: ${doctor.offDay}" else ""),
                                color = SuncityMuted, fontSize = 13.sp)
                            if (doctor.note.isNotEmpty()) Text(doctor.note, color = SuncityAmber, fontSize = 12.sp)
                        }
                        Switch(
                            checked = vm.doctorOnDuty[doctor.id] ?: doctor.onDuty,
                            onCheckedChange = { vm.toggleDoctorDuty(doctor.id) }
                        )
                    }
                }
            }
        }
    }
}
