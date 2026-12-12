package com.suncitypolyclinicsa.app

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.suncitypolyclinicsa.app.data.Role
import com.suncitypolyclinicsa.app.i18n.Language
import com.suncitypolyclinicsa.app.ui.AiDoctorFab
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.LoadingCards
import com.suncitypolyclinicsa.app.ui.SuncityTopBar
import com.suncitypolyclinicsa.app.ui.screens.AboutScreen
import com.suncitypolyclinicsa.app.ui.screens.AdminCommandCenterScreen
import com.suncitypolyclinicsa.app.ui.screens.AdminPanelScreen
import com.suncitypolyclinicsa.app.ui.screens.AdminScreen
import com.suncitypolyclinicsa.app.ui.screens.AssistantScreen
import com.suncitypolyclinicsa.app.ui.screens.AuthPhoneScreen
import com.suncitypolyclinicsa.app.ui.screens.BookingScreen
import com.suncitypolyclinicsa.app.ui.screens.BookingSuccessScreen
import com.suncitypolyclinicsa.app.ui.screens.ComparePackagesScreen
import com.suncitypolyclinicsa.app.ui.screens.DoctorProfileScreen
import com.suncitypolyclinicsa.app.ui.screens.DoctorsScreen
import com.suncitypolyclinicsa.app.ui.screens.EmergencyScreen
import com.suncitypolyclinicsa.app.ui.screens.HomeScreen
import com.suncitypolyclinicsa.app.ui.screens.HisIntegrationScreen
import com.suncitypolyclinicsa.app.ui.screens.MedicalsScreen
import com.suncitypolyclinicsa.app.ui.screens.MoreScreen
import com.suncitypolyclinicsa.app.ui.screens.MyBookingsScreen
import com.suncitypolyclinicsa.app.ui.screens.OtpScreen
import com.suncitypolyclinicsa.app.ui.screens.PackagesScreen
import com.suncitypolyclinicsa.app.ui.screens.PharmacyScreen
import com.suncitypolyclinicsa.app.ui.screens.ProfileScreen
import com.suncitypolyclinicsa.app.ui.screens.ReportDetailScreen
import com.suncitypolyclinicsa.app.ui.screens.ReportsScreen
import com.suncitypolyclinicsa.app.ui.screens.SampleCollectionScreen
import com.suncitypolyclinicsa.app.ui.screens.ScanPrescriptionScreen
import com.suncitypolyclinicsa.app.ui.screens.SettingsScreen
import com.suncitypolyclinicsa.app.ui.screens.StaffHomeScreen
import com.suncitypolyclinicsa.app.ui.screens.StaffLoginScreen
import com.suncitypolyclinicsa.app.ui.screens.VerifyScreen
import com.suncitypolyclinicsa.app.ui.screens.WalletScreen
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            SuncityTheme {
                // Arabic-first full RTL: the whole layout mirrors when Arabic is active.
                CompositionLocalProvider(
                    LocalLayoutDirection provides
                        if (vm.language == Language.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    if (!vm.booted) {
                        SplashScreen()
                    } else {
                        SuncityNav(vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.suncity_logo),
                contentDescription = "Suncity Polyclinic",
                modifier = Modifier.size(240.dp)
            )
            Spacer(Modifier.height(24.dp))
            LoadingCards()
        }
    }
}

private data class Tab(val route: String, val labelKey: String, val filled: androidx.compose.ui.graphics.vector.ImageVector, val outline: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
private fun SuncityNav(vm: AppViewModel) {
    val nav = rememberNavController()
    val start = when {
        vm.profile == null -> "auth_phone"
        vm.profile!!.role == Role.ADMIN || vm.profile!!.role == Role.SUPER_ADMIN -> "admin"
        vm.profile!!.role != Role.PATIENT -> "staff_home"
        !vm.profile!!.profileComplete -> "profile"
        else -> "home"
    }
    val tabs = listOf(
        Tab("home", "home", Icons.Filled.Home, Icons.Outlined.Home),
        Tab("doctors", "doctors", Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices),
        Tab("reports", "reports", Icons.Filled.Description, Icons.Outlined.Description),
        Tab("wallet", "wallet", Icons.Filled.Wallet, Icons.Outlined.Wallet),
        Tab("more", "more", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz)
    )
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route }

    // v2.1: floating AI Doctor button on top of the main patient screens.
    // Hidden on auth/OTP/profile/staff/admin, on the assistant screen
    // itself, and on emergency. FabPosition.End mirrors to the left side
    // in Arabic RTL automatically. The Scaffold places the FAB above the
    // bottom bar, so it never covers the sticky Confirm bar on booking.
    val hideFabRoutes = setOf(
        "auth_phone", "profile", "staff_login", "admin", "assistant", "emergency",
        "staff_home", "command_center", "his_integration"
    )
    val showFab = currentRoute != null &&
        currentRoute !in hideFabRoutes &&
        !currentRoute.startsWith("otp/") &&
        !currentRoute.startsWith("admin_panel/") &&
        !currentRoute.startsWith("booking_success/")

    Scaffold(
        floatingActionButton = {
            if (showFab) {
                AiDoctorFab(onClick = { nav.navigate("assistant") })
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { tab ->
                        val selected = backStack?.destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) tab.filled else tab.outline, contentDescription = vm.s(tab.labelKey)) },
                            label = { Text(vm.s(tab.labelKey)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SuncityBlue,
                                selectedTextColor = SuncityBlue,
                                indicatorColor = Color(0xFFDCEBFF)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = start,
            enterTransition = { slideInHorizontally { it } + fadeIn() },
            exitTransition = { slideOutHorizontally { -it } + fadeOut() },
            popEnterTransition = { slideInHorizontally { -it } + fadeIn() },
            popExitTransition = { slideOutHorizontally { it } + fadeOut() }
        ) {
            composable("auth_phone") { AuthPhoneScreen(vm, nav) }
            composable("otp/{phone}/{verificationId}") { entry ->
                OtpScreen(vm, nav,
                    entry.arguments?.getString("phone") ?: "",
                    entry.arguments?.getString("verificationId") ?: "")
            }
            composable("profile") { ProfileScreen(vm, nav) }
            composable("staff_login") { StaffLoginScreen(vm, nav) }
            composable("home") { HomeScreen(vm, nav, padding) }
            composable("doctors") { DoctorsScreen(vm, nav, padding) }
            // v2.1: BIG doctor profile — tap a doctor, then book in-person or video
            composable("doctor/{doctorId}") { entry ->
                DoctorProfileScreen(vm, nav, entry.arguments?.getString("doctorId") ?: "", padding)
            }
            composable("booking/{doctorId}") { entry ->
                BookingScreen(vm, nav, entry.arguments?.getString("doctorId") ?: "", padding)
            }
            // v2.1: booking with a consultation mode (in_person / video)
            composable("booking/{doctorId}/{mode}") { entry ->
                BookingScreen(
                    vm, nav,
                    entry.arguments?.getString("doctorId") ?: "",
                    padding,
                    entry.arguments?.getString("mode") ?: "in_person"
                )
            }
            composable("booking_success/{bookingId}") { entry ->
                BookingSuccessScreen(vm, nav, entry.arguments?.getString("bookingId") ?: "")
            }
            composable("my_bookings") { MyBookingsScreen(vm, nav, padding) }
            composable("reports") { ReportsScreen(vm, nav, padding) }
            composable("report_detail/{id}") { entry ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    // v2.3: title bar only — no in-app back button.
                    SuncityTopBar(vm.s("reports"))
                    ReportDetailScreen(vm, entry.arguments?.getString("id") ?: "", PaddingValues())
                }
            }
            composable("packages") { PackagesScreen(vm, nav, padding) }
            composable("compare_packages") { ComparePackagesScreen(vm, nav, padding) }
            composable("sample_collection") { SampleCollectionScreen(vm, nav, padding) }
            composable("pharmacy") { PharmacyScreen(vm, nav, padding) }
            // v2.2: prescription scan + QR verify (real camera, on-device).
            composable("scan_prescription") { ScanPrescriptionScreen(vm, nav, padding) }
            composable("verify") { VerifyScreen(vm, nav, padding) }
            composable("medicals") { MedicalsScreen(vm, nav, padding) }
            composable("wallet") { WalletScreen(vm, nav, padding) }
            composable("assistant") { AssistantScreen(vm, padding) }
            composable("emergency") { EmergencyScreen(vm, padding) }
            composable("more") { MoreScreen(vm, nav, padding) }
            composable("settings") {
                Column(Modifier.fillMaxSize().padding(padding)) {
                    // v2.3: title bar only — no in-app back button.
                    SuncityTopBar(vm.s("settings"))
                    SettingsScreen(vm, nav, PaddingValues())
                }
            }
            // v2.3: rich About Suncity screen (from the More tab and Settings).
            composable("about") { AboutScreen(vm, padding) }
            // Admin route: reachable ONLY via staff login with an admin role.
            // No patient screen links here; the bottom bar never shows it.
            composable("admin") { AdminScreen(vm, nav) }
            // v3.0: role dashboards (staff_home), admin command center with
            // its 8 panels, and the HIS Integration status screen.
            composable("staff_home") { StaffHomeScreen(vm, nav) }
            composable("command_center") { AdminCommandCenterScreen(vm, nav) }
            composable("admin_panel/{panel}") { entry ->
                AdminPanelScreen(vm, nav, entry.arguments?.getString("panel") ?: "users")
            }
            composable("his_integration") { HisIntegrationScreen(vm) }
        }

        // v2.3: the SYSTEM back button does the work — there is NO in-app
        // back button anywhere in the app. This handler is composed AFTER
        // the NavHost, so it wins over the NavController's own back callback.
        val context = LocalContext.current
        var lastBackPress by remember { mutableLongStateOf(0L) }
        val tabRoutes = tabs.map { it.route }.toSet()
        BackHandler(enabled = true) {
            when {
                // Scanner open on Verify: close the camera first, stay on screen.
                currentRoute == "verify" && vm.qrScannerOpen -> vm.qrScannerOpen = false
                // Auth flow: never strand the user, never exit from these.
                currentRoute == "profile" -> nav.navigate("auth_phone") {
                    popUpTo("profile") { inclusive = true }
                }
                currentRoute != null && currentRoute.startsWith("otp/") -> nav.popBackStack()
                currentRoute == "staff_login" -> nav.popBackStack()
                // Roots: double-press to exit, never on a single press.
                currentRoute == "home" || currentRoute == "admin" ||
                    currentRoute == "auth_phone" || currentRoute == "staff_home" ||
                    currentRoute == "command_center" || currentRoute == "his_integration" -> {
                    val now = System.currentTimeMillis()
                    if (now - lastBackPress < 2000) {
                        (context as? Activity)?.finish()
                    } else {
                        lastBackPress = now
                        Toast.makeText(context, vm.s("pressBackAgainToExit"), Toast.LENGTH_SHORT).show()
                    }
                }
                // A tab other than home: go back to the home tab.
                currentRoute != null && currentRoute in tabRoutes -> {
                    nav.navigate("home") {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                // Any other sub-screen: pop exactly one level.
                currentRoute != null -> nav.popBackStack()
            }
        }
    }
}
