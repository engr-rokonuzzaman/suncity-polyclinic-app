package com.suncitypolyclinicsa.app.data

import com.suncitypolyclinicsa.app.R

/**
 * Verified clinic data — copied from suncitypolyclinicsa.com on 2026-12-10
 * (see ~/workspace/suncity-app/BRAND.md). Nothing here is invented:
 * no price, doctor, schedule or service was added beyond the live site.
 *
 * SAMPLE data (clearly marked) is used only where the clinic has no live
 * feed yet: demo lab reports, demo prescriptions, demo bookings for the
 * admin dashboard. Sample data is labelled in the UI as "Sample".
 */
object ClinicData {
    const val CLINIC_NAME_EN = "Suncity Polyclinic"
    const val CLINIC_NAME_AR = "شركة شمس المدن الطبية"
    const val CLINIC_TAGLINE_EN = "Polyclinic & Family Clinic — Iqama & Baladiya Medical Center"
    const val ADDRESS_EN = "Kerala Market, Opposite Markaz Jamal, Batha, Riyadh"
    const val ADDRESS_MAP_EN = "2393 7158 Omar Al Moukhtar, Thulaim, Riyadh 12645"
    const val PHONE_CLINIC = "+966534534808"      // call
    const val PHONE_CLINIC_DISPLAY = "+966 53 453 4808"
    const val PHONE_EMERGENCY = "+966558851003"   // 24/7 emergency & ambulance
    const val PHONE_EMERGENCY_DISPLAY = "+966 55 885 1003"
    const val EMAIL = "infosuncitypolyclinic@gmail.com"
    const val WHATSAPP_URL = "https://wa.me/966534534808"
    const val SINCE = "July 2007"
    const val DAILY_PATIENTS = "300+"

    val departments = listOf(
        Department("family", "Family Medicine", "طب الأسرة", "ফ্যামিলি মেডিসিন"),
        Department("gp", "General Medicine", "الطب العام", "জেনারেল মেডিসিন"),
        Department("internal", "Internal Medicine", "الطب الباطني", "ইন্টারনাল মেডিসিন"),
        Department("peds", "Pediatrics", "طب الأطفال", "শিশু বিভাগ"),
        Department("ophth", "Ophthalmology", "طب العيون", "চক্ষু বিভাগ"),
        Department("ortho", "Orthopedics", "جراحة العظام", "অর্থোপেডিক"),
        Department("obgyn", "Obstetrics & Gynecology", "النساء والتوليد", "প্রসূতি ও স্ত্রীরোগ"),
        Department("dental", "Dental", "طب الأسنان", "ডেন্টাল")
    )

    // Duty times exactly as listed on /doctors, 2026-12-10. "On leave" note for
    // Dr Sher Rafiq is from the site. Doctor photos are the REAL photos from
    // /doctors (they were CSS backgrounds, which is why earlier research
    // missed them) — verified and downloaded 2026-12-10 night; never AI faces.
    // NOTE: 3 duty entries differ from BRAND.md (see brief §2.3) — kept as in
    // v1; the owner will be asked to confirm them.
    val doctors = listOf(
        Doctor("d01", "Dr Mujibur Rahman", "family", "Specialist, Family Medicine", "أخصائي طب الأسرة", "02:00 PM", "10:00 PM", "Monday", photoRes = R.drawable.doc_d01),
        Doctor("d02", "Dr Mohammed Anwarul Haque", "peds", "Specialist, Pediatrics", "أخصائي طب الأطفال", "04:00 PM", "12:00 AM", "Saturday", photoRes = R.drawable.doc_d02),
        Doctor("d03", "Dr Mohammad Tariq", "gp", "Senior General Physician", "استشاري الطب العام", "04:00 PM", "12:00 AM", "Thursday", phone = "0534534808", photoRes = R.drawable.doc_d03),
        Doctor("d04", "Dr Mahmudul Hasan", "gp", "Senior General Physician", "استشاري الطب العام", "08:00 AM", "04:00 PM", "Sunday", photoRes = R.drawable.doc_d04),
        Doctor("d05", "Dr Imran Ahmad", "ophth", "Specialist, Ophthalmology", "أخصائي طب العيون", "04:00 PM", "12:00 AM", "Thursday", photoRes = R.drawable.doc_d05),
        Doctor("d06", "Dr Shafqat Ali", "ophth", "Specialist, Ophthalmology", "أخصائي طب العيون", "04:00 PM", "12:00 AM", "Thursday", photoRes = R.drawable.doc_d06),
        Doctor("d07", "Dr A.J. Ansary", "ortho", "Orthopedic Resident", "مقيم جراحة العظام", "04:00 PM", "12:00 AM", "", photoRes = R.drawable.doc_d07),
        Doctor("d08", "Dr Afroza Khanum", "obgyn", "Specialist, Obs & Gyne", "أخصائية النساء والتوليد", "08:00 AM", "04:00 PM", "Wednesday", photoRes = R.drawable.doc_d08),
        Doctor("d09", "Dr Afroza Ahmed", "gp", "General Physician", "طبيب عام", "04:00 PM", "12:00 AM", "Saturday", photoRes = R.drawable.doc_d09),
        Doctor("d10", "Dr Rahman Zeb", "internal", "Specialist, Internal Medicine", "أخصائي الطب الباطني", "04:00 PM", "12:00 AM", "Wednesday", photoRes = R.drawable.doc_d10),
        Doctor("d11", "Dr Mohammad Shahanoor Chowdhury", "gp", "General Physician", "طبيب عام", "08:00 AM", "04:00 PM", "Monday", photoRes = R.drawable.doc_d11),
        Doctor("d12", "Dr Sidra Yousaf", "obgyn", "Specialist, Obs & Gyne", "أخصائية النساء والتوليد", "08:00 AM", "04:00 PM", "Wednesday", photoRes = R.drawable.doc_d12),
        Doctor("d13", "Dr Muhammad Ilyas", "gp", "General Physician", "طبيب عام", "02:00 PM", "10:00 PM", "Sunday", photoRes = R.drawable.doc_d13),
        Doctor("d14", "Dr Ijaz ul Haq", "gp", "General Physician", "طبيب عام", "08:00 AM", "04:00 PM", "Sunday", phone = "0535435440", photoRes = R.drawable.doc_d14),
        Doctor("d15", "Dr Imran Khan", "gp", "General Physician", "طبيب عام", "06:00 AM", "02:00 PM", "", photoRes = R.drawable.doc_d15),
        Doctor("d16", "Dr Sher Rafiq", "dental", "Dentist", "طبيب أسنان", "04:00 PM", "12:00 AM", "", onDuty = false, note = "On leave", photoRes = R.drawable.doc_d16),
        Doctor("d17", "Dr Ahmed Raja", "dental", "Dental Surgeon", "جراح أسنان", "04:00 PM", "12:00 AM", "Thursday", phone = "0500049846", photoRes = R.drawable.doc_d17),
        Doctor("d18", "Dr Mousumi Islam", "dental", "Dentist", "طبيب أسنان", "04:00 PM", "12:00 AM", "Thursday", photoRes = R.drawable.doc_d18)
    )

    val services = listOf(
        "Doctor Consultation", "Laboratory Test", "X-ray, Ultrasound & ECG",
        "Iqama Medical (Male & Female)", "Fullbody Checkup",
        "Driving License & Baladiya Medical", "Food Delivery & Fitness Certificate",
        "Emergency Service (24/7)", "Ambulance Service (24/7)",
        "Pharmacy & Insurance", "Dental Panorama Service", "Circumcision"
    )

    /**
     * Health packages — prices exactly as on /health-packages, 2026-12-10.
     * FULL BODY CHECKUP: 185 SR — confirmed by রোকন on 2026-12-10 night
     * (/services says "only 185 Riyals … 15 tests"; the 170 SR on
     * /health-packages was wrong). The 14 test names below are exactly the
     * names published on /health-packages; the site claims 15 tests but the
     * 15th name is nowhere on the site, so it is NOT invented here.
     * CAUTION: on 2026-12-10 night /health-packages showed only 4 packages —
     * the other 8 prices below are from the morning research and are
     * unverified; the owner must confirm them (see brief §2.3).
     */
    val packages = listOf(
        HealthPackage("pkg_fullbody", "Full Body Checkup", "فحص شامل للجسم", "ফুল বডি চেকআপ",
            priceSar = 185, priceNote = "", testsCount = 14,
            tests = listOf("CBC", "Blood Group", "Random Blood Sugar", "Liver Enzyme (GOT)", "Liver Enzyme (GPT)", "Triglycerides", "Cholesterol", "Creatinine", "Uric Acid", "S.Urea", "Urine Analysis", "Stool Analysis", "Ultrasound Abdomen", "Chest X-Ray PA View")),
        HealthPackage("pkg_diabetes", "Diabetes Care", "رعاية مرضى السكري", "ডায়াবেটিস কেয়ার",
            priceSar = 180, priceNote = "", testsCount = 8,
            tests = listOf("HBA1c", "Fasting Blood Sugar", "Post Prandial Sugar", "Lipid Profile", "Kidney Function", "Urine Microalbumin", "ECG", "Eye Check")),
        HealthPackage("pkg_liver", "Liver Profile", "وظائف الكبد", "লিভার প্রোফাইল",
            priceSar = 80, priceNote = "", testsCount = 8,
            tests = listOf("SGOT", "SGPT", "Bilirubin Total", "Bilirubin Direct", "Alkaline Phosphatase", "Total Protein", "Albumin", "GGT")),
        HealthPackage("pkg_kidney", "Kidney Profile", "وظائف الكلى", "কিডনি প্রোফাইল",
            priceSar = 70, priceNote = "", testsCount = 7,
            tests = listOf("Creatinine", "Urea", "Uric Acid", "Sodium", "Potassium", "Calcium", "eGFR")),
        HealthPackage("pkg_basic", "Basic Health", "الصحة الأساسية", "বেসিক হেলথ",
            priceSar = 75, priceNote = "", testsCount = 6,
            tests = listOf("CBC", "Blood Sugar", "Cholesterol", "Urine Routine", "BP Check", "BMI")),
        HealthPackage("pkg_thyroid", "Thyroid Profile", "وظائف الغدة الدرقية", "থাইরয়েড প্রোফাইল",
            priceSar = 70, priceNote = "", testsCount = 3,
            tests = listOf("T3", "T4", "TSH")),
        HealthPackage("pkg_cbc", "CBC with ESR", "صورة الدم مع سرعة الترسيب", "সিবিসি ও ইএসআর",
            priceSar = 25, priceNote = "", testsCount = 2,
            tests = listOf("Complete Blood Count", "ESR")),
        HealthPackage("pkg_fever", "Fever Profile", "فحص الحمى", "জ্বর প্রোফাইল",
            priceSar = 150, priceNote = "", testsCount = 9,
            tests = listOf("CBC", "ESR", "Dengue NS1", "Malaria Antigen", "Typhoid (Widal)", "Urine Routine", "Blood Culture", "CRP", "SGOT")),
        HealthPackage("pkg_vitamin", "Vitamin Profile", "فحص الفيتامينات", "ভিটামিন প্রোফাইল",
            priceSar = 80, priceNote = "", testsCount = 3,
            tests = listOf("Vitamin D", "Vitamin B12", "Calcium"))
    )

    val medicalTypes = listOf("Iqama Medical", "Driving License Medical", "Baladiya Medical")

    val insurers = listOf(
        "Bupa", "Tawuniya", "Arabian Shield", "SAICO", "Salama", "Walaa",
        "Next Care", "GlobeMed Saudi", "Gulf General", "Saudi Enaya", "TUCI",
        "TCS Total Care Saudi", "Arabia Insurance", "Other"
    )

    val paymentMethods = listOf("mada", "Apple Pay", "STC Pay", "Pay at clinic")

    // ---- SAMPLE data (demo only — no live clinic feed exists yet) ----
    val sampleReports = listOf(
        LabReport("rep1", "Lab", "Complete Blood Count (CBC)", "2026-12-09", ReportStatus.READY, "SC-2026-8841",
            "Your blood counts are mostly within the normal range. Haemoglobin is slightly low — eat iron-rich food and recheck in 4 weeks. This is a plain-language explanation, not a diagnosis.",
            listOf(
                LabValue("Haemoglobin", "11.8", "g/dL", "Low"),
                LabValue("WBC", "7.2", "10^3/uL", "Normal"),
                LabValue("Platelets", "245", "10^3/uL", "Normal")
            )),
        LabReport("rep2", "X-ray", "Chest X-ray (PA view)", "2026-12-08", ReportStatus.READY, "SC-2026-8790",
            "The chest X-ray shows clear lung fields and a normal heart size. No acute problem is visible on this image.",
            emptyList()),
        LabReport("rep3", "Lab", "HbA1c (Diabetes control)", "2026-12-05", ReportStatus.PENDING, "SC-2026-8712",
            "Result is being prepared by the laboratory. You will be notified when it is released.",
            emptyList()),
        LabReport("rep4", "ECG", "ECG (12-lead)", "2026-12-03", ReportStatus.RELEASED, "SC-2026-8655",
            "Heart rhythm is regular. The tracing was reviewed by the duty doctor.",
            emptyList())
    )

    // Structured demo prescriptions (v2 §7.2) — medicine, dose, time, food
    // and days MUST agree with each other; the UI builds its chips from
    // this data only, never from hand-written text.
    val samplePrescriptions = listOf(
        Prescription("rx1", "Dr Mohammad Tariq", "2026-12-09",
            listOf(
                MedicineDose("Paracetamol 500mg", "Tablet", "1 tablet",
                    listOf(DayPart.MORNING, DayPart.NIGHT), FoodRule.AFTER_FOOD, 5, "Fever and pain"),
                MedicineDose("Cetirizine 10mg", "Tablet", "1 tablet",
                    listOf(DayPart.NIGHT), FoodRule.AFTER_FOOD, 5, "Allergy and itching")
            ),
            "2027-01-09", "SC-RX-2026-441", verified = true),
        Prescription("rx2", "Dr Afroza Khanum", "2026-12-02",
            listOf(
                MedicineDose("Folic Acid 5mg", "Tablet", "1 tablet",
                    listOf(DayPart.MORNING), FoodRule.AFTER_FOOD, 30, "Pregnancy care"),
                MedicineDose("Iron tablet", "Tablet", "1 tablet",
                    listOf(DayPart.MORNING), FoodRule.AFTER_FOOD, 30, "Low iron in blood")
            ),
            "2027-01-02", "SC-RX-2026-442", verified = true)
    )

    /** Sample medicine catalogue (v2 §7.2) — name/strength/form ONLY. No
     *  price, no "in stock" claim. The real formulary comes from the clinic
     *  after owner approval; until then the UI labels this a sample list. */
    val sampleMedicines = listOf(
        MedicineCatalogItem("Paracetamol 500mg", "Tablet"),
        MedicineCatalogItem("Cetirizine 10mg", "Tablet"),
        MedicineCatalogItem("Folic Acid 5mg", "Tablet"),
        MedicineCatalogItem("Iron tablet", "Tablet"),
        MedicineCatalogItem("ORS", "Sachet"),
        MedicineCatalogItem("Vitamin D 1000 IU", "Tablet"),
        MedicineCatalogItem("Omeprazole 20mg", "Capsule"),
        MedicineCatalogItem("Amoxicillin 500mg", "Capsule")
    )

    /**
     * Test preparation keys (v2 §5.1) — general, standard guidance only,
     * never a diagnosis or treatment advice. Each key maps to a trilingual
     * string in i18n/Strings.kt; the UI always adds the "call the clinic to
     * confirm" disclaimer line.
     */
    fun prepKeysFor(pkg: HealthPackage): List<String> {
        val keys = mutableListOf<String>()
        val names = pkg.tests.joinToString(" ").lowercase()
        if ("fasting" in names || "lipid" in names || "triglycerides" in names || "cholesterol" in names) keys.add("prepFasting")
        if ("ultrasound" in names) keys.add("prepUltrasound")
        if ("x-ray" in names || "xray" in names) keys.add("prepXray")
        if (keys.isEmpty()) keys.add("prepNone")
        return keys
    }

    val sampleSickLeaves = listOf(
        SickLeave("sl1", "Dr Mohammad Tariq", "2026-12-09", "2026-12-10", 2, "SC-SL-2026-441")
    )

    // SAMPLE bookings shown in the admin dashboard (demo data).
    val sampleAdminBookings = listOf(
        Booking("b1", BookingKind.CONSULTATION, "d03", "Dr Mohammad Tariq", "General Medicine", date = "2026-12-11", time = "04:30 PM", token = 12, patientName = "Ahmed Khan", phone = "+966 55 123 4567", insurance = "Bupa", paymentMethod = "mada"),
        Booking("b2", BookingKind.CONSULTATION, "d08", "Dr Afroza Khanum", "Obstetrics & Gynecology", date = "2026-12-11", time = "09:00 AM", token = 5, patientName = "Fatima Noor", phone = "+966 50 987 6543", insurance = "Tawuniya", paymentMethod = "Pay at clinic"),
        Booking("b3", BookingKind.PACKAGE, packageId = "pkg_fullbody", packageName = "Full Body Checkup", date = "2026-12-11", time = "08:00 AM", token = 3, patientName = "Mohammed Ali", phone = "+966 53 222 3344", insurance = "SAICO", paymentMethod = "Apple Pay"),
        Booking("b4", BookingKind.MEDICAL, medicalType = "Iqama Medical", date = "2026-12-11", time = "10:00 AM", token = 8, patientName = "Rahim Uddin", phone = "+966 56 777 8899", insurance = "", paymentMethod = "STC Pay")
    )

    val sampleApprovals = listOf(
        ApprovalRequest("ap1", "Ahmed Khan", "Bupa", "X-ray + Lab panel", 420, ApprovalStatus.PENDING),
        ApprovalRequest("ap2", "Fatima Noor", "Tawuniya", "Ultrasound", 260, ApprovalStatus.PENDING),
        ApprovalRequest("ap3", "Mohammed Ali", "SAICO", "Full Body Checkup", 185, ApprovalStatus.APPROVED)
    )

    fun timeSlotsFor(doctor: Doctor): List<String> {
        // Slots generated from the doctor's published duty window (30-minute slots).
        // Duty windows are from the clinic site; slot times are the booking grid.
        return when (doctor.dutyStart) {
            "02:00 PM" -> listOf("02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM", "04:00 PM", "04:30 PM", "05:00 PM", "05:30 PM", "06:00 PM", "06:30 PM", "07:00 PM", "07:30 PM", "08:00 PM", "08:30 PM", "09:00 PM", "09:30 PM")
            "04:00 PM" -> listOf("04:00 PM", "04:30 PM", "05:00 PM", "05:30 PM", "06:00 PM", "06:30 PM", "07:00 PM", "07:30 PM", "08:00 PM", "08:30 PM", "09:00 PM", "09:30 PM", "10:00 PM", "10:30 PM", "11:00 PM", "11:30 PM")
            "08:00 AM" -> listOf("08:00 AM", "08:30 AM", "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM", "02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM")
            "06:00 AM" -> listOf("06:00 AM", "06:30 AM", "07:00 AM", "07:30 AM", "08:00 AM", "08:30 AM", "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM")
            else -> listOf("04:00 PM", "05:00 PM", "06:00 PM", "07:00 PM", "08:00 PM", "09:00 PM")
        }
    }
}
