package com.suncitypolyclinicsa.app.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ScannedPrescription
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.CameraPermissionGate
import com.suncitypolyclinicsa.app.ui.MedicineDoseCard
import com.suncitypolyclinicsa.app.ui.OcrMatchResult
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.loadScanBitmap
import com.suncitypolyclinicsa.app.ui.matchMedicines
import com.suncitypolyclinicsa.app.ui.recognizeText
import com.suncitypolyclinicsa.app.ui.scansDir
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

/**
 * v2.2: prescription scan & upload (on-device demo).
 * Flow: camera photo -> on-device OCR (ML Kit, offline) -> medicines
 * matched against the sample catalogue (with dose schedules where the
 * demo prescription knows them) -> unmatched lines shown for manual
 * review -> save on this phone. Real cloud upload needs Firebase
 * Storage (Phase C) and is labelled as such — never claimed.
 */
@Composable
fun ScanPrescriptionScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var phase by remember { mutableStateOf(ScanPhase.IDLE) }
    var photoFile by remember { mutableStateOf<File?>(null) }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var matchResult by remember { mutableStateOf<OcrMatchResult?>(null) }
    var ocrFailed by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        val file = photoFile
        if (ok && file != null) {
            phase = ScanPhase.PROCESSING
            scope.launch {
                try {
                    val bitmap = loadScanBitmap(context, file.name)
                    photoBitmap = bitmap
                    if (bitmap == null) {
                        ocrFailed = true
                        phase = ScanPhase.DONE
                    } else {
                        val text = recognizeText(bitmap)
                        matchResult = matchMedicines(text)
                        phase = ScanPhase.DONE
                    }
                } catch (_: Exception) {
                    ocrFailed = true
                    phase = ScanPhase.DONE
                }
            }
        }
    }

    fun launchCamera() {
        val file = File(scansDir(context), "scan-${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        photoFile = file
        ocrFailed = false
        matchResult = null
        saved = false
        takePicture.launch(uri)
    }

    fun reset() {
        phase = ScanPhase.IDLE
        photoFile = null
        photoBitmap = null
        matchResult = null
        ocrFailed = false
        saved = false
    }

    Column(Modifier.fillMaxSize().padding(padding)) {
        // v2.3: title bar only — no in-app back button; system back does the work.
        SuncityTopBar(vm.s("scanPrescription"))
        CameraPermissionGate(vm) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(vm.s("scanPrescriptionHint"), color = SuncityMuted, fontSize = 14.sp)
                }
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            vm.s("uploadOnDeviceNote"),
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp, color = Color(0xFF7A5A00)
                        )
                    }
                }
                when (phase) {
                    ScanPhase.IDLE -> {
                        item {
                            PrimaryButton(vm.s("takePhoto"), onClick = { launchCamera() })
                        }
                    }
                    ScanPhase.PROCESSING -> {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                            ) {
                                CircularProgressIndicator(color = SuncityBlue)
                                Text(vm.s("processingPhoto"), fontSize = 15.sp)
                            }
                        }
                    }
                    ScanPhase.DONE -> {
                        photoBitmap?.let { bitmap ->
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Scanned prescription",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(220.dp)
                                    )
                                }
                            }
                        }
                        if (ocrFailed || (matchResult?.rawText.isNullOrBlank() && matchResult?.matched.isNullOrEmpty())) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        vm.s("ocrNoText"),
                                        modifier = Modifier.padding(12.dp),
                                        fontSize = 14.sp, color = Color(0xFF9C1C1C)
                                    )
                                }
                            }
                        }
                        matchResult?.let { result ->
                            if (result.matched.isNotEmpty()) {
                                item { SectionTitle(vm.s("ocrMatchedTitle")) }
                                result.matched.forEach { m ->
                                    item {
                                        if (m.dose != null) {
                                            MedicineDoseCard(vm, m.dose)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                vm.s("matchedScheduleNote"),
                                                color = SuncityMuted, fontSize = 12.sp
                                            )
                                        } else {
                                            Card(
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = Color.White
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(Modifier.padding(14.dp)) {
                                                    Text(
                                                        m.displayName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 16.sp
                                                    )
                                                    Text(
                                                        m.catalogItem.form,
                                                        color = SuncityMuted, fontSize = 13.sp
                                                    )
                                                    Text(
                                                        vm.s("noScheduleNote"),
                                                        color = SuncityAmber, fontSize = 13.sp,
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (result.unmatchedLines.isNotEmpty()) {
                                item { SectionTitle(vm.s("ocrUnmatchedTitle")) }
                                item {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFF2F6FF)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(14.dp)) {
                                            result.unmatchedLines.forEach { line ->
                                                Text("• $line", fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { reset() },
                                    modifier = Modifier.weight(1f)
                                ) { Text(vm.s("retakePhoto")) }
                                PrimaryButton(
                                    vm.s(if (saved) "scanSaved" else "saveScan"),
                                    onClick = {
                                        val file = photoFile
                                        val result = matchResult
                                        if (file != null) {
                                            vm.addScannedPrescription(
                                                ScannedPrescription(
                                                    id = "scan-${System.currentTimeMillis()}",
                                                    fileName = file.name,
                                                    date = LocalDate.now().toString(),
                                                    ocrText = result?.rawText ?: "",
                                                    matchedNames = result?.matched
                                                        ?.map { it.displayName } ?: emptyList(),
                                                    unmatchedLines = result?.unmatchedLines
                                                        ?: emptyList(),
                                                    status = vm.s("scanSaved")
                                                )
                                            )
                                            saved = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !saved && photoFile != null
                                )
                            }
                        }
                        // v2.3: no in-app back button — the system back button
                        // returns to Pharmacy after a prescription is saved.
                        if (saved) {
                            item {
                                Text(
                                    vm.s("scanSaved"),
                                    color = SuncityMuted, fontSize = 13.sp,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

private enum class ScanPhase { IDLE, PROCESSING, DONE }
