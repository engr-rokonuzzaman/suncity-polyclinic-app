package com.suncitypolyclinicsa.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suncitypolyclinicsa.app.R
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.Doctor
import com.suncitypolyclinicsa.app.ui.AnimatedCounter
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.ClinicGallerySlider
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.DoctorAvatar
import com.suncitypolyclinicsa.app.ui.GlossyCard
import com.suncitypolyclinicsa.app.ui.GlossyClinicHero
import com.suncitypolyclinicsa.app.ui.LoadingCards
import com.suncitypolyclinicsa.app.ui.PhotoCard3D
import com.suncitypolyclinicsa.app.ui.Pressable
import com.suncitypolyclinicsa.app.ui.SectionTitle
import com.suncitypolyclinicsa.app.ui.ShineSweep
import com.suncitypolyclinicsa.app.ui.StaggeredEntrance
import com.suncitypolyclinicsa.app.ui.animatedHeaderBrush
import com.suncitypolyclinicsa.app.ui.kenBurnsScale
import com.suncitypolyclinicsa.app.ui.liveDotPulse
import com.suncitypolyclinicsa.app.ui.pulseScale
import com.suncitypolyclinicsa.app.ui.vividColorMatrix
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityDanger
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal
import java.time.LocalDate
import kotlinx.coroutines.delay

fun dial(context: android.content.Context, number: String) {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
}

@Composable
fun HomeScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    val context = LocalContext.current
    val upcoming = vm.bookings.firstOrNull { it.status.name == "CONFIRMED" }
    val onDuty = vm.doctorsOnDutyToday()
    val nextSlot = vm.nextFreeSlot()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        // v2.3: bottom clearance so the last item clears the bottom bar + FAB.
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            // Animated gradient hero header (v2.1: + shine sweep = glossy)
            Box(
                modifier = Modifier.fillMaxWidth().background(brush = animatedHeaderBrush())
            ) {
                ShineSweep(Modifier.matchParentSize())
                Column(Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                    Text(
                        vm.s("appName"),
                        color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(vm.s("tagline"), color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    val name = vm.profile?.name?.takeIf { it.isNotBlank() }
                    Text(
                        if (name != null) "👋 $name" else "👋 ${vm.s("welcome")}",
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    if (vm.isDemoMode && !vm.hideSampleLabels) {
                        Spacer(Modifier.height(8.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(8.dp)) {
                            Text(" ${vm.s("demo")} • ${vm.s("sample")} ", color = Color.White,
                                fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }
        // v2.1: glossy Our Clinic hero — real team photo, vivid + glow
        item {
            GlossyClinicHero(
                vm,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        // v2 §3.4: Live Today card
        item { LiveTodayCard(vm, onDuty, nextSlot) }
        // v2 §3.4: Iqama medical hero card
        item { IqamaHeroCard(vm, nav) }
        item {
            // Animated stat counters
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(AnimatedCounter(18), vm.s("doctors"))
                StatCard(AnimatedCounter(8), vm.s("allDepartments"))
                StatCard(AnimatedCounter(300), "${vm.s("patientsDaily")}")
            }
        }
        item { SectionTitle(vm.s("quickActions")) }
        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().height(330.dp).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                userScrollEnabled = false
            ) {
                val actions: List<Triple<String, ImageVector, String>> = listOf(
                    Triple(vm.s("bookAppointment"), Icons.Filled.CalendarMonth, "doctors"),
                    Triple(vm.s("findDoctor"), Icons.Filled.Search, "doctors"),
                    Triple(vm.s("myReports"), Icons.Filled.Description, "reports"),
                    Triple(vm.s("healthPackages"), Icons.Filled.Favorite, "packages"),
                    Triple(vm.s("iqamaMedical"), Icons.Filled.MedicalServices, "medicals"),
                    Triple(vm.s("pharmacy"), Icons.Filled.LocalPharmacy, "pharmacy"),
                    Triple(vm.s("homeSampleRequest"), Icons.Filled.Science, "sample_collection"),
                    Triple(vm.s("verifyTitle"), Icons.Filled.Verified, "verify"),
                    Triple(vm.s("emergency"), Icons.Filled.WarningAmber, "emergency")
                )
                itemsIndexed(actions) { index, (label, icon, route) ->
                    StaggeredEntrance(index) {
                        val isEmergency = route == "emergency"
                        Pressable(onClick = { nav.navigate(route) }) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(100.dp)
                                    .scale(if (isEmergency) pulseScale() else 1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isEmergency) SuncityDanger else Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(icon, contentDescription = label,
                                        tint = if (isEmergency) Color.White else SuncityBlue,
                                        modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(label,
                                        color = if (isEmergency) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { SectionTitle(vm.s("upcomingAppointment")) }
        item {
            if (upcoming != null) {
                StaggeredEntrance(0) {
                    Pressable(onClick = { nav.navigate("my_bookings") }) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF))
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(upcoming.doctorName.ifBlank { upcoming.packageName.ifBlank { upcoming.medicalType } },
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("${upcoming.date} • ${upcoming.time}", color = SuncityMuted)
                                Spacer(Modifier.height(6.dp))
                                Text("${vm.s("tokenNumber")}: ${upcoming.token}",
                                    color = SuncityBlue, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                // v2 §5.6: live token status (demo queue)
                                vm.nowServingToken()?.let { serving ->
                                    Text("${vm.s("nowServing")}: $serving",
                                        color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) { Text(vm.s("noUpcoming"), modifier = Modifier.padding(16.dp), color = SuncityMuted) }
            }
        }
        // v2 §5.3: report-ready notices (in-app; released by the admin in demo)
        if (vm.reportNotices.isNotEmpty()) {
            item {
                Pressable(onClick = { nav.navigate("reports") }) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F7F0))
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Notifications, null, tint = SuncityTeal)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("${vm.reportNotices.size} • ${vm.s("reportReadyNotice")}",
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                vm.reportNotices.firstOrNull()?.let { id ->
                                    vm.reports.firstOrNull { it.id == id }?.let { rep ->
                                        Text(rep.title, color = SuncityMuted, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item { SectionTitle(vm.s("clinicGallery")) }
        item {
            // v2.1: auto-sliding clinic gallery — real photos only, honest captions
            ClinicGallerySlider(vm)
        }
        item { SectionTitle(vm.s("clinicInfo")) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = SuncityTeal)
                        Text(" ${ClinicData.ADDRESS_EN}", fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("• ${vm.s("since2007")}  •  ${vm.s("open247")}", color = SuncityMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Pressable(onClick = { dial(context, ClinicData.PHONE_CLINIC) }, modifier = Modifier.weight(1f)) {
                            Card(colors = CardDefaults.cardColors(containerColor = SuncityBlue),
                                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Filled.Phone, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Text(" ${vm.s("callClinic")}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        Pressable(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ClinicData.WHATSAPP_URL)))
                        }, modifier = Modifier.weight(1f)) {
                            Card(colors = CardDefaults.cardColors(containerColor = SuncityTeal),
                                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center) {
                                    Text(vm.s("whatsappChat"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    // v2 §3.4: directions to the clinic (Google Maps)
                    Pressable(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://maps.google.com/?q=2393+7158+Omar+Al+Moukhtar,+Thulaim,+Riyadh+12645")))
                    }) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFDCEBFF)),
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center) {
                                Icon(Icons.Filled.LocationOn, null, tint = SuncityBlue, modifier = Modifier.size(18.dp))
                                Text(" ${vm.s("directionsToClinic")}", color = SuncityBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

/** v2 §3.4: Live Today — today's date (Gregorian + Hijri), LIVE dot, how
 *  many doctors are on duty right now, and the next free slot. */
@Composable
private fun LiveTodayCard(vm: AppViewModel, onDuty: List<Doctor>, nextSlot: String?) {
    // v2.1: glossy glass card
    GlossyCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(10.dp).scale(liveDotPulse()).clip(CircleShape)
                        .background(SuncityGreen)
                )
                Spacer(Modifier.width(8.dp))
                Text(vm.s("liveToday"), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = SuncityBlue)
                Spacer(Modifier.weight(1f))
                Text(vm.formatGregorian(LocalDate.now()), color = SuncityMuted, fontSize = 12.sp)
            }
            Text(vm.formatHijri(LocalDate.now()), color = SuncityMuted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${vm.s("doctorsOnDutyToday")}: ", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("${AnimatedCounter(onDuty.size)}", fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 18.sp)
            }
            Text(
                "${vm.s("nextFreeSlot")}: ${nextSlot ?: vm.s("noSlotToday")}",
                color = SuncityMuted, fontSize = 13.sp
            )
        }
    }
}

/** v2 §3.4: Iqama medical hero — the clinic's best-known service. */
@Composable
private fun IqamaHeroCard(vm: AppViewModel, nav: NavController) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .height(150.dp).clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.clinic_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(vividColorMatrix()),
            modifier = Modifier.fillMaxSize().scale(kenBurnsScale())
        )
        Box(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xCC0F3D91), Color(0x9900B3A6))))
        )
        ShineSweep(Modifier.fillMaxSize())
        Column(Modifier.padding(16.dp)) {
            Text(vm.s("iqamaHeroTitle"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(vm.s("iqamaHeroSub"), color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Pressable(onClick = { nav.navigate("medicals") }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(vm.s("bookNow"), color = SuncityBlue, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: Int, label: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.border(
            1.dp,
            Brush.linearGradient(
                listOf(SuncityBlue.copy(alpha = 0.4f), SuncityTeal.copy(alpha = 0.4f))
            ),
            RoundedCornerShape(14.dp)
        )
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$value", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SuncityBlue)
            Text(label, fontSize = 11.sp, color = SuncityMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DoctorsScreen(vm: AppViewModel, nav: NavController, padding: PaddingValues) {
    var query by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var todayOnly by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(query, dept, todayOnly) {
        loading = true
        delay(500) // shimmer state while the list "loads"
        loading = false
    }
    val filtered = ClinicData.doctors.filter { d ->
        (dept.isEmpty() || d.departmentId == dept) &&
            (!todayOnly || vm.isOnDutyToday(d)) &&
            (query.isBlank() || d.name.contains(query, ignoreCase = true) ||
                (ClinicData.departments.firstOrNull { it.id == d.departmentId }?.nameEn?.contains(query, ignoreCase = true) == true))
    }
    Column(Modifier.fillMaxSize().padding(padding)) {
        // v2 §3.5: team banner with the real team photo
        PhotoCard3D(
            R.drawable.clinic_team, vm.s("ourDoctorsTeam"),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            height = 140
        )
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text(vm.s("searchPlaceholder")) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                DeptChip(vm.s("allDepartments"), dept.isEmpty() && !todayOnly) { dept = ""; todayOnly = false }
            }
            item {
                // v2 §5.6: "on duty today" filter
                DeptChip(vm.s("onDutyToday"), todayOnly) { todayOnly = !todayOnly }
            }
            ClinicData.departments.forEach { d ->
                item { DeptChip(d.nameEn, dept == d.id) { dept = d.id } }
            }
        }
        if (loading) {
            LoadingCards()
        } else if (filtered.isEmpty()) {
            com.suncitypolyclinicsa.app.ui.EmptyState(vm.s("noDoctors"))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(filtered) { index, doctor ->
                    StaggeredEntrance(index) {
                        val onDuty = vm.doctorOnDuty[doctor.id] ?: doctor.onDuty
                        // v2.1: tap opens the BIG doctor profile (not booking directly)
                        Pressable(onClick = { nav.navigate("doctor/${doctor.id}") }) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    DoctorAvatar(doctor, 72)
                                    Spacer(Modifier.size(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(doctor.titleEn, color = SuncityMuted, fontSize = 13.sp)
                                        Text(
                                            "${vm.s("duty")}: ${doctor.dutyStart} – ${doctor.dutyEnd}" +
                                                (if (doctor.offDay.isNotEmpty()) " • ${vm.s("offDay")}: ${doctor.offDay}" else ""),
                                            color = SuncityMuted, fontSize = 12.sp
                                        )
                                        Text(
                                            if (!onDuty) vm.s("onLeave") else vm.s("onDutyNow"),
                                            color = if (onDuty) SuncityTeal else SuncityDanger,
                                            fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                                        )
                                    }
                                    Text(vm.s("viewProfile"), color = SuncityBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeptChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Pressable(onClick = onClick) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (selected) SuncityBlue else Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}
