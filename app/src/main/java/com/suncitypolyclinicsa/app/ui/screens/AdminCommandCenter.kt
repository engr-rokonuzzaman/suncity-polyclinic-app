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
import androidx.compose.material3.OutlinedTextField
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
import com.suncitypolyclinicsa.app.data.LabOrderStatus
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.data.STAFF_ROLES
import com.suncitypolyclinicsa.app.data.StaffData
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.OutlineButton
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted

/**
 * v3.0 — Admin command center (blueprint Ch. 8): the 8 control panels.
 * Rendered ONLY for ADMIN (Hospital Admin) / SUPER_ADMIN. Every action
 * taken here is written to the append-only audit log. All figures are
 * SAMPLE/DEMO, badged as illustrative.
 */

private val PANELS = listOf(
    "users" to "panelUsers",
    "hospital" to "panelHospital",
    "services" to "panelServices",
    "laboratory" to "panelLaboratory",
    "financial" to "panelFinancial",
    "inventory" to "panelInventory",
    "communication" to "panelCommunication",
    "security" to "panelSecurity"
)

@Composable
fun AdminCommandCenterScreen(vm: AppViewModel, nav: NavController) {
    if (!vm.isAdmin) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text(vm.s("adminOnlyNote"), color = SuncityMuted)
        }
        return
    }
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
            Text(vm.s("commandCenter"), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(vm.s("adminDashboard"), color = SuncityMuted, fontSize = 13.sp)
        }
        itemsIndexed(PANELS) { index, (id, key) ->
            StaggeredEntrance(index) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Pressable(onClick = { nav.navigate("admin_panel/$id") }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(vm.s(key), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(vm.s("${key}Desc"), color = SuncityMuted, fontSize = 12.sp)
                            }
                            Text("›", fontSize = 24.sp, color = SuncityBlue)
                        }
                    }
                }
            }
        }
        item {
            OutlineButton(vm.s("logout"), modifier = Modifier.fillMaxWidth(), onClick = {
                vm.signOut()
                nav.navigate("auth_phone") { popUpTo("admin") { inclusive = true } }
            })
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdminPanelScreen(vm: AppViewModel, nav: NavController, panel: String) {
    if (!vm.isAdmin) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text(vm.s("adminOnlyNote"), color = SuncityMuted)
        }
        return
    }
    val titleKey = PANELS.firstOrNull { it.first == panel }?.second ?: "commandCenter"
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
            Text(vm.s(titleKey), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        }
        when (panel) {
            "users" -> UsersPanel(vm)
            "hospital" -> HospitalPanel(vm)
            "services" -> ServicesPanel(vm)
            "laboratory" -> LaboratoryPanel(vm)
            "financial" -> FinancialPanel(vm)
            "inventory" -> InventoryPanel(vm)
            "communication" -> CommunicationPanel(vm)
            "security" -> SecurityPanel(vm)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun LazyListScope.panelSection(title: String) {
    item {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.padding(top = 4.dp))
    }
}

private fun LazyListScope.panelNote(text: String) {
    item { Text(text, color = SuncityMuted, fontSize = 12.sp) }
}

private fun LazyListScope.panelCard(content: @Composable ColumnScope.() -> Unit) {
    item {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), content = content)
        }
    }
}

/** Plain card for use inside itemsIndexed (where the receiver is
 *  LazyItemScope, not LazyListScope). Same look as panelCard. */
@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

// --- 1. User Management -------------------------------------------------
private fun LazyListScope.UsersPanel(vm: AppViewModel) {
    panelSection(vm.s("userMgmt"))
    panelNote(vm.s("assignRoleNote"))
    itemsIndexed(vm.staffAccounts) { index, account ->
        StaggeredEntrance(index) {
            var expanded by remember(account.id) { mutableStateOf(false) }
            var message by remember(account.id) { mutableStateOf<String?>(null) }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(account.name, fontWeight = FontWeight.Bold)
                    Text(
                        "${vm.s(roleKey(account.role))} • ${account.department} • ${account.branch}",
                        color = SuncityMuted, fontSize = 13.sp
                    )
                    Text(
                        if (account.active) vm.s("active") else vm.s("revoked"),
                        color = if (account.active) SuncityGreen else SuncityDanger,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Pressable(onClick = { expanded = !expanded }) {
                            Text(vm.s("assignRole"), color = SuncityBlue, fontWeight = FontWeight.Bold)
                        }
                        if (account.active) {
                            Pressable(onClick = {
                                val err = vm.setStaffActive(account.id, false)
                                message = if (err == null) vm.s("accessRevoked") else vm.s(err)
                            }) { Text(vm.s("revokeAccess"), color = SuncityDanger, fontWeight = FontWeight.Bold) }
                        } else {
                            Pressable(onClick = {
                                val err = vm.setStaffActive(account.id, true)
                                message = if (err == null) vm.s("accessRestored") else vm.s(err)
                            }) { Text(vm.s("restoreAccess"), color = SuncityGreen, fontWeight = FontWeight.Bold) }
                        }
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        STAFF_ROLES.forEach { role ->
                            Pressable(onClick = {
                                val err = vm.assignRole(account.id, role)
                                message = if (err == null) vm.s("roleAssigned") else vm.s(err)
                                expanded = false
                            }) {
                                Text(
                                    vm.s(roleKey(role)),
                                    color = if (role == account.role) SuncityBlue else Color.Black,
                                    fontWeight = if (role == account.role) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                    message?.let { Text(it, color = SuncityAmber, fontSize = 13.sp) }
                }
            }
        }
    }
}

// --- 2. Hospital Management ----------------------------------------------
private fun LazyListScope.HospitalPanel(vm: AppViewModel) {
    panelSection(vm.s("hospitalProfile"))
    panelCard {
        Text(vm.s("appName"), fontWeight = FontWeight.Bold)
        Text(vm.s("address"), color = SuncityMuted, fontSize = 13.sp)
        Text("${vm.s("callClinic")}: 053 453 4808 • ${vm.s("callEmergency")}: 055 885 1003",
            color = SuncityMuted, fontSize = 13.sp)
        Text(vm.s("since2007"), color = SuncityMuted, fontSize = 13.sp)
    }
    panelSection(vm.s("departmentsList"))
    itemsIndexed(ClinicData.departments) { index, dept ->
        StaggeredEntrance(index) {
            PanelCard {
                Text(dept.nameEn, fontWeight = FontWeight.Bold)
                Text(
                    "${vm.s("doctors")}: ${ClinicData.doctors.count { it.departmentId == dept.id }}",
                    color = SuncityMuted, fontSize = 13.sp
                )
            }
        }
    }
    panelSection(vm.s("branchesList"))
    panelCard {
        Text("Batha — ${vm.s("mainBranch")}", fontWeight = FontWeight.Bold)
        Text(vm.s("branchesNote"), color = SuncityMuted, fontSize = 13.sp)
    }
}

// --- 3. Service Management -----------------------------------------------
private fun LazyListScope.ServicesPanel(vm: AppViewModel) {
    panelSection(vm.s("testCatalog"))
    panelNote(vm.s("priceUnverified"))
    itemsIndexed(ClinicData.packages) { index, pkg ->
        StaggeredEntrance(index) {
            PanelCard {
                Text(pkg.nameEn, fontWeight = FontWeight.Bold)
                val price = if (pkg.priceSar != null) "${pkg.priceSar} ${vm.s("sar")}"
                else vm.s("priceConfirmedAtBooking")
                Text("$price • ${pkg.testsCount} ${vm.s("testsIncluded")}",
                    color = SuncityMuted, fontSize = 13.sp)
                if (pkg.id != "pkg_fullbody") {
                    Text(vm.s("priceUnverifiedShort"), color = SuncityAmber, fontSize = 12.sp)
                }
            }
        }
    }
    panelSection(vm.s("doctorSchedule"))
    panelNote(vm.s("servicesNote"))
}

// --- 4. Laboratory Management ---------------------------------------------
private fun LazyListScope.LaboratoryPanel(vm: AppViewModel) {
    panelSection(vm.s("labOrders"))
    val counts = LabOrderStatus.entries.associateWith { st -> vm.labOrders.count { it.status == st } }
    panelCard {
        counts.forEach { (st, n) ->
            Text("${vm.s(when (st) {
                LabOrderStatus.COLLECTED -> "collected"
                LabOrderStatus.IN_LAB -> "inLab"
                LabOrderStatus.TESTING -> "testing"
                LabOrderStatus.RESULT_ENTERED -> "resultEntered"
                LabOrderStatus.APPROVED -> "approved"
                LabOrderStatus.RETURNED -> "returned"
            })}: $n", fontSize = 13.sp)
        }
    }
    itemsIndexed(vm.labOrders) { index, order ->
        StaggeredEntrance(index) {
            PanelCard {
                Text("${order.patientName} — ${order.testName}", fontWeight = FontWeight.Bold)
                Text(vm.s(when (order.status) {
                    LabOrderStatus.COLLECTED -> "collected"
                    LabOrderStatus.IN_LAB -> "inLab"
                    LabOrderStatus.TESTING -> "testing"
                    LabOrderStatus.RESULT_ENTERED -> "resultEntered"
                    LabOrderStatus.APPROVED -> "approved"
                    LabOrderStatus.RETURNED -> "returned"
                }), color = SuncityMuted, fontSize = 13.sp)
            }
        }
    }
    panelSection(vm.s("qcCheck"))
    panelNote(vm.s("qcNote"))
}

// --- 5. Financial Management ----------------------------------------------
private fun LazyListScope.FinancialPanel(vm: AppViewModel) {
    panelSection(vm.s("revenueToday"))
    item {
        Text(vm.s("illustrativeFigures"), color = SuncityAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    panelCard {
        val f = StaffData.demoFinance
        Text("${f["todayRevenueSar"]} ${vm.s("sar")}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
        Text("${vm.s("today")}: ${f["todayPatients"]} ${vm.s("kpiPatients")}",
            color = SuncityMuted, fontSize = 13.sp)
    }
    panelSection(vm.s("allTransactions"))
    itemsIndexed(vm.approvals) { index, ap ->
        StaggeredEntrance(index) {
            PanelCard {
                Text(ap.patientName, fontWeight = FontWeight.Bold)
                Text("${ap.provider} • ${ap.service} • ${ap.amountSar} ${vm.s("sar")} • ${vm.s(if (ap.status == ApprovalStatus.APPROVED) "approved" else if (ap.status == ApprovalStatus.REJECTED) "rejected" else "pending")}",
                    color = SuncityMuted, fontSize = 13.sp)
            }
        }
    }
    panelSection(vm.s("expenses"))
    panelNote(vm.s("expensesNote"))
    panelSection(vm.s("payroll"))
    panelNote(vm.s("payrollNote"))
}

// --- 6. Inventory Management ----------------------------------------------
private fun LazyListScope.InventoryPanel(vm: AppViewModel) {
    panelSection(vm.s("stockLevels"))
    itemsIndexed(vm.inventoryItems) { index, item ->
        StaggeredEntrance(index) {
            val low = item.quantity <= item.lowAt
            PanelCard {
                Text(item.name, fontWeight = FontWeight.Bold)
                Text("${item.category} • ${item.quantity} ${item.unit} • ${vm.s("expiryAlerts")}: ${item.expiry}",
                    color = if (low) SuncityDanger else SuncityMuted, fontSize = 13.sp)
                if (low) Text(vm.s("lowStock"), color = SuncityDanger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
    panelSection(vm.s("requisitions"))
    itemsIndexed(vm.requisitions) { index, req ->
        StaggeredEntrance(index) {
            PanelCard {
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
}

// --- 7. Communication Management ------------------------------------------
private fun LazyListScope.CommunicationPanel(vm: AppViewModel) {
    panelSection(vm.s("announcements"))
    item {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var sent by remember { mutableStateOf(false) }
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it },
                    label = { Text(vm.s("announcementTitle")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = body, onValueChange = { body = it },
                    label = { Text(vm.s("announcementBody")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(vm.s("sendAnnouncement"), enabled = title.isNotBlank() && body.isNotBlank(), onClick = {
                    vm.addAnnouncement(title.trim(), body.trim())
                    title = ""; body = ""
                    sent = true
                })
                if (sent) Text(vm.s("announcementSent"), color = SuncityGreen, fontSize = 13.sp)
            }
        }
    }
    itemsIndexed(vm.announcements) { index, an ->
        StaggeredEntrance(index) {
            PanelCard {
                Text(an.title, fontWeight = FontWeight.Bold)
                Text(an.body, fontSize = 13.sp)
                Text(an.date, color = SuncityMuted, fontSize = 12.sp)
            }
        }
    }
    panelSection(vm.s("panelCommunication"))
    panelNote(vm.s("commNote"))
}

// --- 8. Security and Audit -------------------------------------------------
private fun LazyListScope.SecurityPanel(vm: AppViewModel) {
    panelSection(vm.s("auditLog"))
    panelNote(vm.s("securityNote"))
    if (vm.auditLog.isEmpty()) {
        panelCard { Text(vm.s("auditEmpty"), color = SuncityMuted) }
    }
    itemsIndexed(vm.auditLog.reversed()) { index, entry ->
        StaggeredEntrance(index) {
            PanelCard {
                Text(entry.action, fontWeight = FontWeight.Bold)
                Text(entry.details, fontSize = 13.sp)
                Text(
                    "${entry.actor} • ${vm.s(roleKey(entry.actorRole))} • ${
                        java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date(entry.timeMillis))
                    }",
                    color = SuncityMuted, fontSize = 12.sp
                )
            }
        }
    }
    panelSection(vm.s("loginHistory"))
    panelCard {
        Text(vm.s("loginHistoryNote"), color = SuncityMuted, fontSize = 13.sp)
    }
    panelSection(vm.s("sessions"))
    panelCard {
        Text("${vm.s("sessions")}: 1 ${vm.s("active")} (${vm.profile?.name ?: ""})",
            fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Pressable(onClick = {
            vm.audit("All other sessions revoked", "Session control (demo)")
        }) { Text(vm.s("revokeSessions"), color = SuncityDanger, fontWeight = FontWeight.Bold) }
    }
    panelSection(vm.s("backupStatus"))
    panelCard {
        Text(vm.s("backupOk"), color = SuncityGreen, fontSize = 13.sp)
    }
}
