package com.suncitypolyclinicsa.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.suncitypolyclinicsa.app.data.ApprovalRequest
import com.suncitypolyclinicsa.app.data.ApprovalStatus
import com.suncitypolyclinicsa.app.data.Booking
import com.suncitypolyclinicsa.app.data.BookingKind
import com.suncitypolyclinicsa.app.data.BookingStatus
import com.suncitypolyclinicsa.app.data.ChatMessage
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.FamilyMember
import com.suncitypolyclinicsa.app.data.LabReport
import com.suncitypolyclinicsa.app.data.LocalStore
import com.suncitypolyclinicsa.app.data.ReportStatus
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.data.UserProfile
import com.suncitypolyclinicsa.app.data.isFirebaseConfigured
import com.suncitypolyclinicsa.app.i18n.I18n
import com.suncitypolyclinicsa.app.i18n.Language
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LocalStore(app)

    var language by mutableStateOf(Language.ARABIC) // Arabic-first
        private set
    val t: Map<String, String> get() = I18n.strings(language)
    fun s(key: String): String = t[key] ?: key

    var firebaseConfigured by mutableStateOf(isFirebaseConfigured(app))
        private set
    val isDemoMode: Boolean get() = !firebaseConfigured

    var profile by mutableStateOf<UserProfile?>(null)
        private set
    val isSignedIn: Boolean get() = profile != null
    val isAdmin: Boolean get() = profile?.role == Role.ADMIN

    var bookings = mutableStateListOf<Booking>()
        private set
    var family = mutableStateListOf<FamilyMember>()
        private set
    var reports = mutableStateListOf<LabReport>()
        private set
    var approvals = mutableStateListOf<ApprovalRequest>()
        private set
    var doctorOnDuty = mutableStateMapOf<String, Boolean>()
        private set
    var chatMessages = mutableStateListOf<ChatMessage>()
        private set

    var booted by mutableStateOf(false)
        private set

    // Booking draft
    var draftDoctorId by mutableStateOf("")
    var draftDate by mutableStateOf(LocalDate.now().plusDays(1))
    var draftTime by mutableStateOf("")
    var draftKind by mutableStateOf(BookingKind.CONSULTATION)
    var draftPackageId by mutableStateOf("")
    var draftMedicalType by mutableStateOf("")

    init {
        viewModelScope.launch {
            store.getLanguage()?.let { code ->
                language = Language.entries.firstOrNull { it.code == code } ?: Language.ARABIC
            }
            profile = store.loadProfile()
            bookings.addAll(store.loadBookings())
            family.addAll(store.loadFamily())
            booted = true
        }
        reports.addAll(ClinicData.sampleReports)
        approvals.addAll(ClinicData.sampleApprovals)
        ClinicData.doctors.forEach { doctorOnDuty[it.id] = it.onDuty }
    }

    /** Changes the UI language (and persists it). Named changeLanguage
     *  because the `language` property already generates setLanguage(). */
    fun changeLanguage(lang: Language) {
        language = lang
        viewModelScope.launch { store.saveLanguage(lang.code) }
    }

    /** Sets the signed-in profile (real Firebase UID path). */
    fun setSignedInProfile(p: UserProfile) {
        profile = p
        viewModelScope.launch { store.saveProfile(p) }
    }

    /** Demo sign-in (used ONLY while Firebase is not linked). No OTP is
     *  faked: the profile is created locally and labelled demo in the UI. */
    fun demoSignIn(phoneE164: String) {
        val uid = "demo-${phoneE164.filter { it.isDigit() }}"
        profile = UserProfile(uid = uid, phoneE164 = phoneE164)
        viewModelScope.launch { store.saveProfile(profile!!) }
    }

    fun completeProfile(
        name: String, iqama: String, dob: String, gender: String,
        insurance: String, memberId: String
    ) {
        val current = profile ?: return
        profile = current.copy(
            name = name, iqamaNumber = iqama, dateOfBirth = dob, gender = gender,
            insuranceProvider = insurance, insuranceMemberId = memberId,
            profileComplete = true
        )
        viewModelScope.launch { store.saveProfile(profile!!) }
    }

    /** Demo admin preview (Firebase not linked yet). Clearly labelled demo;
     *  when Firebase is linked, staff sign-in goes through Firebase Auth and
     *  the Firestore role check instead. */
    fun demoAdminPreview() {
        profile = UserProfile(
            uid = "demo-admin", phoneE164 = "+966500000000",
            name = "Clinic Admin (Demo)", role = Role.ADMIN, profileComplete = true
        )
        viewModelScope.launch { store.saveProfile(profile!!) }
    }

    fun signOut() {
        profile = null
        viewModelScope.launch { store.clearProfile() }
    }

    fun nextToken(): Int = (bookings.maxOfOrNull { it.token } ?: 0) + 1

    fun addBooking(booking: Booking) {
        bookings.add(0, booking)
        viewModelScope.launch { store.saveBookings(bookings) }
    }

    fun cancelBooking(id: String) {
        val idx = bookings.indexOfFirst { it.id == id }
        if (idx >= 0) {
            bookings[idx] = bookings[idx].copy(status = BookingStatus.CANCELLED)
            viewModelScope.launch { store.saveBookings(bookings) }
        }
    }

    fun addFamilyMember(member: FamilyMember) {
        family.add(member)
        viewModelScope.launch { store.saveFamily(family) }
    }

    fun releaseReport(id: String) {
        val idx = reports.indexOfFirst { it.id == id }
        if (idx >= 0) reports[idx] = reports[idx].copy(status = ReportStatus.RELEASED)
    }

    fun decideApproval(id: String, approved: Boolean) {
        val idx = approvals.indexOfFirst { it.id == id }
        if (idx >= 0) approvals[idx] = approvals[idx].copy(
            status = if (approved) ApprovalStatus.APPROVED else ApprovalStatus.REJECTED
        )
    }

    fun toggleDoctorDuty(id: String) {
        doctorOnDuty[id] = !(doctorOnDuty[id] ?: true)
    }

    // ---- Dates: Gregorian + Hijri (both shown on the booking date strip) ----
    fun nextDays(count: Int = 14): List<LocalDate> =
        (0 until count).map { LocalDate.now().plusDays(it.toLong()) }

    fun formatGregorian(date: LocalDate): String {
        val locale = when (language) {
            Language.ARABIC -> Locale("ar")
            Language.BENGALI -> Locale("bn")
            Language.ENGLISH -> Locale.ENGLISH
        }
        return date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale))
    }

    fun formatHijri(date: LocalDate): String {
        return try {
            val hijri = HijrahDate.from(date)
            val locale = when (language) {
                Language.ARABIC -> Locale("ar")
                Language.BENGALI -> Locale("bn")
                Language.ENGLISH -> Locale.ENGLISH
            }
            hijri.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
        } catch (_: Exception) { "" }
    }

    // ---- AI assistant: rule-based sample answers (general guidance only —
    //      never a diagnosis; diagnostic AI needs SFDA assessment). ----
    fun sendChat(text: String) {
        chatMessages.add(ChatMessage(fromUser = true, text = text))
        chatMessages.add(ChatMessage(fromUser = false, text = answerFor(text)))
    }

    private fun answerFor(text: String): String {
        val q = text.lowercase()
        val en = language == Language.ENGLISH
        val bn = language == Language.BENGALI
        fun pick(ar: String, enT: String, bnT: String) = when {
            bn -> bnT; en -> enT; else -> ar
        }
        return when {
            "book" in q || "حجز" in q || "موعد" in q || "বুক" in q || "অ্যাপয়েন্টমেন্ট" in q ->
                pick("يمكنك حجز موعد من تبويب «الأطباء»: اختر الطبيب ثم التاريخ والوقت، وستحصل على رقم دور مباشرة.",
                    "You can book from the Doctors tab: pick a doctor, then a date and time, and you will get a token number straight away.",
                    "ডাক্তার ট্যাব থেকে বুক করতে পারেন: ডাক্তার বেছে নিন, তারপর তারিখ ও সময় — সাথে সাথেই টোকেন নম্বর পাবেন।")
            "report" in q || "تقرير" in q || "مختبر" in q || "রিপোর্ট" in q || "ল্যাব" in q ->
                pick("تقارير المختبر والأشعة موجودة في تبويب «التقارير» مع شرح مبسّط ورمز تحقق. عند صدور نتيجة جديدة سنعلمك.",
                    "Lab and radiology reports are in the Reports tab, with a plain-language explanation and a verification code. We will notify you when a new result is released.",
                    "ল্যাব ও রেডিওলজি রিপোর্ট রিপোর্ট ট্যাবে আছে — সহজ ব্যাখ্যা আর যাচাইকরণ কোডসহ। নতুন রেজাল্ট এলে জানিয়ে দেওয়া হবে।")
            "insurance" in q || "تأمين" in q || "ইন্স্যুরেন্স" in q || "বীমা" in q ->
                pick("نقبل أكثر من ٢٥ خطة تأمين، منها بوبا والتعاونية وشيلد. يمكنك إضافة بطاقة التأمين من المحفظة ومتابعة حالة الموافقة.",
                    "We accept 25+ insurance plans, including Bupa, Tawuniya and Arabian Shield. Add your insurance card in the Wallet and follow the approval status there.",
                    "আমরা ২৫টির বেশি ইন্স্যুরেন্স প্ল্যান নিই — বুপা, তাউনিয়া, অ্যারাবিয়ান শিল্ডসহ। ওয়ালেটে কার্ড যোগ করুন, অ্যাপ্রুভালের অবস্থা ওখানেই দেখতে পাবেন।")
            "emergency" in q || "طوارئ" in q || "إسعاف" in q || "জরুরি" in q || "অ্যাম্বুলেন্স" in q ->
                pick("للطوارئ اتصل الآن على ٠٥٥٨٨٥١٠٠٣، أو على العيادة ٠٥٣٤٥٣٤٨٠٨. زر الطوارئ في الصفحة الرئيسية يتصل مباشرة.",
                    "For emergencies call 055 885 1003 now, or the clinic on 053 453 4808. The emergency button on the home screen calls directly.",
                    "জরুরি হলে এখনই 055 885 1003 নম্বরে কল করুন, অথবা ক্লিনিকে 053 453 4808। হোম স্ক্রিনের জরুরি বোতাম সরাসরি কল করে।")
            "package" in q || "باقة" in q || "فحص شامل" in q || "প্যাকেজ" in q || "চেকআপ" in q ->
                pick("باقاتنا تشمل الفحص الشامل وفحص السكري والكبد والكلى والغدة الدرقية وغيرها. سعر الفحص الشامل يُحدَّد عند الحجز لأن العيادة تعرض سعرين مختلفين على موقعها.",
                    "Our packages include Full Body, Diabetes, Liver, Kidney, Thyroid and more. The Full Body price is confirmed at booking because the clinic site lists two different prices.",
                    "আমাদের প্যাকেজে ফুল বডি, ডায়াবেটিস, লিভার, কিডনি, থাইরয়েডসহ আরও অনেক কিছু আছে। ফুল বডি চেকআপের দাম বুকিংয়ের সময় নিশ্চিত হবে — ক্লিনিকের সাইটে দুই রকম দাম দেওয়া আছে।")
            "iqama" in q || "إقامة" in q || "ইকামা" in q ->
                pick("فحص الإقامة متاح في العيادة للرجال والنساء. احجزه من قسم «الشهادات الطبية» وسيصلك إشعار عند صدور الشهادة.",
                    "Iqama medical is available at the clinic for men and women. Book it from Medical certificates and you will be notified when the certificate is ready.",
                    "ইকামা মেডিকেল ক্লিনিকে পুরুষ ও মহিলা সবার জন্য আছে। মেডিকেল সার্টিফিকেট বিভাগ থেকে বুক করুন — সার্টিফিকেট তৈরি হলে জানিয়ে দেওয়া হবে।")
            "time" in q || "دوام" in q || "ساعات" in q || "সময়" in q || "কখন" in q ->
                pick("أوقات الأطباء تظهر في صفحة كل طبيب. الطوارئ والإسعاف يعملان ٢٤ ساعة طوال أيام الأسبوع.",
                    "Each doctor's duty hours are shown on their page. Emergency and ambulance run 24 hours, 7 days a week.",
                    "প্রত্যেক ডাক্তারের ডিউটির সময় তাঁর পেজে দেখানো আছে। জরুরি ও অ্যাম্বুলেন্স সপ্তাহে ৭ দিন, ২৪ ঘণ্টা চলে।")
            else -> pick(
                "أستطيع مساعدتك في الحجوزات، التقارير، الباقات، التأمين، وفحص الإقامة. اسألني عن أي منها!",
                "I can help with bookings, reports, packages, insurance and Iqama medical. Ask me about any of these!",
                "বুকিং, রিপোর্ট, প্যাকেজ, ইন্স্যুরেন্স আর ইকামা মেডিকেল নিয়ে সাহায্য করতে পারি। যেকোনো একটা বিষয়ে জিজ্ঞেস করুন!"
            )
        }
    }
}
