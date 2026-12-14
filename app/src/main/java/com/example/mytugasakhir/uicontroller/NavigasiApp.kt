package com.example.mytugasakhir.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mytugasakhir.uicontroller.route.*
import com.example.mytugasakhir.view.*
import java.time.YearMonth

// ======================================================
// NAVIGASI UTAMA CATATANKEUANGANKU
// ======================================================

@Composable
fun NavigasiApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {

    // ==================================================
    // FUNGSI NAVIGASI
    // ==================================================

    fun navigateTo(route: String) {

        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateBack() {
        navController.popBackStack()
    }

    fun navigateMain(route: String) {

        navController.navigate(route) {

            popUpTo(DestinasiDashboard.route) {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    fun navigateToLogin() {

        navController.navigate(DestinasiLogin.route) {

            popUpTo(navController.graph.id) {
                inclusive = true
            }

            launchSingleTop = true
        }
    }

    // ==================================================
    // NAVHOST
    // ==================================================

    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route,
        modifier = modifier
    ) {

        // ==============================================
        // SPLASH SCREEN
        // ==============================================

        composable(DestinasiSplash.route) {

            SplashScreen(
                isSessionChecking = false,

                onSplashFinished = {

                    navController.navigate(
                        DestinasiLogin.route
                    ) {

                        popUpTo(DestinasiSplash.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // ==============================================
        // LOGIN
        // ==============================================

        composable(DestinasiLogin.route) {

            LoginScreen(
                backendReady = false,

                onLogin = { _, _ ->

                    // Login akan dihubungkan
                    // dengan AuthViewModel.
                },

                onRegisterClick = {

                    navigateTo(
                        DestinasiRegister.route
                    )
                }
            )
        }

        // ==============================================
        // REGISTER
        // ==============================================

        composable(DestinasiRegister.route) {

            RegisterScreen(
                backendReady = false,

                onRegister = { _, _, _ ->

                    // Register akan dihubungkan
                    // dengan AuthViewModel.
                },

                onLoginClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DASHBOARD
        // ==============================================

        composable(DestinasiDashboard.route) {

            DashboardScreen(
                onHomeClick = {},

                onTransactionsClick = {

                    navigateMain(
                        DestinasiTransaksi.route
                    )
                },

                onPlanClick = {

                    navigateMain(
                        DestinasiRencana.route
                    )
                },

                onProfileClick = {

                    navigateMain(
                        DestinasiProfil.route
                    )
                },

                onBudgetClick = {

                    navigateTo(
                        DestinasiAnggaran.route
                    )
                },

                onSavingsClick = {

                    navigateTo(
                        DestinasiTargetTabungan.route
                    )
                },

                onBillsClick = {

                    navigateTo(
                        DestinasiTagihan.route
                    )
                }
            )
        }

        // ==============================================
        // RENCANA KEUANGAN
        // ==============================================

        composable(DestinasiRencana.route) {

            RencanaScreen(
                onSavingsClick = {

                    navigateTo(
                        DestinasiTargetTabungan.route
                    )
                },

                onBudgetClick = {

                    navigateTo(
                        DestinasiAnggaran.route
                    )
                },

                onBillsClick = {

                    navigateTo(
                        DestinasiTagihan.route
                    )
                },

                onCategoryClick = {

                    navigateTo(
                        DestinasiKategori.route
                    )
                },

                onReportClick = {

                    navigateTo(
                        DestinasiLaporan.route
                    )
                },

                onHomeClick = {

                    navigateMain(
                        DestinasiDashboard.route
                    )
                },

                onTransactionsClick = {

                    navigateMain(
                        DestinasiTransaksi.route
                    )
                },

                onProfileClick = {

                    navigateMain(
                        DestinasiProfil.route
                    )
                }
            )
        }

        // ==============================================
        // DAFTAR TRANSAKSI
        // ==============================================

        composable(DestinasiTransaksi.route) {

            TransaksiScreen(
                onAddClick = {

                    navigateTo(
                        DestinasiTambahTransaksi.route
                    )
                },

                onDetailClick = { id ->

                    navigateTo(
                        DestinasiDetailTransaksi
                            .createRoute(id)
                    )
                },

                onEditClick = { id ->

                    navigateTo(
                        DestinasiEditTransaksi
                            .createRoute(id)
                    )
                },

                onHomeClick = {

                    navigateMain(
                        DestinasiDashboard.route
                    )
                },

                onPlanClick = {

                    navigateMain(
                        DestinasiRencana.route
                    )
                },

                onProfileClick = {

                    navigateMain(
                        DestinasiProfil.route
                    )
                }
            )
        }

        // ==============================================
        // TAMBAH TRANSAKSI
        // ==============================================

        composable(DestinasiTambahTransaksi.route) {

            TambahTransaksiScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onCategoryClick = {

                    navigateTo(
                        DestinasiKategori.route
                    )
                }
            )
        }

        // ==============================================
        // DETAIL TRANSAKSI
        // ==============================================

        composable(
            route = DestinasiDetailTransaksi.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiDetailTransaksi.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) { backStackEntry ->

            val transactionId =
                backStackEntry.arguments?.getLong(
                    DestinasiDetailTransaksi.idArg
                ) ?: return@composable

            DetailTransaksiScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onEditClick = {

                    navigateTo(
                        DestinasiEditTransaksi
                            .createRoute(transactionId)
                    )
                }
            )
        }

        // ==============================================
        // EDIT TRANSAKSI
        // ==============================================

        composable(
            route = DestinasiEditTransaksi.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiEditTransaksi.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) {

            EditTransaksiScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onCategoryClick = {

                    navigateTo(
                        DestinasiKategori.route
                    )
                }
            )
        }

        // ==============================================
        // DAFTAR KATEGORI
        // ==============================================

        composable(DestinasiKategori.route) {

            KategoriScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onAddClick = {

                    navigateTo(
                        DestinasiTambahKategori.route
                    )
                },

                onDetailClick = { id ->

                    navigateTo(
                        DestinasiDetailKategori
                            .createRoute(id)
                    )
                },

                onEditClick = { id ->

                    navigateTo(
                        DestinasiEditKategori
                            .createRoute(id)
                    )
                }
            )
        }

        // ==============================================
        // TAMBAH KATEGORI
        // ==============================================

        composable(DestinasiTambahKategori.route) {

            TambahKategoriScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DETAIL KATEGORI
        // ==============================================

        composable(
            route = DestinasiDetailKategori.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiDetailKategori.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) { backStackEntry ->

            val categoryId =
                backStackEntry.arguments?.getLong(
                    DestinasiDetailKategori.idArg
                ) ?: return@composable

            DetailKategoriScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onEditClick = {

                    navigateTo(
                        DestinasiEditKategori
                            .createRoute(categoryId)
                    )
                }
            )
        }

        // ==============================================
        // EDIT KATEGORI
        // ==============================================

        composable(
            route = DestinasiEditKategori.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiEditKategori.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) {

            EditKategoriScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DAFTAR TARGET TABUNGAN
        // ==============================================

        composable(DestinasiTargetTabungan.route) {

            TargetTabunganScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onAddClick = {

                    navigateTo(
                        DestinasiTambahTargetTabungan.route
                    )
                },

                onDetailClick = { id ->

                    navigateTo(
                        DestinasiDetailTargetTabungan
                            .createRoute(id)
                    )
                },

                onEditClick = { id ->

                    navigateTo(
                        DestinasiEditTargetTabungan
                            .createRoute(id)
                    )
                }
            )
        }

        // ==============================================
        // TAMBAH TARGET TABUNGAN
        // ==============================================

        composable(DestinasiTambahTargetTabungan.route) {

            TambahTargetTabunganScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DETAIL TARGET TABUNGAN
        // ==============================================

        composable(
            route =
                DestinasiDetailTargetTabungan.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiDetailTargetTabungan.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) { backStackEntry ->

            val goalId =
                backStackEntry.arguments?.getLong(
                    DestinasiDetailTargetTabungan.idArg
                ) ?: return@composable

            DetailTargetTabunganScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onEditClick = {

                    navigateTo(
                        DestinasiEditTargetTabungan
                            .createRoute(goalId)
                    )
                }
            )
        }

        // ==============================================
        // EDIT TARGET TABUNGAN
        // ==============================================

        composable(
            route =
                DestinasiEditTargetTabungan.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiEditTargetTabungan.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) {

            EditTargetTabunganScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DAFTAR ANGGARAN
        // ==============================================

        composable(DestinasiAnggaran.route) {

            AnggaranScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onAddClick = { month, year ->

                    navigateTo(
                        DestinasiTambahAnggaran
                            .createRoute(month, year)
                    )
                },

                onDetailClick = { id ->

                    navigateTo(
                        DestinasiDetailAnggaran
                            .createRoute(id)
                    )
                },

                onEditClick = { id ->

                    navigateTo(
                        DestinasiEditAnggaran
                            .createRoute(id)
                    )
                }
            )
        }

        // ==============================================
        // TAMBAH ANGGARAN
        // ==============================================

        composable(
            route = DestinasiTambahAnggaran.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiTambahAnggaran.monthArg
                ) {
                    type = NavType.IntType
                },

                navArgument(
                    DestinasiTambahAnggaran.yearArg
                ) {
                    type = NavType.IntType
                }
            )

        ) { backStackEntry ->

            val currentPeriod = YearMonth.now()

            val month =
                backStackEntry.arguments?.getInt(
                    DestinasiTambahAnggaran.monthArg
                ) ?: currentPeriod.monthValue

            val year =
                backStackEntry.arguments?.getInt(
                    DestinasiTambahAnggaran.yearArg
                ) ?: currentPeriod.year

            TambahAnggaranScreen(
                initialMonth = month.coerceIn(1, 12),

                initialYear = year.coerceIn(1900, 9999),

                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onCategoryClick = {

                    navigateTo(
                        DestinasiKategori.route
                    )
                }
            )
        }

        // ==============================================
        // DETAIL ANGGARAN
        // ==============================================

        composable(
            route = DestinasiDetailAnggaran.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiDetailAnggaran.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) { backStackEntry ->

            val budgetId =
                backStackEntry.arguments?.getLong(
                    DestinasiDetailAnggaran.idArg
                ) ?: return@composable

            DetailAnggaranScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onEditClick = {

                    navigateTo(
                        DestinasiEditAnggaran
                            .createRoute(budgetId)
                    )
                }
            )
        }

        // ==============================================
        // EDIT ANGGARAN
        // ==============================================

        composable(
            route = DestinasiEditAnggaran.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiEditAnggaran.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) {

            EditAnggaranScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onCategoryClick = {

                    navigateTo(
                        DestinasiKategori.route
                    )
                }
            )
        }

        // ==============================================
        // DAFTAR TAGIHAN
        // ==============================================

        composable(DestinasiTagihan.route) {

            TagihanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onAddClick = {

                    navigateTo(
                        DestinasiTambahTagihan.route
                    )
                },

                onDetailClick = { id ->

                    navigateTo(
                        DestinasiDetailTagihan
                            .createRoute(id)
                    )
                },

                onEditClick = { id ->

                    navigateTo(
                        DestinasiEditTagihan
                            .createRoute(id)
                    )
                }
            )
        }

        // ==============================================
        // TAMBAH TAGIHAN
        // ==============================================

        composable(DestinasiTambahTagihan.route) {

            TambahTagihanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // DETAIL TAGIHAN
        // ==============================================

        composable(
            route = DestinasiDetailTagihan.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiDetailTagihan.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) { backStackEntry ->

            val billId =
                backStackEntry.arguments?.getLong(
                    DestinasiDetailTagihan.idArg
                ) ?: return@composable

            DetailTagihanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                },

                onEditClick = {

                    navigateTo(
                        DestinasiEditTagihan
                            .createRoute(billId)
                    )
                }
            )
        }

        // ==============================================
        // EDIT TAGIHAN
        // ==============================================

        composable(
            route = DestinasiEditTagihan.routeWithArgs,

            arguments = listOf(

                navArgument(
                    DestinasiEditTagihan.idArg
                ) {
                    type = NavType.LongType
                }
            )

        ) {

            EditTagihanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // PROFIL
        // ==============================================

        composable(DestinasiProfil.route) {

            ProfilScreen(
                onEditClick = {

                    navigateTo(
                        DestinasiEditProfil.route
                    )
                },

                onLogoutClick = {

                    // Logout sebenarnya akan dihubungkan
                    // dengan SessionManager dan AuthViewModel.
                    // Jangan dianggap sebagai pencabutan token.

                    navigateToLogin()
                },

                onHomeClick = {

                    navigateMain(
                        DestinasiDashboard.route
                    )
                },

                onTransactionsClick = {

                    navigateMain(
                        DestinasiTransaksi.route
                    )
                },

                onPlanClick = {

                    navigateMain(
                        DestinasiRencana.route
                    )
                }
            )
        }

        // ==============================================
        // EDIT PROFIL
        // ==============================================

        composable(DestinasiEditProfil.route) {

            EditProfilScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }

        // ==============================================
        // LAPORAN KEUANGAN
        // ==============================================

        composable(DestinasiLaporan.route) {

            LaporanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }
    }
}
