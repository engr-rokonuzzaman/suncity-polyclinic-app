package com.suncitypolyclinicsa.app.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.ScannedPrescription
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.PrescriptionCard
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.loadScanBitmap
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted

/**
 * v2 §7: Pharmacy tab — my prescriptions (verified, with QR and a clear
 * dose schedule a patient can understand) and the medicine list.
 * The medicine list is a SAMPLE catalogue: no prices, no stock claims, and
 * the "sample list" note is NEVER hidden — not even in Owner Demo mode.
 */
@Composable
fun PharmacyScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var query by remember { mutableStateOf("") }
    val medicines = ClinicData.sampleMedicines.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true)
    }
    Column(Modifier.fillMaxSize().padding(padding)) {
        // v2.3: title bar only — no in-app back button; system back does the work.
        SuncityTopBar(vm.s("pharmacy"))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionTitle(vm.s("myPrescriptions")) }
            // v2.2: scan a paper prescription with the camera.
            item {
                PrimaryButton(vm.s("scanPrescription"), onClick = {
                    nav.navigate("scan_prescription")
                })
            }
            itemsIndexed(ClinicData.samplePrescriptions) { index, rx ->
                StaggeredEntrance(index) { PrescriptionCard(vm, rx) }
            }
            // v2.2: prescriptions scanned on this phone (on-device, demo).
            itemsIndexed(vm.scannedPrescriptions) { index, scan ->
                StaggeredEntrance(index) { ScannedPrescriptionCard(vm, scan) }
            }
            item { SectionTitle(vm.s("medicines")) }
            item {
                // Sample catalogue note — always visible, even in Owner Demo.
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        vm.s("sampleCatalogueNote"),
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp, color = Color(0xFF7A5A00)
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    label = { Text(vm.s("search")) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            itemsIndexed(medicines) { index, med ->
                StaggeredEntrance(index) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(med.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(med.form, color = SuncityMuted, fontSize = 13.sp)
                            Text(vm.s("askAtPharmacy"), color = SuncityBlue, fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
            item {
                Text(
                    "${vm.s("callClinic")} — 053 453 4808",
                    color = SuncityMuted, fontSize = 13.sp
                )
            }
        }
    }
}

/** v2.2: one scanned prescription — photo thumbnail, date, status, OCR result. */
@Composable
private fun ScannedPrescriptionCard(vm: AppViewModel, scan: ScannedPrescription) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, scan.fileName) {
        value = loadScanBitmap(context, scan.fileName)
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Scanned prescription photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                )
            }
            Column {
                Text(
                    "${vm.s("scanPrescription")} • ${scan.date}",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
                Text(scan.status, color = SuncityGreen, fontSize = 13.sp)
                if (scan.matchedNames.isNotEmpty()) {
                    Text(
                        "✓ ${scan.matchedNames.joinToString(", ")}",
                        fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (scan.unmatchedLines.isNotEmpty()) {
                    Text(
                        "${vm.s("ocrUnmatchedTitle")}: ${scan.unmatchedLines.size}",
                        color = SuncityMuted, fontSize = 13.sp
                    )
                }
            }
        }
    }
}
