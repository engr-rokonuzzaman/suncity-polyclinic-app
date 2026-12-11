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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.FamilyMember
import com.suncitypolyclinicsa.app.data.HealthPackage
import com.suncitypolyclinicsa.app.data.SampleCollectionRequest
import com.suncitypolyclinicsa.app.i18n.Language
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal
import java.time.LocalDate
import java.util.UUID

// v2 §3.6: no booking with an empty name — send the patient to the profile
// screen first so the booking carries a real name and phone.
private fun bookPackage(vm: AppViewModel, nav: NavController, packageId: String) {
    val pkg = ClinicData.packages.firstOrNull { it.id == packageId } ?: return
    if (vm.profile?.name.isNullOrBlank() || vm.profile?.phoneE164.isNullOrBlank()) {
        nav.navigate("profile")
        return
    }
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
    if (vm.profile?.name.isNullOrBlank() || vm.profile?.phoneE164.isNullOrBlank()) {
        nav.navigate("profile")
        return
    }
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
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // v2 §5.2 + §5.5: home sample request + package comparison entry points
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Pressable(onClick = { nav.navigate("sample_collection") }, modifier = Modifier.weight(1f)) {
                    Card(shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                        modifier = Modifier.fillMaxWidth()) {
                        Text(vm.s("homeSampleRequest"), fontWeight = FontWeight.Bold, color = SuncityTeal,
                            modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                    }
                }
                Pressable(onClick = { nav.navigate("compare_packages") }, modifier = Modifier.weight(1f)) {
                    Card(shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                        modifier = Modifier.fillMaxWidth()) {
                        Text(vm.s("comparePackages"), fontWeight = FontWeight.Bold, color = SuncityBlue,
                            modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                    }
                }
            }
        }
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
                            // v2 §5.1: test preparation guidance
                            Spacer(Modifier.height(10.dp))
                            Text(vm.s("testPreparation"), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SuncityBlue)
                            ClinicData.prepKeysFor(pkg).forEach { key ->
                                Text("• ${vm.s(key)}", fontSize = 13.sp, color = SuncityMuted,
                                    modifier = Modifier.padding(top = 4.dp))
                            }
                            Text(vm.s("prepNote"), fontSize = 12.sp, color = SuncityMuted,
                                modifier = Modifier.padding(top = 4.dp))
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

/** v2 §5.5: compare 2–3 packages side by side (data from ClinicData only). */
@Composable
fun ComparePackagesScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var selected by remember { mutableStateOf(setOf<String>()) }
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(vm.s("comparePackages"), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(vm.s("selectToCompare"), color = SuncityMuted, fontSize = 13.sp)
        }
        itemsIndexed(ClinicData.packages) { _, pkg ->
            val isSelected = pkg.id in selected
            Card(shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = {
                            selected = when {
                                isSelected -> selected - pkg.id
                                selected.size < 3 -> selected + pkg.id
                                else -> selected
                            }
                        }
                    )
                    Column(Modifier.weight(1f)) {
                        Text(pkg.nameEn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${pkg.priceSar ?: "—"} ${vm.s("sar")} • ${pkg.testsCount} ${vm.s("testsIncluded")}",
                            color = SuncityMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        if (selected.size >= 2) {
            item {
                Text(vm.s("compareHint"), color = SuncityMuted, fontSize = 13.sp)
            }
            itemsIndexed(ClinicData.packages.filter { it.id in selected }) { _, pkg ->
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(pkg.nameEn, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = SuncityBlue)
                        Text("${pkg.priceSar ?: "—"} ${vm.s("sar")} • ${pkg.testsCount} ${vm.s("testsIncluded")}",
                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("${vm.s("bestFor")}: ${bestForLine(vm, pkg.id)}", fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        pkg.tests.take(5).forEach { Text("• $it", fontSize = 13.sp) }
                    }
                }
            }
        }
    }
}

/** Generic "best for" line from the package category only — never a
 *  diagnosis or a treatment recommendation. */
private fun bestForLine(vm: AppViewModel, pkgId: String): String {
    val bn = vm.language == Language.BENGALI
    val en = vm.language == Language.ENGLISH
    fun pick(ar: String, enT: String, bnT: String) = when {
        bn -> bnT; en -> enT; else -> ar
    }
    return when (pkgId) {
        "pkg_fullbody" -> pick("فحص صحي عام", "General health check", "সাধারণ স্বাস্থ্য পরীক্ষা")
        "pkg_diabetes" -> pick("رعاية ومتابعة السكري", "Diabetes care and control", "ডায়াবেটিসের যত্ন ও নিয়ন্ত্রণ")
        "pkg_liver" -> pick("صحة الكبد", "Liver health", "লিভারের স্বাস্থ্য")
        "pkg_kidney" -> pick("صحة الكلى", "Kidney health", "কিডনির স্বাস্থ্য")
        "pkg_basic" -> pick("فحص صحي أساسي", "Basic health check", "মৌলিক স্বাস্থ্য পরীক্ষা")
        "pkg_thyroid" -> pick("فحص الغدة الدرقية", "Thyroid check", "থাইরয়েড পরীক্ষা")
        "pkg_cbc" -> pick("فحص الدم", "Blood count check", "রক্ত পরীক্ষা")
        "pkg_fever" -> pick("فحص أسباب الحمى", "Fever investigation", "জ্বরের কারণ খোঁজা")
        "pkg_vitamin" -> pick("مستويات الفيتامينات", "Vitamin levels", "ভিটামিনের মাত্রা")
        else -> ""
    }
}

/** v2 §5.2: home sample collection — a REQUEST only, never a confirmed
 *  booking (home collection is not a listed clinic service). */
@Composable
fun SampleCollectionScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var name by remember { mutableStateOf(vm.profile?.name ?: "") }
    var phone by remember { mutableStateOf(localSaudiPhone(vm.profile?.phoneE164 ?: "")) }
    var address by remember { mutableStateOf("") }
    var test by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
    var time by remember { mutableStateOf("08:00 AM") }
    var submitted by remember { mutableStateOf(false) }
    val phoneValid = phone.matches(Regex("^05\\d{8}$"))
    val canSubmit = name.isNotBlank() && phoneValid && address.isNotBlank() && test.isNotBlank()

    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(vm.s("sampleCollectionTitle"), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(vm.s("requestSentNote"), color = SuncityMuted, fontSize = 13.sp)
        }
        if (!vm.homeSampleEnabled) {
            item {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6)),
                    modifier = Modifier.fillMaxWidth()) {
                    Text("${vm.s("homeSampleRequest")} — ${vm.s("callClinic")} 053 453 4808",
                        modifier = Modifier.padding(16.dp), fontSize = 14.sp)
                }
            }
        } else if (submitted) {
            item {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(vm.s("requestSentNote"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SuncityTeal)
                        Spacer(Modifier.height(6.dp))
                        Text("$test • $date • $time", color = SuncityMuted)
                    }
                }
            }
            item {
                PrimaryButton(vm.s("myBookings"), onClick = { nav.navigate("my_bookings") })
            }
        } else {
            item {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it },
                            label = { Text(vm.s("yourName")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { if (it.length <= 10) phone = it.filter { c -> c.isDigit() } },
                            // v2.3: label is "Mobile number"; the example is a placeholder.
                            label = { Text(vm.s("enterMobile")) },
                            placeholder = { Text(vm.s("mobileHint")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (phone.isNotEmpty() && !phoneValid) {
                            Text(vm.s("enterValidSaudiMobile"), color = SuncityDanger, fontSize = 13.sp)
                        }
                        OutlinedTextField(value = address, onValueChange = { address = it },
                            label = { Text(vm.s("yourAddress")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text(vm.s("testOrPackage"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClinicData.packages) { pkg ->
                                val selectedPkg = test == pkg.nameEn
                                Pressable(onClick = { test = pkg.nameEn }) {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedPkg) SuncityBlue else Color(0xFFF2F7FF)
                                        )
                                    ) {
                                        Text(pkg.nameEn, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            color = if (selectedPkg) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp, fontWeight = if (selectedPkg) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                        Text(vm.s("preferredDate"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(vm.nextDays(7)) { day ->
                                val selectedDay = day == date
                                Pressable(onClick = { date = day }) {
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedDay) SuncityBlue else Color(0xFFF2F7FF)
                                        )
                                    ) {
                                        Text("${day.dayOfMonth} ${day.month.name.take(3)}",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            color = if (selectedDay) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        Text(vm.s("preferredTime"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("08:00 AM", "02:00 PM", "06:00 PM")) { slot ->
                                val selectedSlot = slot == time
                                Pressable(onClick = { time = slot }) {
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedSlot) SuncityTeal else Color(0xFFF2F7FF)
                                        )
                                    ) {
                                        Text(slot, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            color = if (selectedSlot) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        PrimaryButton(vm.s("submitRequest"), enabled = canSubmit, onClick = {
                            vm.requestSampleCollection(
                                SampleCollectionRequest(
                                    id = UUID.randomUUID().toString(),
                                    name = name.trim(), phone = "+966" + phone.removePrefix("0"),
                                    address = address.trim(), test = test,
                                    date = date.toString(), time = time
                                )
                            )
                            submitted = true
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        // v2 §5.4: this member's test history (local bookings only)
                        Spacer(Modifier.height(8.dp))
                        Text(vm.s("familyTestHistory"), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SuncityBlue)
                        val history = vm.bookings.filter { it.patientName == member.name }
                        if (history.isEmpty()) {
                            Text(vm.s("noTestHistory"), color = SuncityMuted, fontSize = 13.sp)
                        } else {
                            history.forEach { b ->
                                Text("• ${b.doctorName.ifBlank { b.packageName.ifBlank { b.medicalType } }} — ${b.date}",
                                    fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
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
