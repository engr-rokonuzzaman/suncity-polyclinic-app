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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.FamilyMember
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal
import java.time.LocalDate
import java.util.UUID

private fun bookPackage(vm: AppViewModel, nav: NavController, packageId: String) {
    val pkg = ClinicData.packages.firstOrNull { it.id == packageId } ?: return
    val booking = Booking(
        id = UUID.randomUUID().toString(),
        kind = BookingKind.PACKAGE,
        packageId = pkg.id, packageName = pkg.nameEn,
        date = LocalDate.now().plusDays(1).toString(), time = "08:00 AM",
        token = vm.nextToken(),
        patientName = vm.profile?.name ?: "",
        phone = vm.profile?.phoneE164 ?: "",
        insurance = vm.profile?.insuranceProvider ?: "",
        paymentMethod = "Pay at clinic"
    )
    vm.addBooking(booking)
    nav.navigate("booking_success/${booking.id}")
}

private fun bookMedical(vm: AppViewModel, nav: NavController, type: String) {
    val booking = Booking(
        id = UUID.randomUUID().toString(),
        kind = BookingKind.MEDICAL,
        medicalType = type,
        date = LocalDate.now().plusDays(1).toString(), time = "10:00 AM",
        token = vm.nextToken(),
        patientName = vm.profile?.name ?: "",
        phone = vm.profile?.phoneE164 ?: "",
        insurance = vm.profile?.insuranceProvider ?: "",
        paymentMethod = "Pay at clinic"
    )
    vm.addBooking(booking)
    nav.navigate("booking_success/${booking.id}")
}

@Composable
fun PackagesScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(ClinicData.packages) { index, pkg ->
            var expanded by remember { mutableStateOf(false) }
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(pkg.nameEn, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            if (pkg.priceSar != null) {
                                Text("${pkg.priceSar} ${vm.s("sar")}", color = SuncityBlue,
                                    fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            } else {
                                Text(vm.s("priceConfirmedAtBooking"), color = SuncityAmber,
                                    fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        Text("${pkg.testsCount} ${vm.s("testsIncluded")}", color = SuncityMuted, fontSize = 13.sp)
                        if (expanded) {
                            Spacer(Modifier.height(8.dp))
                            pkg.tests.forEach { Text("• $it", fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp)) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Pressable(onClick = { expanded = !expanded }) {
                                Text(if (expanded) "▲ ${vm.s("close")}" else "▼ ${vm.s("viewAll")}",
                                    color = SuncityTeal, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.weight(1f))
                            Pressable(onClick = { bookPackage(vm, nav, pkg.id) }) {
                                Text(vm.s("bookPackage"), color = SuncityBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(vm.s("medicalsTitle"), fontWeight = FontWeight.Bold, fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 4.dp))
        }
        itemsIndexed(ClinicData.medicalTypes) { index, type ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(type, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(vm.s("open247"), color = SuncityMuted, fontSize = 13.sp)
                        }
                        Pressable(onClick = { bookMedical(vm, nav, type) }) {
                            Text(vm.s("bookNow"), color = SuncityBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalletScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var iqama by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle(vm.s("insuranceCards")) }
        item {
            val provider = vm.profile?.insuranceProvider?.takeIf { it.isNotBlank() }
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    if (provider != null) {
                        Text(provider, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SuncityBlue)
                        Text("${vm.s("memberIdOptional")}: ${vm.profile?.insuranceMemberId?.ifBlank { "—" }}",
                            color = SuncityMuted)
                        Text("${vm.s("approvalStatus")}: ${vm.s("approved")}", color = SuncityTeal, fontWeight = FontWeight.Bold)
                    } else {
                        Text(vm.s("insuranceProvider"), fontWeight = FontWeight.Bold)
                        Text(vm.s("profileSub"), color = SuncityMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(vm.s("familyProfiles"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Pressable(onClick = { showForm = !showForm }) {
                    Text("+ ${vm.s("addMember")}", color = SuncityBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (showForm) {
            item {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it },
                            label = { Text(vm.s("yourName")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = relation, onValueChange = { relation = it },
                            label = { Text(vm.s("relation")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = iqama, onValueChange = { if (it.length <= 10) iqama = it.filter { c -> c.isDigit() } },
                            label = { Text(vm.s("iqamaNumber")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        PrimaryButton(vm.s("save"), enabled = name.isNotBlank() && relation.isNotBlank(), onClick = {
                            vm.addFamilyMember(FamilyMember(UUID.randomUUID().toString(), name.trim(), relation.trim(), iqama.trim()))
                            name = ""; relation = ""; iqama = ""; showForm = false
                        })
                    }
                }
            }
        }
        itemsIndexed(vm.family) { index, member ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(member.name, fontWeight = FontWeight.Bold)
                        Text(member.relation, color = SuncityMuted, fontSize = 13.sp)
                        if (member.iqamaNumber.isNotBlank())
                            Text("${vm.s("iqamaNumber")}: ${member.iqamaNumber}", color = SuncityMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Text(vm.s("iqamaNotVerified"), color = SuncityMuted, fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp))
        }
    }
}
