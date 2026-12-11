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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.ReportStatus
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.EmptyState
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrescriptionCard
import com.suncitypolyclinicsa.app.ui.QrCodeImage
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

@Composable
fun ReportsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(bottom = 88.dp)) {
        // v2 §5.3: report-ready notices (released by the admin in demo)
        if (vm.reportNotices.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        vm.reportNotices.forEach { id ->
                            vm.reports.firstOrNull { it.id == id }?.let { rep ->
                                Text("${rep.title} — ${vm.s("reportReadyNotice")}",
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
        item { SectionTitle(vm.s("labReports")) }
        if (vm.reports.isEmpty()) {
            item { EmptyState(vm.s("noBookings")) }
        }
        itemsIndexed(vm.reports) { index, report ->
            StaggeredEntrance(index) {
                Pressable(onClick = { nav.navigate("report_detail/${report.id}") }) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(report.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${report.type} • ${report.date}", color = SuncityMuted, fontSize = 13.sp)
                                if (!vm.hideSampleLabels) {
                                    Text("${vm.s("sample")}", color = SuncityAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            val (label, color) = when (report.status) {
                                ReportStatus.READY -> vm.s("reportReady") to SuncityGreen
                                ReportStatus.PENDING -> vm.s("reportPending") to SuncityAmber
                                ReportStatus.RELEASED -> vm.s("reportReleased") to SuncityTeal
                            }
                            Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        item { SectionTitle(vm.s("prescriptions")) }
        itemsIndexed(ClinicData.samplePrescriptions) { index, rx ->
            StaggeredEntrance(index) {
                // v2 §7.3: shared structured card (same as Pharmacy tab)
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    PrescriptionCard(vm, rx, onOpenPharmacy = { nav.navigate("pharmacy") })
                }
            }
        }
        item { SectionTitle(vm.s("sickLeave")) }
        itemsIndexed(ClinicData.sampleSickLeaves) { index, sl ->
            StaggeredEntrance(index) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${sl.fromDate} → ${sl.toDate}  •  ${sl.days} ${vm.s("sickLeaveDays")}",
                            fontWeight = FontWeight.Bold)
                        Text(sl.doctorName, color = SuncityMuted, fontSize = 13.sp)
                        Text("${vm.s("verificationCode")}: ${sl.verificationCode}", color = SuncityBlue, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDetailScreen(vm: AppViewModel, reportId: String, padding: PaddingValues) {
    val report = vm.reports.firstOrNull { it.id == reportId } ?: return
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(report.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${report.type} • ${report.date}", color = SuncityMuted)
                    val (label, color) = when (report.status) {
                        ReportStatus.READY -> vm.s("reportReady") to SuncityGreen
                        ReportStatus.PENDING -> vm.s("reportPending") to SuncityAmber
                        ReportStatus.RELEASED -> vm.s("reportReleased") to SuncityTeal
                    }
                    Text(label, color = color, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(vm.s("verificationCode"), color = SuncityMuted, fontSize = 13.sp)
                    Text(report.verificationCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
                    Text(vm.s("verifyAtReception"), fontSize = 13.sp, color = SuncityMuted)
                    Spacer(Modifier.height(12.dp))
                    // v2 §3.7: real QR code with the verification text
                    QrCodeImage(
                        "Suncity Polyclinic — Report ${report.verificationCode} — Verify at reception: +966 53 453 4808",
                        160
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(vm.s("scanToVerify"), fontSize = 13.sp, color = SuncityMuted)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(vm.s("plainExplanation"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(report.summary, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
        }
        if (report.values.isNotEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        report.values.forEach { v ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(v.name, fontWeight = FontWeight.SemiBold)
                                Text("${v.value} ${v.unit}  •  ${v.flag}",
                                    color = if (v.flag == "Normal") SuncityGreen else SuncityAmber,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
