package com.suncitypolyclinicsa.app.data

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
    // Dr Sher Rafiq is from the site. Doctor photos are NOT available — the UI
    // uses initials avatars, never generated faces.
    val doctors = listOf(
        Doctor("d01", "Dr Mujibur Rahman", "family", "Specialist, Family Medicine", "أخصائي طب الأسرة", "02:00 PM", "10:00 PM", "Monday"),
        Doctor("d02", "Dr Mohammed Anwarul Haque", "peds", "Specialist, Pediatrics", "أخصائي طب الأطفال", "04:00 PM", "12:00 AM", "Saturday"),
        Doctor("d03", "Dr Mohammad Tariq", "gp", "Senior General Physician", "استشاري الطب العام", "04:00 PM", "12:00 AM", "Thursday", phone = "0534534808"),
        Doctor("d04", "Dr Mahmudul Hasan", "gp", "Senior General Physician", "استشاري الطب العام", "08:00 AM", "04:00 PM", "Sunday"),
        Doctor("d05", "Dr Imran Ahmad", "ophth", "Specialist, Ophthalmology", "أخصائي طب العيون", "04:00 PM", "12:00 AM", "Thursday"),
        Doctor("d06", "Dr Shafqat Ali", "ophth", "Specialist, Ophthalmology", "أخصائي طب العيون", "04:00 PM", "12:00 AM", "Thursday"),
        Doctor("d07", "Dr A.J. Ansary", "ortho", "Orthopedic Resident", "مقيم جراحة العظام", "04:00 PM", "12:00 AM", ""),
        Doctor("d08", "Dr Afroza Khanum", "obgyn", "Specialist, Obs & Gyne", "أخصائية النساء والتوليد", "08:00 AM", "04:00 PM", "Wednesday"),
        Doctor("d09", "Dr Afroza Ahmed", "gp", "General Physician", "طبيب عام", "04:00 PM", "12:00 AM", "Saturday"),
        Doctor("d10", "Dr Rahman Zeb", "internal", "Specialist, Internal Medicine", "أخصائي الطب الباطني", "04:00 PM", "12:00 AM", "Wednesday"),
        Doctor("d11", "Dr Mohammad Shahanoor Chowdhury", "gp", "General Physician", "طبيب عام", "08:00 AM", "04:00 PM", "Monday"),
        Doctor("d12", "Dr Sidra Yousaf", "obgyn", "Specialist, Obs & Gyne", "أخصائية النساء والتوليد", "08:00 AM", "04:00 PM", "Wednesday"),
        Doctor("d13", "Dr Muhammad Ilyas", "gp", "General Physician", "طبيب عام", "02:00 PM", "10:00 PM", "Sunday"),
        Doctor("d14", "Dr Ijaz ul Haq", "gp", "General Physician", "طبيب عام", "08:00 AM", "04:00 PM", "Sunday", phone = "0535435440"),
        Doctor("d15", "Dr Imran Khan", "gp", "General Physician", "طبيب عام", "06:00 AM", "02:00 PM", ""),
        Doctor("d16", "Dr Sher Rafiq", "dental", "Dentist", "طبيب أسنان", "04:00 PM", "12:00 AM", "", onDuty = false, note = "On leave"),
        Doctor("d17", "Dr Ahmed Raja", "dental", "Dental Surgeon", "جراح أسنان", "04:00 PM", "12:00 AM", "Thursday", phone = "0500049846"),
        Doctor("d18", "Dr Mousumi Islam", "dental", "Dentist", "طبيب أسنان", "04:00 PM", "12:00 AM", "Thursday")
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
     * FULL BODY CHECKUP: the clinic site lists TWO different prices
     * (170 SR on /health-packages, 185 SR on /services). The app MUST NOT
     * invent a settled price — it shows "Price confirmed at booking".
     */
    val packages = listOf(
        HealthPackage("pkg_fullbody", "Full Body Checkup", "فحص شامل للجسم", "ফুল বডি চেকআপ",
            priceSar = null, priceNote = "Price confirmed at booking", testsCount = 14,
            tests = listOf("CBC", "Blood Sugar (Fasting)", "Lipid Profile", "Liver Function", "Kidney Function", "Thyroid (TSH)", "Vitamin D", "Urine Routine", "ECG", "X-ray Chest", "HBA1c", "Calcium", "Uric Acid", "ESR")),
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

    val samplePrescriptions = listOf(
        Prescription("rx1", "Dr Mohammad Tariq", "2026-12-09",
            listOf("Paracetamol 500mg — 1 tablet twice daily after food (5 days)", "Cetirizine 10mg — 1 tablet at night (5 days)"),
            "2027-01-09"),
        Prescription("rx2", "Dr Afroza Khanum", "2026-12-02",
            listOf("Folic Acid 5mg — 1 tablet daily", "Iron tablet — 1 tablet daily after food"),
            "2027-01-02")
    )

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
        ApprovalRequest("ap3", "Mohammed Ali", "SAICO", "Full Body Checkup", 170, ApprovalStatus.APPROVED)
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
