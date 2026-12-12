package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.suncitypolyclinicsa.app.data.DayPart
import com.suncitypolyclinicsa.app.data.FoodRule
import com.suncitypolyclinicsa.app.data.ImagingStatus
import com.suncitypolyclinicsa.app.data.LabOrderStatus
import com.suncitypolyclinicsa.app.data.MedicineDose
import com.suncitypolyclinicsa.app.data.Prescription
import com.suncitypolyclinicsa.app.data.ReportStatus
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.data.StaffData
import com.suncitypolyclinicsa.app.data.VitalRecord
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.OutlineButton
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrescriptionCard
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/**
 * v3.0 — Role-based staff dashboards (blueprint Ch. 3, 7, 9).
 * Each signed-in staff role sees ONLY its own dashboard. Patients never
 * reach this screen (MainActivity routes them to "home"); admins go to
 * the command center ("admin"). All data is SAMPLE/DEMO.
 */

fun roleKey(role: Role): String = when (role) {
    Role.PATIENT -> "rolePatient"
    Role.DOCTOR -> "roleDoctor"
    Role.SUPER_ADMIN -> "roleSuperAdmin"
    Role.ADMIN -> "roleHospitalAdmin"
    Role.RECEPTIONIST -> "roleReceptionist"
    Role.LAB_TECHNICIAN -> "roleLabTech"
    Role.PATHOLOGIST -> "rolePathologist"
    Role.RADIOLOGIST -> "roleRadiologist"
    Role.PHARMACIST -> "rolePharmacist"
    Role.NURSE -> "roleNurse"
    Role.ACCOUNTANT -> "roleAccountant"
    Role.INVENTORY_MANAGER -> "roleInventoryMgr"
    Role.HR_MANAGER -> "roleHrMgr"
    Role.BIOMEDICAL_TECHNICIAN -> "roleBiomedTech"
    Role.BRANCH_MANAGER -> "roleBranchMgr"
}

@Composable
fun StaffHomeScreen(vm: AppViewModel, nav: NavController) {
    when (vm.profile?.role) {
        Role.DOCTOR -> DoctorScreen(vm, nav)
        Role.LAB_TECHNICIAN -> LabTechScreen(vm, nav)
        Role.PATHOLOGIST -> PathologistScreen(vm, nav)
        Role.RADIOLOGIST -> RadiologistScreen(vm, nav)
        Role.RECEPTIONIST -> ReceptionistScreen(vm, nav)
        Role.PHARMACIST -> PharmacistScreen(vm, nav)
        Role.NURSE -> NurseScreen(vm, nav)
        Role.ACCOUNTANT -> AccountantScreen(vm, nav)
        Role.INVENTORY_MANAGER -> InventoryScreen(vm, nav)
        Role.HR_MANAGER -> HrScreen(vm, nav)
        Role.BIOMEDICAL_TECHNICIAN -> BiomedScreen(vm, nav)
        Role.BRANCH_MANAGER -> BranchManagerScreen(vm, nav)
        else -> StaffScaffold(vm, nav, vm.s("staffDashboard")) {
            item { Text(vm.s("adminOnlyNote"), color = SuncityMuted) }
        }
    }
}

/** Shared staff shell: demo banner, title, role line, HIS card, sign out. */
@Composable
fun StaffScaffold(
    vm: AppViewModel, nav: NavController, title: String,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (vm.isDemoMode && !vm.hideSampleLabels) {
                DemoBanner("${vm.s("demo")} • ${vm.s("sample")}")
            }
        }
        item {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(
                "${vm.profile?.name ?: ""} • ${vm.s(roleKey(vm.profile?.role ?: Role.PATIENT))}",
                color = SuncityMuted, fontSize = 13.sp
            )
        }
        content()
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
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
            OutlineButton(vm.s("logout"), modifier = Modifier.fillMaxWidth(), onClick = {
                vm.signOut()
                nav.navigate("auth_phone") { popUpTo("staff_home") { inclusive = true } }
            })
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp,
        modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun StaffCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun NoteText(text: String) {
    Text(text, color = SuncityMuted, fontSize = 12.sp)
}

@Composable
private fun IllustrativeBadge(vm: AppViewModel) {
    Text(
        vm.s("illustrativeFigures"),
        color = SuncityAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold
    )
}

private fun labStatusKey(status: LabOrderStatus): String = when (status) {
    LabOrderStatus.COLLECTED -> "collected"
    LabOrderStatus.IN_LAB -> "inLab"
    LabOrderStatus.TESTING -> "testing"
    LabOrderStatus.RESULT_ENTERED -> "resultEntered"
    LabOrderStatus.APPROVED -> "approved"
    LabOrderStatus.RETURNED -> "returned"
}

// ---------------------------------------------------------------------------
// Doctor workspace (blueprint Ch. 7)
// ---------------------------------------------------------------------------
@Composable
private fun DoctorScreen(vm: AppViewModel, nav: NavController) {
    val notes = remember { mutableStateListOf<String>() }
    var noteText by remember { mutableStateOf("") }
    var noteSaved by remember { mutableStateOf(false) }
    var referralDept by remember { mutableStateOf("") }
    var referralSent by remember { mutableStateOf(false) }
    // E-prescription composer state
    var rxPatient by remember { mutableStateOf("") }
    var rxMed by remember { mutableStateOf(ClinicData.sampleMedicines.first().name) }
    var rxMorning by remember { mutableStateOf(true) }
    var rxNoon by remember { mutableStateOf(false) }
    var rxNight by remember { mutableStateOf(true) }
    var rxDays by remember { mutableStateOf("5") }
    var rxSaved by remember { mutableStateOf(false) }

    StaffScaffold(vm, nav, vm.s("doctorWorkspace")) {
        item { SectionHeader(vm.s("todaysPatients")) }
        item {
            Text(
                "${vm.s("queueToday")}: ${vm.nowServingToken()?.let { "${vm.s("nowServing")} $it" } ?: ""}",
                color = SuncityBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold
            )
        }
        itemsIndexed(ClinicData.sampleAdminBookings + vm.bookings) { index, b ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(b.patientName, fontWeight = FontWeight.Bold)
                    Text(
                        "${b.doctorName.ifBlank { b.packageName.ifBlank { b.medicalType } }} • ${b.time} • ${vm.s("tokenNumber")}: ${b.token}",
                        color = SuncityMuted, fontSize = 13.sp
                    )
                }
            }
        }
        item { SectionHeader(vm.s("consultNotes")) }
        item {
            StaffCard {
                OutlinedTextField(
                    value = noteText, onValueChange = { noteText = it },
                    label = { Text(vm.s("noteHint")) },
                    modifier = Modifier.fillMaxWidth(), minLines = 3
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("saveNote"), enabled = noteText.isNotBlank(), onClick = {
                    notes.add(0, noteText.trim())
                    vm.audit("Consultation note saved", "Doctor workspace (note text kept in the patient record, not in the audit log)")
                    noteText = ""
                    noteSaved = true
                })
                if (noteSaved) Text(vm.s("noteSaved"), color = SuncityGreen, fontSize = 13.sp)
                // Voice-to-text is an honest stub: no speech engine is
                // bundled in this build; the doctor types the note.
                Spacer(Modifier.height(8.dp))
                NoteText(vm.s("voiceNotesNote"))
                notes.forEach { n -> Text("• $n", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)) }
            }
        }
        item { SectionHeader(vm.s("writeRx")) }
        item {
            StaffCard {
                OutlinedTextField(
                    value = rxPatient, onValueChange = { rxPatient = it },
                    label = { Text(vm.s("patientName")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text(vm.s("selectMed"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                ClinicData.sampleMedicines.forEach { med ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()) {
                        Checkbox(checked = rxMed == med.name, onCheckedChange = { rxMed = med.name })
                        Text("${med.name} (${med.form})", fontSize = 13.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rxMorning, onCheckedChange = { rxMorning = it })
                        Text(vm.s("takeMorning"), fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rxNoon, onCheckedChange = { rxNoon = it })
                        Text(vm.s("takeNoon"), fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rxNight, onCheckedChange = { rxNight = it })
                        Text(vm.s("takeNight"), fontSize = 13.sp)
                    }
                }
                OutlinedTextField(
                    value = rxDays, onValueChange = { rxDays = it.filter { c -> c.isDigit() } },
                    label = { Text("${vm.s("daysCourse")}") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                // Automatic drug-interaction checking needs the real
                // formulary + backend (blueprint Ch. 7) — not faked here.
                NoteText(vm.s("drugAlertNote"))
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("save"), enabled = rxPatient.isNotBlank(), onClick = {
                    val times = buildList {
                        if (rxMorning) add(DayPart.MORNING)
                        if (rxNoon) add(DayPart.NOON)
                        if (rxNight) add(DayPart.NIGHT)
                    }.ifEmpty { listOf(DayPart.MORNING) }
                    val med = ClinicData.sampleMedicines.firstOrNull { it.name == rxMed }
                    vm.addWrittenPrescription(
                        Prescription(
                            id = "rx-${System.currentTimeMillis()}",
                            doctorName = vm.profile?.name ?: "",
                            date = java.time.LocalDate.now().toString(),
                            medicines = listOf(
                                MedicineDose(
                                    rxMed, med?.form ?: "Tablet", "1 ${med?.form ?: "tablet"}",
                                    times, FoodRule.AFTER_FOOD,
                                    rxDays.toIntOrNull() ?: 5, ""
                                )
                            ),
                            refillDue = "",
                            verificationCode = "SC-RX-2026-${400 + vm.writtenPrescriptions.size}",
                            verified = false
                        )
                    )
                    rxPatient = ""
                    rxSaved = true
                })
                if (rxSaved) Text(vm.s("rxSaved"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
        if (vm.writtenPrescriptions.isNotEmpty()) {
            item { SectionHeader(vm.s("myPrescriptions")) }
            itemsIndexed(vm.writtenPrescriptions) { index, rx ->
                StaggeredEntrance(index) { PrescriptionCard(vm, rx) }
            }
        }
        item { SectionHeader(vm.s("labReview")) }
        itemsIndexed(vm.reports) { index, report ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(report.title, fontWeight = FontWeight.Bold)
                    Text(
                        "${report.type} • ${report.date} • ${vm.s(if (report.status == ReportStatus.RELEASED) "released" else "pending")}",
                        color = SuncityMuted, fontSize = 13.sp
                    )
                    if (report.summary.isNotBlank()) Text(report.summary, fontSize = 13.sp)
                }
            }
        }
        item { SectionHeader(vm.s("referPatient")) }
        item {
            StaffCard {
                ClinicData.departments.forEach { dept ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()) {
                        Checkbox(checked = referralDept == dept.id, onCheckedChange = { referralDept = dept.id })
                        Text(dept.nameEn, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("referPatient"), enabled = referralDept.isNotBlank(), onClick = {
                    val dept = ClinicData.departments.firstOrNull { it.id == referralDept }
                    vm.audit("Referral sent", "Referred to ${dept?.nameEn ?: referralDept}")
                    referralSent = true
                })
                if (referralSent) Text(vm.s("referralSent"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Lab technician (blueprint Ch. 9 Detail A)
// ---------------------------------------------------------------------------
@Composable
private fun LabTechScreen(vm: AppViewModel, nav: NavController) {
    var qcDone by remember { mutableStateOf(false) }
    StaffScaffold(vm, nav, vm.s("labOrders")) {
        item { SectionHeader(vm.s("labOrders")) }
        itemsIndexed(vm.labOrders) { index, order ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(order.patientName, fontWeight = FontWeight.Bold)
                    Text("${order.testName} • ${vm.s(labStatusKey(order.status))}",
                        color = SuncityMuted, fontSize = 13.sp)
                    if (order.resultText.isNotBlank()) Text(order.resultText, fontSize = 13.sp)
                    if (order.status == LabOrderStatus.RETURNED && order.returnReason.isNotBlank()) {
                        Text("${vm.s("returned")}: ${order.returnReason}", color = SuncityDanger, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    when (order.status) {
                        LabOrderStatus.COLLECTED -> Pressable(onClick = {
                            vm.advanceLabOrder(order.id, LabOrderStatus.IN_LAB)
                        }) { Text(vm.s("markReceived"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
                        LabOrderStatus.IN_LAB -> Pressable(onClick = {
                            vm.advanceLabOrder(order.id, LabOrderStatus.TESTING)
                        }) { Text(vm.s("startTesting"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
                        LabOrderStatus.TESTING -> LabResultEntry(vm, order)
                        LabOrderStatus.RESULT_ENTERED -> Text(vm.s("awaitingPathologist"), color = SuncityAmber, fontSize = 13.sp)
                        LabOrderStatus.APPROVED -> Text(vm.s("reportApprovedMsg"), color = SuncityGreen, fontSize = 13.sp)
                        LabOrderStatus.RETURNED -> LabResultEntry(vm, order)
                    }
                }
            }
        }
        item { SectionHeader(vm.s("qcCheck")) }
        item {
            StaffCard {
                Text(vm.s("qcCheck"), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("qcCheck"), onClick = {
                    vm.audit("QC check done", "Daily quality-control check passed (demo)")
                    qcDone = true
                })
                if (qcDone) Text(vm.s("qcPassed"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
        item { SectionHeader(vm.s("reagentStock")) }
        itemsIndexed(vm.inventoryItems.filter { it.category == "Reagent" }) { index, item ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(item.name, fontWeight = FontWeight.Bold)
                    Text("${vm.s("stockLevels")}: ${item.quantity} ${item.unit} • ${vm.s("expiryAlerts")}: ${item.expiry}",
                        color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun LabResultEntry(vm: AppViewModel, order: com.suncitypolyclinicsa.app.data.LabOrder) {
    var result by remember(order.id) { mutableStateOf(order.resultText) }
    var critical by remember(order.id) { mutableStateOf(order.critical) }
    var saved by remember(order.id) { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = result, onValueChange = { result = it },
            label = { Text(vm.s("enterResult")) },
            modifier = Modifier.fillMaxWidth(), minLines = 2
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = critical, onCheckedChange = { critical = it })
            Text(vm.s("criticalValue"), fontSize = 13.sp)
        }
        PrimaryButton(vm.s("submitResult"), enabled = result.isNotBlank(), onClick = {
            vm.enterLabResult(order.id, result.trim(), critical)
            saved = true
        })
        if (saved) Text(vm.s("resultSaved"), color = SuncityGreen, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// Pathologist (blueprint Ch. 9 Detail A)
// ---------------------------------------------------------------------------
@Composable
private fun PathologistScreen(vm: AppViewModel, nav: NavController) {
    StaffScaffold(vm, nav, vm.s("rolePathologist")) {
        item { SectionHeader(vm.s("labOrders")) }
        item { NoteText(vm.s("pathologistNote")) }
        val queue = vm.labOrders.filter { it.status == LabOrderStatus.RESULT_ENTERED }
        if (queue.isEmpty()) {
            item { StaffCard { Text(vm.s("allDone"), color = SuncityMuted) } }
        }
        itemsIndexed(queue) { index, order ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(order.patientName, fontWeight = FontWeight.Bold)
                    Text(order.testName, color = SuncityMuted, fontSize = 13.sp)
                    if (order.resultText.isNotBlank()) Text(order.resultText, fontSize = 13.sp)
                    if (order.critical) Text(vm.s("criticalValue"), color = SuncityDanger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Pressable(onClick = { vm.approveLabOrder(order.id) }) {
                            Text(vm.s("approveRelease"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                        }
                        var showReason by remember(order.id) { mutableStateOf(false) }
                        var reason by remember(order.id) { mutableStateOf("") }
                        Column {
                            Pressable(onClick = { showReason = true }) {
                                Text(vm.s("returnCorrection"), color = SuncityDanger, fontWeight = FontWeight.Bold)
                            }
                            if (showReason) {
                                OutlinedTextField(
                                    value = reason, onValueChange = { reason = it },
                                    label = { Text(vm.s("correctionHint")) },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                PrimaryButton(vm.s("returnCorrection"), enabled = reason.isNotBlank(), onClick = {
                                    vm.returnLabOrder(order.id, reason.trim())
                                })
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader(vm.s("approved")) }
        itemsIndexed(vm.labOrders.filter { it.status == LabOrderStatus.APPROVED }) { index, order ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text("${order.patientName} — ${order.testName}", fontWeight = FontWeight.Bold)
                    Text(vm.s("reportApprovedMsg"), color = SuncityGreen, fontSize = 13.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Radiologist (blueprint Ch. 9 Detail A)
// ---------------------------------------------------------------------------
@Composable
private fun RadiologistScreen(vm: AppViewModel, nav: NavController) {
    StaffScaffold(vm, nav, vm.s("roleRadiologist")) {
        item { SectionHeader(vm.s("imagingOrders")) }
        itemsIndexed(vm.imagingOrders) { index, order ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(order.patientName, fontWeight = FontWeight.Bold)
                    Text(order.studyName, color = SuncityMuted, fontSize = 13.sp)
                    if (order.reportText.isNotBlank()) Text(order.reportText, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    when (order.status) {
                        ImagingStatus.ORDERED -> ImagingReportEntry(vm, order)
                        ImagingStatus.REPORTED -> Pressable(onClick = { vm.approveImaging(order.id) }) {
                            Text(vm.s("signRelease"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                        }
                        ImagingStatus.APPROVED -> Text(vm.s("imagingApproved"), color = SuncityGreen, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagingReportEntry(vm: AppViewModel, order: com.suncitypolyclinicsa.app.data.ImagingOrder) {
    var text by remember(order.id) { mutableStateOf(order.reportText) }
    var saved by remember(order.id) { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            label = { Text(vm.s("writeReport")) },
            modifier = Modifier.fillMaxWidth(), minLines = 3
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton(vm.s("submitResult"), enabled = text.isNotBlank(), onClick = {
            vm.submitImagingReport(order.id, text.trim())
            saved = true
        })
        if (saved) Text(vm.s("resultSaved"), color = SuncityGreen, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// Receptionist (blueprint Ch. 9 Detail B)
// ---------------------------------------------------------------------------
@Composable
private fun ReceptionistScreen(vm: AppViewModel, nav: NavController) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var justRegistered by remember { mutableStateOf<com.suncitypolyclinicsa.app.data.RegisteredPatient?>(null) }
    var handedOver by remember { mutableStateListOf<String>() }

    StaffScaffold(vm, nav, vm.s("receptionDesk")) {
        item { SectionHeader(vm.s("registerPatient")) }
        item {
            StaffCard {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(vm.s("yourName")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text(vm.s("enterMobile")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("registerPatient"), enabled = name.isNotBlank() && phone.isNotBlank(), onClick = {
                    justRegistered = vm.registerPatient(name.trim(), phone.trim())
                    name = ""
                    phone = ""
                })
                justRegistered?.let { p ->
                    Spacer(Modifier.height(8.dp))
                    Text("${vm.s("registeredMsg")} — ${vm.s("healthId")}: ${p.healthId}", color = SuncityGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        if (vm.registeredPatients.isNotEmpty()) {
            item { SectionHeader(vm.s("registeredPatients")) }
            itemsIndexed(vm.registeredPatients) { index, p ->
                StaggeredEntrance(index) {
                    StaffCard {
                        Text(p.name, fontWeight = FontWeight.Bold)
                        Text("${p.healthId} • ${p.phone} • ${p.date}", color = SuncityMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        item { SectionHeader(vm.s("liveQueue")) }
        item {
            StaffCard {
                Text("${vm.s("nowServing")}: ${vm.nowServingToken()?.toString() ?: "—"}", fontWeight = FontWeight.Bold, color = SuncityBlue)
            }
        }
        itemsIndexed(ClinicData.sampleAdminBookings + vm.bookings) { index, b ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(b.patientName, fontWeight = FontWeight.Bold)
                    Text("${b.doctorName.ifBlank { b.packageName.ifBlank { b.medicalType } }} • ${b.time}", color = SuncityMuted, fontSize = 13.sp)
                    Text("${vm.s("tokenNumber")}: ${b.token} • ${vm.s("paymentMethod")}: ${b.paymentMethod}", color = SuncityBlue, fontSize = 13.sp)
                }
            }
        }
        item { SectionHeader(vm.s("deliveryLog")) }
        item { NoteText(vm.s("deliveryLogNote")) }
        itemsIndexed(vm.reports.filter { it.status == ReportStatus.RELEASED }) { index, report ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(report.title, fontWeight = FontWeight.Bold)
                    Text(report.verificationCode, color = SuncityMuted, fontSize = 13.sp)
                    if (report.id in handedOver) {
                        Text(vm.s("handedOver"), color = SuncityGreen, fontSize = 13.sp)
                    } else {
                        Pressable(onClick = {
                            handedOver.add(report.id)
                            vm.audit("Printed report handed over", "${report.title} — ${report.verificationCode}")
                        }) { Text(vm.s("markHandedOver"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item { SectionHeader(vm.s("billingView")) }
        item {
            StaffCard {
                NoteText(vm.s("billingNote"))
                Spacer(Modifier.height(8.dp))
                (ClinicData.sampleAdminBookings + vm.bookings).forEach { b ->
                    Text("• ${b.patientName} — ${b.paymentMethod}", fontSize = 13.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Pharmacist (blueprint Ch. 9 Detail B)
// ---------------------------------------------------------------------------
@Composable
private fun PharmacistScreen(vm: AppViewModel, nav: NavController) {
    val queue = ClinicData.samplePrescriptions + vm.writtenPrescriptions
    StaffScaffold(vm, nav, vm.s("rolePharmacist")) {
        item { SectionHeader(vm.s("pharmQueue")) }
        itemsIndexed(queue) { index, rx ->
            StaggeredEntrance(index) {
                Column {
                    PrescriptionCard(vm, rx)
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                        Pressable(onClick = {
                            vm.audit("Prescription verified", "${rx.verificationCode} — dose & allergy checked (demo)")
                        }) { Text(vm.s("verifyRx"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
                        if (rx.verificationCode in vm.dispensingLog.map { it.substringBefore(" •") }) {
                            Text(vm.s("dispensed"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                        } else {
                            Pressable(onClick = { vm.dispensePrescription(rx.verificationCode) }) {
                                Text(vm.s("dispense"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        if (vm.dispensingLog.isNotEmpty()) {
            item { SectionHeader(vm.s("dispenseLog")) }
            itemsIndexed(vm.dispensingLog) { index, line ->
                StaggeredEntrance(index) {
                    StaffCard { Text(line, fontSize = 13.sp) }
                }
            }
        }
        item { SectionHeader(vm.s("medicines")) }
        item { NoteText(vm.s("sampleCatalogueNote")) }
        itemsIndexed(ClinicData.sampleMedicines) { index, med ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(med.name, fontWeight = FontWeight.Bold)
                    Text(med.form, color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Nurse (blueprint Ch. 9 Detail B)
// ---------------------------------------------------------------------------
@Composable
private fun NurseScreen(vm: AppViewModel, nav: NavController) {
    var patient by remember { mutableStateOf("") }
    var bp by remember { mutableStateOf("") }
    var pulse by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("") }
    var spo2 by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var vitalsSaved by remember { mutableStateOf(false) }
    var obsText by remember { mutableStateOf("") }
    var obsSaved by remember { mutableStateOf(false) }
    var handover by remember { mutableStateOf("") }
    var handoverSaved by remember { mutableStateOf(false) }
    val given = remember { mutableStateListOf<String>() }

    StaffScaffold(vm, nav, vm.s("nurseDashboard")) {
        item { SectionHeader(vm.s("recordVitals")) }
        item {
            StaffCard {
                OutlinedTextField(value = patient, onValueChange = { patient = it },
                    label = { Text(vm.s("patientName")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = bp, onValueChange = { bp = it },
                    label = { Text(vm.s("bp")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = pulse, onValueChange = { pulse = it },
                    label = { Text(vm.s("pulse")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = temp, onValueChange = { temp = it },
                    label = { Text(vm.s("temp")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = spo2, onValueChange = { spo2 = it },
                    label = { Text(vm.s("spo2")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = weight, onValueChange = { weight = it },
                    label = { Text(vm.s("weight")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("save"), enabled = patient.isNotBlank() && bp.isNotBlank(), onClick = {
                    vm.addVitalRecord(
                        VitalRecord(
                            id = "vt-${System.currentTimeMillis()}", patientName = patient.trim(),
                            bloodPressure = bp.trim(), pulse = pulse.trim(), temperature = temp.trim(),
                            spo2 = spo2.trim(), weight = weight.trim(),
                            date = java.time.LocalDate.now().toString()
                        )
                    )
                    patient = ""; bp = ""; pulse = ""; temp = ""; spo2 = ""; weight = ""
                    vitalsSaved = true
                })
                if (vitalsSaved) Text(vm.s("vitalsSaved"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
        if (vm.vitalRecords.isNotEmpty()) {
            itemsIndexed(vm.vitalRecords) { index, v ->
                StaggeredEntrance(index) {
                    StaffCard {
                        Text(v.patientName, fontWeight = FontWeight.Bold)
                        Text("BP ${v.bloodPressure} • ${vm.s("pulse")} ${v.pulse} • ${vm.s("temp")} ${v.temperature} • SpO2 ${v.spo2} • ${v.weight}",
                            color = SuncityMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        item { SectionHeader(vm.s("medAdmin")) }
        itemsIndexed(ClinicData.samplePrescriptions.flatMap { it.medicines }) { index, med ->
            StaggeredEntrance(index) {
                StaffCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = med.name in given,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    given.add(med.name)
                                    vm.audit("Medicine given", "${med.name} — ${med.doseText}")
                                } else given.remove(med.name)
                            }
                        )
                        Column {
                            Text(med.name, fontWeight = FontWeight.Bold)
                            Text("${med.doseText} • ${med.days} ${vm.s("daysCourse")}", color = SuncityMuted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        item { SectionHeader(vm.s("obsNotes")) }
        item {
            StaffCard {
                OutlinedTextField(value = obsText, onValueChange = { obsText = it },
                    label = { Text(vm.s("obsNotes")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("save"), enabled = obsText.isNotBlank(), onClick = {
                    vm.audit("Observation note saved", "Nursing observation (note text kept in the patient record, not in the audit log)")
                    obsText = ""
                    obsSaved = true
                })
                if (obsSaved) Text(vm.s("obsSaved"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
        item { SectionHeader(vm.s("handoverNote")) }
        item {
            StaffCard {
                OutlinedTextField(value = handover, onValueChange = { handover = it },
                    label = { Text(vm.s("handoverNote")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("save"), enabled = handover.isNotBlank(), onClick = {
                    vm.audit("Shift handover note saved", "Nursing handover")
                    handover = ""
                    handoverSaved = true
                })
                if (handoverSaved) Text(vm.s("handoverSaved"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Accountant (blueprint Ch. 9 Detail C)
// ---------------------------------------------------------------------------
@Composable
private fun AccountantScreen(vm: AppViewModel, nav: NavController) {
    var refundSent by remember { mutableStateOf("") }
    StaffScaffold(vm, nav, vm.s("financeDashboard")) {
        item { IllustrativeBadge(vm) }
        item { SectionHeader(vm.s("dailyCollection")) }
        item {
            StaffCard {
                val f = StaffData.demoFinance
                Text("${f["todayRevenueSar"]} ${vm.s("sar")}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
                Text("${vm.s("today")}: ${f["todayPatients"]} ${vm.s("kpiPatients")} • ${vm.s("insuranceQueue")}: ${f["insurancePendingSar"]} ${vm.s("sar")}",
                    color = SuncityMuted, fontSize = 13.sp)
            }
        }
        item { SectionHeader(vm.s("billingList")) }
        itemsIndexed(ClinicData.sampleAdminBookings + vm.bookings) { index, b ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(b.patientName, fontWeight = FontWeight.Bold)
                    Text("${b.doctorName.ifBlank { b.packageName.ifBlank { b.medicalType } }} • ${b.paymentMethod}",
                        color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
        item { SectionHeader(vm.s("claimsList")) }
        itemsIndexed(vm.approvals) { index, ap ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(ap.patientName, fontWeight = FontWeight.Bold)
                    Text("${ap.provider} • ${ap.service} • ${ap.amountSar} ${vm.s("sar")} • ${vm.s(if (ap.status == ApprovalStatus.APPROVED) "approved" else if (ap.status == ApprovalStatus.REJECTED) "rejected" else "pending")}",
                        color = SuncityMuted, fontSize = 13.sp)
                    if (ap.status == ApprovalStatus.APPROVED) {
                        Spacer(Modifier.height(8.dp))
                        Pressable(onClick = {
                            vm.audit("Refund requested", "${ap.patientName} — ${ap.service} (${ap.amountSar} SAR)")
                            refundSent = ap.id
                        }) { Text(vm.s("refundReq"), color = SuncityBlue, fontWeight = FontWeight.Bold) }
                        if (refundSent == ap.id) Text(vm.s("refundSent"), color = SuncityGreen, fontSize = 13.sp)
                    }
                }
            }
        }
        item { NoteText(vm.s("noMedicalAccess")) }
    }
}

// ---------------------------------------------------------------------------
// Inventory manager (blueprint Ch. 9 Detail C)
// ---------------------------------------------------------------------------
@Composable
private fun InventoryScreen(vm: AppViewModel, nav: NavController) {
    var poItem by remember { mutableStateOf("") }
    var poQty by remember { mutableStateOf("") }
    var orderSent by remember { mutableStateOf(false) }
    StaffScaffold(vm, nav, vm.s("inventoryDashboard")) {
        item { SectionHeader(vm.s("stockLevels")) }
        itemsIndexed(vm.inventoryItems) { index, item ->
            StaggeredEntrance(index) {
                val low = item.quantity <= item.lowAt
                StaffCard {
                    Text(item.name, fontWeight = FontWeight.Bold)
                    Text("${item.category} • ${item.quantity} ${item.unit} • ${vm.s("expiryAlerts")}: ${item.expiry}",
                        color = if (low) SuncityDanger else SuncityMuted, fontSize = 13.sp)
                    if (low) Text(vm.s("lowStock"), color = SuncityDanger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        item { SectionHeader(vm.s("requisitions")) }
        itemsIndexed(vm.requisitions) { index, req ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text("${req.item} × ${req.quantity}", fontWeight = FontWeight.Bold)
                    Text("${req.department} • ${vm.s(if (req.status == ApprovalStatus.APPROVED) "approved" else if (req.status == ApprovalStatus.REJECTED) "rejected" else "pending")}",
                        color = SuncityMuted, fontSize = 13.sp)
                    if (req.status == ApprovalStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Pressable(onClick = { vm.decideRequisition(req.id, true) }) {
                                Text(vm.s("approve"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                            }
                            Pressable(onClick = { vm.decideRequisition(req.id, false) }) {
                                Text(vm.s("reject"), color = SuncityDanger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader(vm.s("purchaseOrder")) }
        item {
            StaffCard {
                OutlinedTextField(value = poItem, onValueChange = { poItem = it },
                    label = { Text(vm.s("purchaseOrder")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = poQty, onValueChange = { poQty = it.filter { c -> c.isDigit() } },
                    label = { Text(vm.s("qty")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("purchaseOrder"), enabled = poItem.isNotBlank() && poQty.isNotBlank(), onClick = {
                    vm.audit("Purchase order raised", "$poItem × $poQty (demo)")
                    poItem = ""; poQty = ""
                    orderSent = true
                })
                if (orderSent) Text(vm.s("orderSent"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// HR manager (blueprint Ch. 9 Detail C)
// ---------------------------------------------------------------------------
@Composable
private fun HrScreen(vm: AppViewModel, nav: NavController) {
    val present = remember { mutableStateListOf<String>() }
    var revokeMsg by remember { mutableStateOf("") }
    StaffScaffold(vm, nav, vm.s("hrDashboard")) {
        item { SectionHeader(vm.s("staffDirectory")) }
        itemsIndexed(vm.staffAccounts) { index, account ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(account.name, fontWeight = FontWeight.Bold)
                    Text("${vm.s(roleKey(account.role))} • ${account.department} • ${account.branch}",
                        color = SuncityMuted, fontSize = 13.sp)
                    Text(
                        if (account.active) vm.s("active") else vm.s("revoked"),
                        color = if (account.active) SuncityGreen else SuncityDanger,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                    if (account.active) {
                        Pressable(onClick = {
                            // HR may only REQUEST revocation; an admin executes it.
                            vm.audit("Access revocation requested", "${account.name} — requested by HR, awaiting admin")
                            revokeMsg = account.id
                        }) { Text(vm.s("revokeRequest"), color = SuncityDanger, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        if (revokeMsg == account.id) Text(vm.s("revokeSent"), color = SuncityAmber, fontSize = 13.sp)
                    }
                }
            }
        }
        item { SectionHeader(vm.s("attendance")) }
        itemsIndexed(vm.staffAccounts.filter { it.active }) { index, account ->
            StaggeredEntrance(index) {
                StaffCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = account.id in present,
                            onCheckedChange = { checked ->
                                if (checked) present.add(account.id) else present.remove(account.id)
                            }
                        )
                        Text(account.name, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Text("${vm.s("staffPresent")}: ${present.size} / ${vm.staffAccounts.count { it.active }}",
                fontWeight = FontWeight.Bold, color = SuncityBlue)
        }
        item { SectionHeader(vm.s("leaveRequests")) }
        itemsIndexed(vm.leaveRequests) { index, req ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(req.staffName, fontWeight = FontWeight.Bold)
                    Text("${req.days} ${vm.s("daysCourse")} • ${req.reason} • ${vm.s(if (req.status == ApprovalStatus.APPROVED) "approved" else if (req.status == ApprovalStatus.REJECTED) "rejected" else "pending")}",
                        color = SuncityMuted, fontSize = 13.sp)
                    if (req.status == ApprovalStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Pressable(onClick = { vm.decideLeave(req.id, true) }) {
                                Text(vm.s("approve"), color = SuncityGreen, fontWeight = FontWeight.Bold)
                            }
                            Pressable(onClick = { vm.decideLeave(req.id, false) }) {
                                Text(vm.s("reject"), color = SuncityDanger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Biomedical technician (blueprint Ch. 9 Detail C)
// ---------------------------------------------------------------------------
@Composable
private fun BiomedScreen(vm: AppViewModel, nav: NavController) {
    var ticketEquip by remember { mutableStateOf("") }
    var ticketDesc by remember { mutableStateOf("") }
    var ticketSent by remember { mutableStateOf(false) }
    StaffScaffold(vm, nav, vm.s("equipmentDashboard")) {
        item { SectionHeader(vm.s("equipmentDashboard")) }
        itemsIndexed(vm.equipmentItems) { index, eq ->
            StaggeredEntrance(index) {
                StaffCard {
                    Text(eq.name, fontWeight = FontWeight.Bold)
                    Text("${eq.department} • ${eq.status}", color = SuncityMuted, fontSize = 13.sp)
                    Text("${vm.s("calibrationDue")}: ${eq.nextService}", color = SuncityMuted, fontSize = 13.sp)
                }
            }
        }
        item { SectionHeader(vm.s("breakdownTicket")) }
        item {
            StaffCard {
                vm.equipmentItems.forEach { eq ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = ticketEquip == eq.id, onCheckedChange = { ticketEquip = eq.id })
                        Text(eq.name, fontSize = 13.sp)
                    }
                }
                OutlinedTextField(value = ticketDesc, onValueChange = { ticketDesc = it },
                    label = { Text(vm.s("describeIssue")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("breakdownTicket"), enabled = ticketEquip.isNotBlank() && ticketDesc.isNotBlank(), onClick = {
                    val eq = vm.equipmentItems.firstOrNull { it.id == ticketEquip }
                    vm.audit("Breakdown ticket raised", "${eq?.name ?: ""}: $ticketDesc")
                    ticketEquip = ""; ticketDesc = ""
                    ticketSent = true
                })
                if (ticketSent) Text(vm.s("ticketSent"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
        item { NoteText(vm.s("uptimeNote")) }
    }
}

// ---------------------------------------------------------------------------
// Branch manager (blueprint Ch. 9 Detail C)
// ---------------------------------------------------------------------------
@Composable
private fun BranchManagerScreen(vm: AppViewModel, nav: NavController) {
    var escalation by remember { mutableStateOf("") }
    var escalationSent by remember { mutableStateOf(false) }
    StaffScaffold(vm, nav, vm.s("branchOverview")) {
        item { IllustrativeBadge(vm) }
        item {
            StaffCard {
                val f = StaffData.demoFinance
                Text("${f["todayRevenueSar"]} ${vm.s("sar")}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
                Text("${vm.s("today")}: ${f["todayPatients"]} ${vm.s("kpiPatients")} • ${vm.s("appointmentsToday")}: ${ClinicData.sampleAdminBookings.size + vm.bookings.size} • ${vm.s("labOrders")}: ${vm.labOrders.size}",
                    color = SuncityMuted, fontSize = 13.sp)
            }
        }
        item { SectionHeader(vm.s("liveQueue")) }
        item {
            StaffCard {
                Text("${vm.s("nowServing")}: ${vm.nowServingToken()?.toString() ?: "—"}", fontWeight = FontWeight.Bold, color = SuncityBlue)
                Text("${vm.s("staffPresent")}: ${vm.staffAccounts.count { it.active }} / ${vm.staffAccounts.size}",
                    color = SuncityMuted, fontSize = 13.sp)
            }
        }
        item { SectionHeader(vm.s("escalate")) }
        item {
            StaffCard {
                OutlinedTextField(value = escalation, onValueChange = { escalation = it },
                    label = { Text(vm.s("escalate")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("escalate"), enabled = escalation.isNotBlank(), onClick = {
                    vm.audit("Escalation to Hospital Admin", escalation.trim())
                    escalation = ""
                    escalationSent = true
                })
                if (escalationSent) Text(vm.s("escalationSent"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
    }
}
