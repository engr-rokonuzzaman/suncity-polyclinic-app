package com.suncitypolyclinicsa.app.data

/**
 * v3.0 — Sample staff data (DEMO ONLY).
 *
 * Every list here is clearly-labelled sample data for the owner demo.
 * None of it is real clinic data: no real staff roster, no real stock,
 * no real money. Financial figures are badged in the UI as
 * "Illustrative demo figures — not real clinic data" (blueprint Ch. 8).
 * Package prices: only Full Body Checkup 185 SR is verified; every other
 * price is unverified — ask the owner (see Services panel).
 */
object StaffData {

    /** Sample staff roster. Names are illustrative demo names. */
    val sampleStaff = listOf(
        StaffAccount("st01", "Dr Mohammad Tariq", Role.DOCTOR, "General Medicine", "Batha (Main)", "+966 55 111 0001"),
        StaffAccount("st02", "Dr Afroza Khanum", Role.DOCTOR, "Obstetrics & Gynecology", "Batha (Main)", "+966 55 111 0002"),
        StaffAccount("st03", "Clinic Super Admin", Role.SUPER_ADMIN, "Administration", "Batha (Main)", "+966 55 111 0003"),
        StaffAccount("st04", "Hospital Admin", Role.ADMIN, "Administration", "Batha (Main)", "+966 55 111 0004"),
        StaffAccount("st05", "Receptionist A", Role.RECEPTIONIST, "Front Desk", "Batha (Main)", "+966 55 111 0005"),
        StaffAccount("st06", "Lab Technician A", Role.LAB_TECHNICIAN, "Laboratory", "Batha (Main)", "+966 55 111 0006"),
        StaffAccount("st07", "Pathologist A", Role.PATHOLOGIST, "Laboratory", "Batha (Main)", "+966 55 111 0007"),
        StaffAccount("st08", "Radiologist A", Role.RADIOLOGIST, "Radiology", "Batha (Main)", "+966 55 111 0008"),
        StaffAccount("st09", "Pharmacist A", Role.PHARMACIST, "Pharmacy", "Batha (Main)", "+966 55 111 0009"),
        StaffAccount("st10", "Nurse A", Role.NURSE, "Nursing", "Batha (Main)", "+966 55 111 0010"),
        StaffAccount("st11", "Accountant A", Role.ACCOUNTANT, "Finance", "Batha (Main)", "+966 55 111 0011"),
        StaffAccount("st12", "Store Keeper A", Role.INVENTORY_MANAGER, "Store", "Batha (Main)", "+966 55 111 0012"),
        StaffAccount("st13", "HR Officer A", Role.HR_MANAGER, "Human Resources", "Batha (Main)", "+966 55 111 0013"),
        StaffAccount("st14", "Biomedical Engineer A", Role.BIOMEDICAL_TECHNICIAN, "Maintenance", "Batha (Main)", "+966 55 111 0014"),
        StaffAccount("st15", "Branch Manager A", Role.BRANCH_MANAGER, "Administration", "Batha (Main)", "+966 55 111 0015"),
        StaffAccount("st16", "Ex-Staff (Access Revoked)", Role.RECEPTIONIST, "Front Desk", "Batha (Main)", "+966 55 111 0016", active = false)
    )

    /** Lab orders. reportId links to ClinicData.sampleReports: rep1 (CBC),
     *  rep3 (HbA1c) — approving one releases that report to the patient. */
    val sampleLabOrders = listOf(
        LabOrder("lo1", "Ahmed Khan", "Complete Blood Count (CBC)", "rep1", LabOrderStatus.RESULT_ENTERED,
            resultText = "Hb 11.8 g/dL (Low), WBC 7.2, Platelets 245"),
        LabOrder("lo2", "Fatima Noor", "HbA1c (Diabetes control)", "rep3", LabOrderStatus.TESTING),
        LabOrder("lo3", "Mohammed Ali", "Lipid Profile", "", LabOrderStatus.IN_LAB),
        LabOrder("lo4", "Rahim Uddin", "Liver Function Test", "", LabOrderStatus.COLLECTED),
        LabOrder("lo5", "Sara Ahmed", "Thyroid Profile (TSH)", "", LabOrderStatus.RESULT_ENTERED,
            resultText = "TSH 4.8 mIU/L (High)", critical = true)
    )

    val sampleImagingOrders = listOf(
        ImagingOrder("im1", "Ahmed Khan", "Chest X-ray (PA view)", ImagingStatus.REPORTED,
            reportText = "Clear lung fields, normal heart size. No acute problem visible."),
        ImagingOrder("im2", "Fatima Noor", "Abdomen Ultrasound", ImagingStatus.ORDERED),
        ImagingOrder("im3", "Mohammed Ali", "ECG (12-lead)", ImagingStatus.APPROVED,
            reportText = "Regular rhythm, reviewed by the duty doctor.")
    )

    val sampleInventory = listOf(
        InventoryItem("inv1", "Paracetamol 500mg", "Medicine", 240, "tablets", "2027-06-30", 50),
        InventoryItem("inv2", "Amoxicillin 500mg", "Medicine", 18, "capsules", "2026-12-31", 30),
        InventoryItem("inv3", "CBC reagent kit", "Reagent", 4, "kits", "2027-03-15", 2),
        InventoryItem("inv4", "Syringe 5ml", "Consumable", 500, "pieces", "2028-01-01", 100),
        InventoryItem("inv5", "X-ray film 14x17", "Consumable", 22, "sheets", "2027-09-01", 10),
        InventoryItem("inv6", "Gloves (box)", "Consumable", 8, "boxes", "2027-05-01", 10)
    )

    val sampleEquipment = listOf(
        EquipmentItem("eq1", "X-ray machine", "Radiology", "2026-10-01", "2027-01-01", "Working"),
        EquipmentItem("eq2", "CBC analyzer", "Laboratory", "2026-11-15", "2027-02-15", "Working"),
        EquipmentItem("eq3", "Ultrasound machine", "Radiology", "2026-09-20", "2026-12-20", "Needs service"),
        EquipmentItem("eq4", "ECG machine", "General Medicine", "2026-11-01", "2027-05-01", "Working"),
        EquipmentItem("eq5", "Dental chair unit", "Dental", "2026-08-10", "2027-02-10", "Working")
    )

    val sampleLeaveRequests = listOf(
        LeaveRequest("lv1", "Nurse A", 3, "Family visit", ApprovalStatus.PENDING),
        LeaveRequest("lv2", "Lab Technician A", 2, "Medical", ApprovalStatus.APPROVED),
        LeaveRequest("lv3", "Receptionist A", 5, "Annual leave", ApprovalStatus.PENDING)
    )

    val sampleRequisitions = listOf(
        Requisition("rq1", "Paracetamol 500mg", 200, "Pharmacy", ApprovalStatus.PENDING),
        Requisition("rq2", "CBC reagent kit", 2, "Laboratory", ApprovalStatus.APPROVED),
        Requisition("rq3", "Gloves (box)", 10, "Nursing", ApprovalStatus.PENDING)
    )

    /** Illustrative demo finance figures — NOT real clinic data. */
    val demoFinance = mapOf(
        "todayRevenueSar" to 12480,
        "todayPatients" to 86,
        "pendingRefunds" to 2,
        "insurancePendingSar" to 3420
    )

    /** The three open HIS questions (user decision 2026-12-12). */
    val hisOpenQuestions = listOf(
        "HIS name / vendor — which data-management system does the hospital run?",
        "API availability — does the system expose an API the app can sync with?",
        "Permission — owner + vendor permission to share patient data with the app?"
    )

    /** What will sync once HIS access is granted (shown on the status screen). */
    val hisWillSync = listOf(
        "Lab reports — published from the hospital computer system into the patient's app",
        "Registrations — new patients registered at reception appear in the app",
        "Old records — past reports and visits migrated where the system allows export",
        "Appointments & queue — bookings made at the desk sync to the app"
    )
}
