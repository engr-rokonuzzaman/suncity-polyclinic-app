package com.suncitypolyclinicsa.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NoMeals
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import com.suncitypolyclinicsa.app.R
import com.suncitypolyclinicsa.app.data.DayPart
import com.suncitypolyclinicsa.app.data.Doctor
import com.suncitypolyclinicsa.app.data.FoodRule
import com.suncitypolyclinicsa.app.data.MedicineDose
import com.suncitypolyclinicsa.app.data.Prescription
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityGreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityLightBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

@Composable
fun SuncityTopBar(title: String, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SuncityBlue)
            }
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (action != null && onAction != null) {
            Pressable(onClick = onAction) {
                Text(action, color = SuncityBlue, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

/** Doctor avatar: the REAL photo from the clinic website when available
 *  (photoRes != 0); initials only as a fallback. Never a generated face. */
@Composable
fun DoctorAvatar(doctor: Doctor, size: Int = 56) {
    if (doctor.photoRes != 0) {
        Image(
            painter = painterResource(doctor.photoRes),
            contentDescription = doctor.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
        )
    } else {
        val initials = doctor.name.removePrefix("Dr ").split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
        Box(
            modifier = Modifier.size(size.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(SuncityBlue, SuncityTeal))),
            contentAlignment = Alignment.Center
        ) {
            Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 3).sp)
        }
    }
}

/** 3D photo card (v2 §3.3): gradient border, shadow, slow Ken Burns zoom,
 *  press-tilt depth, gradient scrim + caption. Never a plain flat photo. */
@Composable
fun PhotoCard3D(
    imageRes: Int,
    caption: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    height: Int = 190
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(height.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .tiltPress(pressed)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick?.invoke() }
            .border(2.dp, Brush.linearGradient(listOf(SuncityBlue, SuncityTeal)), RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = caption,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(vividColorMatrix()),
            modifier = Modifier.fillMaxSize().scale(kenBurnsScale())
        )
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
        )
        Text(
            caption, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
        )
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SuncityBlue, contentColor = Color.White)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp)
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = SuncityBlue) }
}

@Composable
fun LogoHeader(subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.suncity_logo),
                contentDescription = "Suncity Polyclinic logo",
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp).width(220.dp),
                contentScale = ContentScale.FillWidth
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(subtitle, color = SuncityMuted, fontSize = 14.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp))
    }
}

@Composable
fun DemoBanner(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6))
    ) {
        Text(
            text, modifier = Modifier.padding(12.dp),
            fontSize = 13.sp, color = Color(0xFF7A5A00)
        )
    }
}

@Composable
fun EmptyState(text: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = SuncityMuted, textAlign = TextAlign.Center)
    }
}

/** In-app language switcher (Arabic / English / Bengali). */
@Composable
fun LanguagePicker(vm: com.suncitypolyclinicsa.app.ui.AppViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        com.suncitypolyclinicsa.app.i18n.Language.entries.forEach { lang ->
            val selected = vm.language == lang
            Pressable(onClick = { vm.changeLanguage(lang) }) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) SuncityBlue else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        lang.nativeLabel,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ---- v2 §7.3: structured prescription card (shared by Reports + Pharmacy) ----

fun dayPartLabel(vm: AppViewModel, part: DayPart): String = when (part) {
    DayPart.MORNING -> vm.s("takeMorning")
    DayPart.NOON -> vm.s("takeNoon")
    DayPart.NIGHT -> vm.s("takeNight")
}

fun dayPartIcon(part: DayPart): ImageVector = when (part) {
    DayPart.MORNING -> Icons.Filled.WbSunny
    DayPart.NOON -> Icons.Filled.LightMode
    DayPart.NIGHT -> Icons.Filled.NightsStay
}

fun foodLabel(vm: AppViewModel, rule: FoodRule): String = when (rule) {
    FoodRule.BEFORE_FOOD -> vm.s("beforeFood")
    FoodRule.AFTER_FOOD -> vm.s("afterFood")
    FoodRule.WITH_FOOD -> vm.s("withFood")
}

fun foodIcon(rule: FoodRule): ImageVector = when (rule) {
    FoodRule.BEFORE_FOOD -> Icons.Filled.NoMeals
    FoodRule.AFTER_FOOD -> Icons.Filled.Restaurant
    FoodRule.WITH_FOOD -> Icons.Filled.LunchDining
}

@Composable
private fun DoseChip(icon: ImageVector, label: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = SuncityBlue, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MedicineDoseCard(vm: AppViewModel, med: MedicineDose) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F7FF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("${med.name} • ${med.form}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("${vm.s("dose")}: ${med.doseText}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(vm.s("whenToTake"), color = SuncityMuted, fontSize = 12.sp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                med.times.forEach { part -> DoseChip(dayPartIcon(part), dayPartLabel(vm, part)) }
            }
            Spacer(Modifier.height(6.dp))
            Text(vm.s("howToTake"), color = SuncityMuted, fontSize = 12.sp)
            DoseChip(foodIcon(med.food), foodLabel(vm, med.food))
            Spacer(Modifier.height(6.dp))
            Text("${med.days} ${vm.s("daysCourse")} • ${vm.s("forPurpose")}: ${med.purpose}", fontSize = 14.sp)
        }
    }
}

/** One prescription, fully structured: verification status + code + QR,
 *  then each medicine with its when/how/days from the same data source.
 *  The schedule chips come from the data — never hand-written text. */
@Composable
fun PrescriptionCard(vm: AppViewModel, rx: Prescription, onOpenPharmacy: (() -> Unit)? = null) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(rx.doctorName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(rx.date, color = SuncityMuted, fontSize = 13.sp)
                }
                val (statusText, statusColor) = if (rx.verified) {
                    vm.s("prescriptionVerified") to SuncityGreen
                } else {
                    vm.s("prescriptionPendingVerification") to SuncityAmber
                }
                Text(statusText, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${vm.s("verificationCode")}: ", color = SuncityMuted, fontSize = 13.sp)
                Text(rx.verificationCode, fontWeight = FontWeight.ExtraBold, color = SuncityBlue, fontSize = 15.sp)
            }
            Spacer(Modifier.height(8.dp))
            QrCodeImage(
                "Suncity Polyclinic — Prescription ${rx.verificationCode} — Dr ${rx.doctorName}, ${rx.date} — Verify at pharmacy: +966 53 453 4808",
                140
            )
            Text(vm.s("scanToVerify"), color = SuncityMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            rx.medicines.forEach { med ->
                MedicineDoseCard(vm, med)
                Spacer(Modifier.height(8.dp))
            }
            Text("${vm.s("refillDue")}: ${rx.refillDue}", color = SuncityBlue, fontSize = 13.sp)
            if (onOpenPharmacy != null) {
                Spacer(Modifier.height(8.dp))
                Pressable(onClick = onOpenPharmacy) {
                    Text(vm.s("openPharmacy"), color = SuncityTeal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// ---- v2.1: vivid grade + glossy/futuristic treatment ----

/** Vivid grade for photos — a touch more saturation and contrast so clinic
 *  and doctor photos look sharp, clear and glossy, never dull ("মরা মরা"). */
fun vividColorMatrix(): ColorMatrix {
    val s = 1.3f
    val c = 1.12f
    val o = (1f - c) * 128f
    val r = 0.213f + 0.787f * s
    val g = 0.715f - 0.715f * s
    val b = 0.072f - 0.072f * s
    val r2 = 0.213f - 0.213f * s
    val g2 = 0.715f + 0.285f * s
    val b2 = 0.072f - 0.072f * s
    val r3 = 0.213f - 0.213f * s
    val g3 = 0.715f - 0.715f * s
    val b3 = 0.072f + 0.928f * s
    return ColorMatrix(
        floatArrayOf(
            c * r, c * g, c * b, 0f, o,
            c * r2, c * g2, c * b2, 0f, o,
            c * r3, c * g3, c * b3, 0f, o,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

/** An animated diagonal shine band sweeping across a card — the glossy
 *  "চকচক" feel. Self-contained: measures its own width. */
@Composable
fun ShineSweep(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val transition = rememberInfiniteTransition(label = "shine")
        val tx by transition.animateFloat(
            initialValue = -widthPx * 0.6f,
            targetValue = widthPx * 1.6f,
            animationSpec = infiniteRepeatable(tween(3200, delayMillis = 1500), RepeatMode.Restart),
            label = "shineTx"
        )
        Box(
            Modifier.fillMaxHeight().width(110.dp)
                .graphicsLayer { translationX = tx; rotationZ = 18f }
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/** Glassmorphism card — white with a glossy gradient border and a soft top
 *  highlight. */
@Composable
fun GlossyCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        SuncityBlue.copy(alpha = 0.55f),
                        SuncityTeal.copy(alpha = 0.55f),
                        Color.White
                    )
                ),
                RoundedCornerShape(16.dp)
            )
    ) {
        Box {
            content()
            // top gloss highlight
            Box(
                Modifier.fillMaxWidth().height(10.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.9f), Color.Transparent)
                        )
                    )
            )
        }
    }
}

/** Floating AI Doctor button — glossy gradient circle, pulsing glow ring,
 *  white AI icon. Sits on top of the main screens; the Scaffold mirrors
 *  it to the other side in Arabic RTL (FabPosition.End). */
@Composable
fun AiDoctorFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aiFabGlow")
    val ringScale by transition.animateFloat(
        initialValue = 1f, targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Restart),
        label = "aiFabRing"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.55f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Restart),
        label = "aiFabAlpha"
    )
    Pressable(onClick = onClick, modifier = modifier) {
        Box(Modifier.size(68.dp), contentAlignment = Alignment.Center) {
            // expanding glow ring
            Box(
                Modifier.size(68.dp).scale(ringScale).clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(SuncityTeal.copy(alpha = ringAlpha), Color.Transparent)
                        )
                    )
            )
            Box(
                Modifier.size(60.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(SuncityBlue, SuncityTeal, SuncityLightBlue))
                    )
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Psychology,
                    contentDescription = "AI Doctor",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

/** Our Clinic hero — the real team photo, vivid-graded, with a blue-teal
 *  glow scrim over the photo's own dark bottom (that dark area is what
 *  made it look dull), a shine sweep and a glass caption chip. The photo
 *  is the clinic's real team photo — never a stock photo passed off as
 *  the clinic. */
@Composable
fun GlossyClinicHero(vm: AppViewModel, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth().height(230.dp)
            .shadow(12.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .border(
                2.dp,
                Brush.linearGradient(listOf(SuncityBlue, SuncityTeal, SuncityLightBlue)),
                RoundedCornerShape(24.dp)
            )
    ) {
        Image(
            painter = painterResource(R.drawable.clinic_team),
            contentDescription = vm.s("ourClinic"),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(vividColorMatrix()),
            modifier = Modifier.fillMaxSize().scale(kenBurnsScale())
        )
        // top light + blue-teal glow scrim (turns the dark bottom into glow)
        Box(
            Modifier.fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.Transparent,
                            Color(0x660F3D91),
                            Color(0x9900B3A6)
                        )
                    )
                )
        )
        ShineSweep(Modifier.fillMaxSize())
        // glass caption chip
        Box(
            Modifier.align(Alignment.BottomStart).padding(16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.22f))
                .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(vm.s("ourClinic"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Text(
                    "${vm.s("ourDoctorsTeam")} • ${vm.s("since2007")}",
                    color = Color.White.copy(alpha = 0.95f), fontSize = 12.sp
                )
            }
        }
    }
}

/** Auto-sliding clinic gallery — one real photo after another, dot
 *  indicators, tap to view full-screen. Captions are honest: the team
 *  photo, real event photos, the dental unit, and the site's own welcome
 *  image (captioned as the clinic's welcome, never as an interior). */
@Composable
fun ClinicGallerySlider(vm: AppViewModel, modifier: Modifier = Modifier) {
    val slides = listOf(
        R.drawable.clinic_team to "ourDoctorsTeam",
        R.drawable.clinic_camp to "freeMedicalCamp",
        R.drawable.clinic_meeting to "communityMeeting",
        R.drawable.clinic_business to "businessMeeting",
        R.drawable.clinic_dental to "dentalCare",
        R.drawable.clinic_hero to "clinicWelcome"
    )
    val listState = rememberLazyListState()
    var enlarged by remember { mutableStateOf<Int?>(null) }
    // auto-advance every 4 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            val next = (listState.firstVisibleItemIndex + 1) % slides.size
            listState.animateScrollToItem(next)
        }
    }
    val currentPage = listState.firstVisibleItemIndex.coerceIn(0, slides.size - 1)
    Column(modifier) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(slides) { index, (res, key) ->
                PhotoCard3D(
                    res, vm.s(key), onClick = { enlarged = index },
                    modifier = Modifier.width(280.dp), height = 170
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            slides.indices.forEach { i ->
                Box(
                    Modifier.padding(horizontal = 3.dp)
                        .size(if (i == currentPage) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (i == currentPage) SuncityBlue else Color(0xFFB9C9E2))
                )
            }
        }
    }
    enlarged?.let { index ->
        val (res, key) = slides[index]
        Dialog(onDismissRequest = { enlarged = null }) {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
            ) {
                Column {
                    Image(
                        painter = painterResource(res),
                        contentDescription = vm.s(key),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.colorMatrix(vividColorMatrix()),
                        modifier = Modifier.fillMaxWidth().height(320.dp)
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(vm.s(key), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Pressable(onClick = { enlarged = null }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = vm.s("close"),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
