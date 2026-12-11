package com.suncitypolyclinicsa.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.BookingStatus
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.ConsultationMode
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DoctorAvatar
import com.suncitypolyclinicsa.app.ui.EmptyState
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.PrimaryButton
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal
import java.time.LocalDate
import java.util.UUID

/** +9665xxxxxxxx -> 05xxxxxxxx for the local-format phone field. */
internal fun localSaudiPhone(e164: String): String =
    if (e164.startsWith("+966")) "0" + e164.removePrefix("+966") else e164

@Composable
fun BookingScreen(vm: AppViewModel, nav: NavController, doctorId: String, padding: PaddingValues, mode: String = "in_person") {
    val doctor = ClinicData.doctors.firstOrNull { it.id == doctorId } ?: return
    // v2.1: consultation mode — in-person visit or video consultation
    var consultMode by remember(mode) {
        mutableStateOf(if (mode == "video") ConsultationMode.VIDEO else ConsultationMode.IN_PERSON)
    }
    var date by remember { mutableStateOf(vm.draftDate) }
    var time by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Pay at clinic") }
    // v2 §3.6: patient name + Saudi mobile are REQUIRED before Confirm.
    var name by remember { mutableStateOf(vm.profile?.name ?: "") }
    var phone by remember { mutableStateOf(localSaudiPhone(vm.profile?.phoneE164 ?: "")) }
    val nameValid = name.isNotBlank()
    val phoneValid = phone.matches(Regex("^05\\d{8}$"))
    val canConfirm = time.isNotEmpty() && nameValid && phoneValid
    val slots = ClinicData.timeSlotsFor(doctor)
    val days = vm.nextDays(14)

    Column(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            // v2.3: bottom clearance so the last field clears the FAB.
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(doctor, 64)
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(doctor.titleEn, color = SuncityMuted)
                            Text("${vm.s("duty")}: ${doctor.dutyStart} – ${doctor.dutyEnd}", color = SuncityMuted, fontSize = 13.sp)
                        }
                    }
                }
            }
            item { SectionTitle(vm.s("consultationMode")) }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeChip(
                        selected = consultMode == ConsultationMode.IN_PERSON,
                        icon = Icons.Filled.Person,
                        label = vm.s("inPersonVisit"),
                        color = SuncityBlue,
                        onClick = { consultMode = ConsultationMode.IN_PERSON },
                        modifier = Modifier.weight(1f)
                    )
                    ModeChip(
                        selected = consultMode == ConsultationMode.VIDEO,
                        icon = Icons.Filled.Videocam,
                        label = vm.s("videoConsultation"),
                        color = SuncityTeal,
                        onClick = { consultMode = ConsultationMode.VIDEO },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (consultMode == ConsultationMode.VIDEO) {
                    Text(
                        vm.s("videoCallNote"),
                        color = SuncityMuted, fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            item { SectionTitle(vm.s("patientDetails")) }
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text(vm.s("yourName")) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!nameValid && phone.isNotEmpty()) {
                        Text(vm.s("enterNameFirst"), color = SuncityDanger, fontSize = 13.sp)
                    }
                    OutlinedTextField(
                        value = phone, onValueChange = { if (it.length <= 10) phone = it.filter { c -> c.isDigit() } },
                        // v2.3: label is "Mobile number"; the example is a placeholder.
                        label = { Text(vm.s("enterMobile")) },
                        placeholder = { Text(vm.s("mobileHint")) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (phone.isNotEmpty() && !phoneValid) {
                        Text(vm.s("enterValidSaudiMobile"), color = SuncityDanger, fontSize = 13.sp)
                    }
                }
            }
            item { SectionTitle(vm.s("selectDate")) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(days) { day ->
                        val selected = day == date
                        Pressable(onClick = { date = day }) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) SuncityBlue else Color.White
                                )
                            ) {
                                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day.dayOfWeek.name.take(3), fontSize = 11.sp,
                                        color = if (selected) Color.White else SuncityMuted)
                                    Text("${day.dayOfMonth}", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    Text(day.month.name.take(3), fontSize = 11.sp,
                                        color = if (selected) Color.White else SuncityMuted)
                                }
                            }
                        }
                    }
                }
                // Gregorian + Hijri for the selected day
                Text(
                    "${vm.formatGregorian(date)}  •  ${vm.formatHijri(date)}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = SuncityMuted, fontSize = 13.sp
                )
            }
            item { SectionTitle(vm.s("selectTime")) }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().height(190.dp).padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    userScrollEnabled = false
                ) {
                    gridItems(slots) { slot ->
                        val selected = slot == time
                        Pressable(onClick = { time = slot }) {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) SuncityTeal else Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(slot, modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            item { SectionTitle(vm.s("paymentMethod")) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ClinicData.paymentMethods) { method ->
                        val selected = payment == method
                        Pressable(onClick = { payment = method }) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) SuncityBlue else Color.White
                                )
                            ) {
                                Text(method, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Text(
                    if (payment == "Pay at clinic") vm.s("payAtClinic") else "$payment • ${vm.s("demo")}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = SuncityMuted, fontSize = 12.sp
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
        // v2 §3.6: sticky Confirm bar — always visible, no scrolling to find it.
        Box(
            Modifier.fillMaxWidth().background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            PrimaryButton(vm.s("confirmBooking"), enabled = canConfirm, onClick = {
                val booking = Booking(
                    id = UUID.randomUUID().toString(),
                    kind = BookingKind.CONSULTATION,
                    doctorId = doctor.id, doctorName = doctor.name,
                    department = ClinicData.departments.firstOrNull { it.id == doctor.departmentId }?.nameEn ?: "",
                    date = date.toString(), time = time,
                    token = vm.nextToken(),
                    patientName = name.trim(),
                    phone = "+966" + phone.removePrefix("0"),
                    insurance = vm.profile?.insuranceProvider ?: "",
                    paymentMethod = payment,
                    consultationMode = consultMode
                )
                vm.addBooking(booking)
                nav.navigate("booking_success/${booking.id}") { popUpTo("home") }
            })
        }
    }
}

@Composable
fun BookingSuccessScreen(vm: AppViewModel, nav: NavController, bookingId: String) {
    val context = LocalContext.current
    val booking = vm.bookings.firstOrNull { it.id == bookingId }
    var shown by remember { mutableStateOf(false) }
    val checkScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (shown) 1f else 0.3f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.5f, stiffness = 300f
        ),
        label = "checkPop"
    )
    androidx.compose.runtime.LaunchedEffect(Unit) { shown = true }
    // v2.3: scrollable so the confirmation never overflows on small screens.
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = SuncityGreen,
            modifier = Modifier.size(96.dp).scale(checkScale))
        Spacer(Modifier.height(16.dp))
        Text(vm.s("bookingConfirmed"), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(vm.s("bookingConfirmedSub"), color = SuncityMuted, textAlign = TextAlign.Center)
        if (booking != null) {
            Spacer(Modifier.height(24.dp))
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(vm.s("tokenNumber"), color = SuncityMuted)
                    Text("${booking.token}", fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
                    Text(booking.doctorName.ifBlank { booking.packageName.ifBlank { booking.medicalType } }, fontWeight = FontWeight.Bold)
                    // v2.1: show whether this is an in-person or video consultation
                    if (booking.kind == BookingKind.CONSULTATION) {
                        Text(
                            if (booking.consultationMode == ConsultationMode.VIDEO) vm.s("videoConsultation") else vm.s("inPersonVisit"),
                            color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                    }
                    Text("${booking.date} • ${booking.time}", color = SuncityMuted)
                    Spacer(Modifier.height(8.dp))
                    // v2 §3.6: reference number + SMS note + WhatsApp share
                    Text(vm.s("referenceNumber"), color = SuncityMuted, fontSize = 13.sp)
                    Text("SC-${booking.token}-${booking.date}", fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 16.sp)
                    Text(vm.s("notifyBySms"), color = SuncityMuted, fontSize = 13.sp)
                }
            }
            // v2.1: video booking — say plainly the doctor calls on WhatsApp video
            if (booking.consultationMode == ConsultationMode.VIDEO) {
                Spacer(Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Videocam, null, tint = SuncityTeal, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(vm.s("videoCallNote"), fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    val shareText = "Suncity Polyclinic — " +
                        booking.doctorName.ifBlank { booking.packageName.ifBlank { booking.medicalType } } +
                        ", ${booking.date} ${booking.time}, ${vm.s("tokenNumber")}: ${booking.token}, " +
                        "${vm.s("referenceNumber")}: SC-${booking.token}-${booking.date}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, vm.s("shareOnWhatsApp")))
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(vm.s("shareOnWhatsApp"), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SuncityTeal)
            }
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(vm.s("myBookings"), onClick = { nav.navigate("my_bookings") })
    }
}

@Composable
fun MyBookingsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var rescheduleFor by remember { mutableStateOf<Booking?>(null) }
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // v2 §5.2: home sample collection requests (pending confirmation)
        if (vm.sampleRequests.isNotEmpty()) {
            item { SectionTitle(vm.s("homeSampleRequest")) }
            itemsIndexed(vm.sampleRequests) { index, req ->
                StaggeredEntrance(index) {
                    Card(shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0)),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(req.test, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${req.date} • ${req.time}", color = SuncityMuted, fontSize = 13.sp)
                            Text(vm.s("sampleRequestPending"), color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        if (vm.bookings.isEmpty() && vm.sampleRequests.isEmpty()) {
            item { EmptyState(vm.s("noBookings")) }
        }
        itemsIndexed(vm.bookings) { index, booking ->
            StaggeredEntrance(index) {
                Card(shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    booking.doctorName.ifBlank { booking.packageName.ifBlank { booking.medicalType } },
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                                )
                                Text("${booking.date} • ${booking.time}", color = SuncityMuted, fontSize = 13.sp)
                                Text("${vm.s("tokenNumber")}: ${booking.token} • ${booking.paymentMethod}",
                                    color = SuncityMuted, fontSize = 13.sp)
                                if (booking.kind == BookingKind.CONSULTATION) {
                                    Text(
                                        if (booking.consultationMode == ConsultationMode.VIDEO) vm.s("videoConsultation") else vm.s("inPersonVisit"),
                                        color = SuncityTeal, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                                    )
                                }
                                // v2 §5.6: live token status (demo queue)
                                if (booking.status == BookingStatus.CONFIRMED) {
                                    vm.nowServingToken()?.let { serving ->
                                        Text("${vm.s("nowServing")}: $serving",
                                            color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                            val statusColor = when (booking.status) {
                                BookingStatus.CONFIRMED -> SuncityBlue
                                BookingStatus.COMPLETED -> SuncityGreen
                                BookingStatus.CANCELLED -> SuncityMuted
                            }
                            Text(booking.status.name, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        if (booking.status == BookingStatus.CONFIRMED) {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                Pressable(onClick = { vm.cancelBooking(booking.id) }) {
                                    Text(vm.s("cancelBooking"), color = SuncityDanger, fontWeight = FontWeight.SemiBold)
                                }
                                // v2 §3.6: Reschedule
                                Pressable(onClick = { rescheduleFor = booking }) {
                                    Text(vm.s("reschedule"), color = SuncityBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // v2 §3.6: Reschedule dialog — new date (next 14 days) + time slots.
    rescheduleFor?.let { booking ->
        var newDate by remember(booking.id) { mutableStateOf(LocalDate.parse(booking.date)) }
        var newTime by remember(booking.id) { mutableStateOf(booking.time) }
        val doctor = ClinicData.doctors.firstOrNull { it.id == booking.doctorId }
        val slots = if (doctor != null) ClinicData.timeSlotsFor(doctor) else
            listOf("08:00 AM", "08:30 AM", "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM")
        AlertDialog(
            onDismissRequest = { rescheduleFor = null },
            title = { Text(vm.s("rescheduleTitle"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(vm.nextDays(14)) { day ->
                            val selected = day == newDate
                            Pressable(onClick = { newDate = day }) {
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) SuncityBlue else Color(0xFFF2F7FF)
                                    )
                                ) {
                                    Text("${day.dayOfMonth} ${day.month.name.take(3)}",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        userScrollEnabled = false
                    ) {
                        gridItems(slots) { slot ->
                            val selected = slot == newTime
                            Pressable(onClick = { newTime = slot }) {
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) SuncityTeal else Color(0xFFF2F7FF)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(slot, modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.rescheduleBooking(booking.id, newDate, newTime)
                    rescheduleFor = null
                }) { Text(vm.s("saveNewTime"), fontWeight = FontWeight.Bold, color = SuncityBlue) }
            },
            dismissButton = {
                TextButton(onClick = { rescheduleFor = null }) { Text(vm.s("cancel")) }
            }
        )
    }
}

/** v2.1: in-person vs video consultation toggle chip. */
@Composable
private fun ModeChip(
    selected: Boolean, icon: ImageVector, label: String, color: Color,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Pressable(onClick = onClick, modifier = modifier) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = if (selected) color else Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(icon, null, tint = if (selected) Color.White else color, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center
                )
            }
        }
    }
}
