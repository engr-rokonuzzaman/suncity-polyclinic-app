package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.BookingStatus
import com.suncitypolyclinicsa.app.data.ClinicData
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

@Composable
fun BookingScreen(vm: AppViewModel, nav: NavController, doctorId: String, padding: PaddingValues) {
    val doctor = ClinicData.doctors.firstOrNull { it.id == doctorId } ?: return
    var date by remember { mutableStateOf(vm.draftDate) }
    var time by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Pay at clinic") }
    val slots = ClinicData.timeSlotsFor(doctor)
    val days = vm.nextDays(14)

    LazyColumn(Modifier.fillMaxSize().padding(padding)) {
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
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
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
        item {
            Box(Modifier.padding(horizontal = 16.dp)) {
                PrimaryButton(vm.s("confirmBooking"), enabled = time.isNotEmpty(), onClick = {
                    val booking = Booking(
                        id = UUID.randomUUID().toString(),
                        kind = BookingKind.CONSULTATION,
                        doctorId = doctor.id, doctorName = doctor.name,
                        department = ClinicData.departments.firstOrNull { it.id == doctor.departmentId }?.nameEn ?: "",
                        date = date.toString(), time = time,
                        token = vm.nextToken(),
                        patientName = vm.profile?.name ?: "",
                        phone = vm.profile?.phoneE164 ?: "",
                        insurance = vm.profile?.insuranceProvider ?: "",
                        paymentMethod = payment
                    )
                    vm.addBooking(booking)
                    nav.navigate("booking_success/${booking.id}") { popUpTo("home") }
                })
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun BookingSuccessScreen(vm: AppViewModel, nav: NavController, bookingId: String) {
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
    Column(
        Modifier.fillMaxSize().padding(24.dp),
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
                    Text("${booking.date} • ${booking.time}", color = SuncityMuted)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(vm.s("myBookings"), onClick = { nav.navigate("my_bookings") })
    }
}

@Composable
fun MyBookingsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (vm.bookings.isEmpty()) {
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
                            Pressable(onClick = { vm.cancelBooking(booking.id) }) {
                                Text(vm.s("cancelBooking"), color = SuncityDanger, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
