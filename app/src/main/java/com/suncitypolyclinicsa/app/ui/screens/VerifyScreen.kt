package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.BookingStatus
import com.suncitypolyclinicsa.app.data.ConsultationMode
import com.suncitypolyclinicsa.app.data.LabReport
import com.suncitypolyclinicsa.app.data.SickLeave
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.CameraPermissionGate
import com.suncitypolyclinicsa.app.ui.PrescriptionCard
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.QrScannerView
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/**
 * v2.2: Verify tab — a REAL camera QR scanner + report lookup by ID.
 * A scanned QR code is verified against the on-device demo records; an
 * unknown/forged code shows a clear NOT VERIFIED result, never a false
 * pass. The demo-records note is always visible (honesty first).
 */
@Composable
fun VerifyScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var tab by remember { mutableIntStateOf(0) } // 0 = scan QR, 1 = enter ID
    var result by remember { mutableStateOf<AppViewModel.VerifyResult?>(null) }
    var scannedText by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var scanKey by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().padding(padding)) {
        // v2.3: title bar only — no in-app back button; the system back button does the work.
        SuncityTopBar(vm.s("verifyTitle"))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F4FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        vm.s("verifyDemoNote"),
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp, color = Color(0xFF0B4F8A)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabButton(
                        label = vm.s("scanQrTab"), selected = tab == 0,
                        modifier = Modifier.weight(1f)
                    ) { tab = 0; result = null }
                    TabButton(
                        label = vm.s("enterIdTab"), selected = tab == 1,
                        modifier = Modifier.weight(1f)
                    ) { tab = 1; result = null }
                }
            }
            if (tab == 0) {
                item {
                    if (result == null) {
                        CameraPermissionGate(vm) {
                            // v2.3: open the camera each time the screen is entered.
                            LaunchedEffect(Unit) { vm.qrScannerOpen = true }
                            Column {
                                Text(
                                    vm.s("scanQrHint"),
                                    color = SuncityMuted, fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                if (vm.qrScannerOpen) {
                                    // v2.3: compact centered framed box — NOT a full-width takeover.
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .widthIn(max = 300.dp)
                                                .fillMaxWidth(0.85f)
                                                .height(260.dp)
                                                .shadow(10.dp, RoundedCornerShape(16.dp))
                                                .clip(RoundedCornerShape(16.dp))
                                                .border(
                                                    2.dp,
                                                    Brush.linearGradient(
                                                        listOf(SuncityBlue, SuncityTeal)
                                                    ),
                                                    RoundedCornerShape(16.dp)
                                                )
                                        ) {
                                            key(scanKey) {
                                                QrScannerView(
                                                    onCode = { raw ->
                                                        scannedText = raw
                                                        vm.qrScannerOpen = false
                                                        result = vm.verifyScanned(raw)
                                                    },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            // Viewfinder frame — the QR code goes inside it.
                                            androidx.compose.foundation.Canvas(
                                                modifier = Modifier.size(200.dp).align(Alignment.Center)
                                            ) {
                                                val w = size.width
                                                val h = size.height
                                                val l = 44f
                                                val stroke = 8f
                                                val c = androidx.compose.ui.graphics.Color.White
                                                drawLine(c, Offset(0f, l), Offset(0f, 0f), strokeWidth = stroke)
                                                drawLine(c, Offset(0f, 0f), Offset(l, 0f), strokeWidth = stroke)
                                                drawLine(c, Offset(w - l, 0f), Offset(w, 0f), strokeWidth = stroke)
                                                drawLine(c, Offset(w, 0f), Offset(w, l), strokeWidth = stroke)
                                                drawLine(c, Offset(w, h - l), Offset(w, h), strokeWidth = stroke)
                                                drawLine(c, Offset(w, h), Offset(w - l, h), strokeWidth = stroke)
                                                drawLine(c, Offset(l, h), Offset(0f, h), strokeWidth = stroke)
                                                drawLine(c, Offset(0f, h), Offset(0f, h - l), strokeWidth = stroke)
                                            }
                                            // Explicit exit: X on the box corner.
                                            IconButton(
                                                onClick = { vm.qrScannerOpen = false },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .background(
                                                        Color.Black.copy(alpha = 0.45f),
                                                        CircleShape
                                                    )
                                                    .size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = vm.s("closeCamera"),
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    // Explicit exit: full-width Close camera button.
                                    OutlinedButton(
                                        onClick = { vm.qrScannerOpen = false },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text(vm.s("closeCamera")) }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        vm.s("pointCameraHint"),
                                        color = SuncityMuted, fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                } else {
                                    // Scanner closed — offer to open it again.
                                    PrimaryButton(
                                        vm.s("scanAgain"),
                                        onClick = {
                                            result = null
                                            scannedText = ""
                                            scanKey++
                                            vm.qrScannerOpen = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(vm.s("enterIdHint"), color = SuncityMuted, fontSize = 14.sp)
                }
                item {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        label = { Text(vm.s("enterIdLabel")) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    PrimaryButton(
                        vm.s("lookupBtn"),
                        onClick = { result = vm.lookupId(query) },
                        enabled = query.isNotBlank()
                    )
                }
            }
            result?.let { r ->
                item { SectionTitle(vm.s("scanResultTitle")) }
                item { VerifyResultCard(vm, r) }
                if (tab == 0) {
                    item {
                        OutlinedButton(
                            onClick = {
                                result = null
                                scannedText = ""
                                scanKey++
                                vm.qrScannerOpen = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(vm.s("scanAgain")) }
                    }
                }
            }
            if (result == null && scannedText.isNotBlank()) {
                item { Text(scannedText, color = SuncityMuted, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun TabButton(
    label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick, modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SuncityBlue)
        ) { Text(label, fontWeight = FontWeight.Bold) }
    } else {
        OutlinedButton(
            onClick = onClick, modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SuncityBlue)
        ) { Text(label, color = SuncityBlue, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun VerifyResultCard(vm: AppViewModel, result: AppViewModel.VerifyResult) {
    when (result) {
        is AppViewModel.VerifyResult.NotFound -> {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        vm.s("notVerified"),
                        fontWeight = FontWeight.ExtraBold, fontSize = 18.sp,
                        color = Color(0xFF9C1C1C)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(vm.s("notFoundText"), fontSize = 14.sp)
                }
            }
        }
        is AppViewModel.VerifyResult.Report -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VerifiedHeader(vm, vm.s("verifyReport"))
                ReportSummaryCard(vm, result.report)
            }
        }
        is AppViewModel.VerifyResult.Prescription -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VerifiedHeader(vm, vm.s("verifyPrescription"))
                PrescriptionCard(vm, result.rx)
            }
        }
        is AppViewModel.VerifyResult.SickLeave -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VerifiedHeader(vm, vm.s("verifySickLeave"))
                SickLeaveCard(vm, result.leave)
            }
        }
        is AppViewModel.VerifyResult.Booking -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VerifiedHeader(vm, vm.s("verifyBooking"))
                BookingSummaryCard(vm, result.booking)
            }
        }
    }
}

@Composable
private fun VerifiedHeader(vm: AppViewModel, kind: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7EC)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("✓", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = SuncityGreen)
            Text(
                "${vm.s("verified")} — $kind",
                fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SuncityGreen
            )
        }
    }
}

@Composable
private fun ReportSummaryCard(vm: AppViewModel, report: LabReport) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(report.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("${report.type} • ${report.date}", color = SuncityMuted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "${vm.s("verificationCode")}: ${report.verificationCode}",
                fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 15.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(report.summary, fontSize = 14.sp)
            if (report.values.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(vm.s("testResults"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                report.values.forEach { v ->
                    Text(
                        "• ${v.name}: ${v.value} ${v.unit} (${v.flag})",
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SickLeaveCard(vm: AppViewModel, leave: SickLeave) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(leave.doctorName, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(
                "${leave.fromDate} → ${leave.toDate} • ${leave.days} ${vm.s("daysCourse")}",
                fontSize = 14.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${vm.s("verificationCode")}: ${leave.verificationCode}",
                fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun BookingSummaryCard(vm: AppViewModel, booking: Booking) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            val who = booking.doctorName.ifBlank {
                booking.packageName.ifBlank { booking.medicalType }
            }
            Text(who, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("${booking.date} • ${booking.time}", fontSize = 14.sp)
            Text("${vm.s("patientName")}: ${booking.patientName}", fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "${vm.s("token")}: ${booking.token}",
                fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 16.sp
            )
            Text(
                "${vm.s("referenceNumber")}: SC-${booking.token}-${booking.date}",
                fontSize = 14.sp
            )
            Text(
                "${vm.s("status")}: ${
                    when (booking.status) {
                        BookingStatus.CONFIRMED -> vm.s("confirmed")
                        BookingStatus.COMPLETED -> vm.s("completed")
                        BookingStatus.CANCELLED -> vm.s("cancelled")
                    }
                } • ${
                    if (booking.consultationMode == ConsultationMode.VIDEO) vm.s("videoConsultation")
                    else vm.s("inPersonVisit")
                }",
                color = SuncityMuted, fontSize = 13.sp
            )
        }
    }
}
