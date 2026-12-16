package com.example.mytugasakhir.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.mytugasakhir.network.dto.CategoryDto
import com.example.mytugasakhir.network.dto.TransactionDto
import com.example.mytugasakhir.viewmodel.TransactionViewModel
import com.example.mytugasakhir.viewmodel.CategoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mytugasakhir.CatatanKeuanganApplication
import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.viewmodel.AuthViewModel
import com.example.mytugasakhir.viewmodel.DashboardViewModel
import com.example.mytugasakhir.viewmodel.ViewModelFactory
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

    val app = LocalContext.current.applicationContext as CatatanKeuanganApplication
    val container = app.container
    val factory = remember(container) { ViewModelFactory(container) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val session by authViewModel.session.collectAsStateWithLifecycle()
    val userId = session?.userId

    // Verifikasi sesi lokal ke server sebelum membuka halaman pribadi.
    var verifiedUserId by remember(userId) { mutableStateOf<Long?>(null) }
    var verificationError by remember(userId) { mutableStateOf<String?>(null) }
    var retryCount by remember(userId) { mutableIntStateOf(0) }

    LaunchedEffect(userId, authState.isSessionChecking, retryCount) {
        verifiedUserId = null
        verificationError = null
        if (userId != null && !authState.isSessionChecking) {
            val result = container.profileRepository.getProfile()
            if (authViewModel.session.value?.userId != userId) return@LaunchedEffect
            when (result) {
                is ApiResult.Success -> {
                    if (result.data?.id?.toLongOrNull() == userId) {
                        verifiedUserId = userId
                    } else {
                        verificationError = "Identitas sesi tidak valid."
                    }
                }
                is ApiResult.Error -> verificationError = result.message
            }
        }
    }

    if (authState.isSessionChecking || (userId != null && verifiedUserId != userId)) {
        Surface(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (verificationError == null) {
                        CircularProgressIndicator()
                        Text("Memeriksa sesi pengguna...")
                    } else {
                        Text(verificationError.orEmpty())
                        Button(onClick = { retryCount++ }, enabled = !authState.isLoading) {
                            Text("Coba lagi")
                        }
                        TextButton(onClick = authViewModel::logout, enabled = !authState.isLoading) {
                            Text("Keluar dari akun")
                        }
                        authState.errorMessage?.let { Text(it) }
                    }
                }
            }
        }
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    fun replaceRoot(destination: String) {
        navController.navigate(destination) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Bersihkan back stack ketika login/logout atau sesi berakhir.
    LaunchedEffect(userId, route, authState.isRegisterSuccess) {
        if (route == null || route == DestinasiSplash.route) return@LaunchedEffect
        val publicRoute = route == DestinasiLogin.route || route == DestinasiRegister.route
        when {
            userId != null && publicRoute -> {
                authViewModel.resetAuthStatus()
                replaceRoot(DestinasiDashboard.route)
            }
            userId == null && !publicRoute -> {
                authViewModel.resetAuthStatus()
                replaceRoot(DestinasiLogin.route)
            }
            userId == null && route == DestinasiRegister.route && authState.isRegisterSuccess -> {
                authViewModel.resetAuthStatus()
                replaceRoot(DestinasiLogin.route)
            }
        }
    }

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
                isSessionChecking = authState.isSessionChecking,
                onSplashFinished = {
                    val destination = if (authViewModel.session.value != null) {
                        DestinasiDashboard.route
                    } else {
                        DestinasiLogin.route
                    }
                    replaceRoot(destination)
                }
            )
        }

        composable(DestinasiLogin.route) {
            if (session != null) return@composable
            LoginScreen(
                backendReady = true,
                isLoading = authState.isLoading,
                serverError = authState.errorMessage,
                onLogin = authViewModel::login,
                onRegisterClick = {
                    if (!authState.isLoading) {
                        authViewModel.resetAuthStatus()
                        navigateTo(DestinasiRegister.route)
                    }
                }
            )
        }

        composable(DestinasiRegister.route) {
            if (session != null) return@composable
            RegisterScreen(
                backendReady = true,
                isLoading = authState.isLoading,
                serverError = authState.errorMessage,
                onRegister = authViewModel::register,
                onLoginClick = {
                    if (!authState.isLoading) {
                        authViewModel.resetAuthStatus()
                        navigateBack()
                    }
                }
            )
        }

        // ==============================================
        // DASHBOARD
        // ==============================================

        composable(DestinasiDashboard.route) {
            val activeSession by container.sessionManager.session
                .collectAsStateWithLifecycle()
            val activeUserId = activeSession?.userId
                ?: return@composable

            val dashboardViewModel: DashboardViewModel =
                viewModel(factory = factory)
            val dashboardState by dashboardViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(activeUserId) {
                dashboardViewModel.refreshDashboard()
            }

            // Jangan tampilkan data milik akun lain.
            val dashboardDto = dashboardState.data?.takeIf {
                it.user.id.toLongOrNull() == activeUserId
            }

            val dashboardData = remember(dashboardDto) {
                dashboardDto?.let { dto ->
                    runCatching {
                        DashboardUiData(
                            userName = dto.user.name,
                            totalIncome = dto.summary.totalIncome.toBigDecimal(),
                            totalExpense = dto.summary.totalExpense.toBigDecimal(),
                            totalBudget = dto.budgets.totalBudget.toBigDecimal(),
                            usedBudget = dto.budgets.usedBudget.toBigDecimal(),
                            activeSavingsGoals = dto.savingsGoals.activeGoals,
                            unpaidBills = dto.bills.unpaidBills,
                            periodLabel = dto.period.label
                        )
                    }.getOrNull()
                }
            }

            val dashboardError = dashboardState.errorMessage
                ?: if (dashboardState.data != null && dashboardData == null) {
                    "Data dashboard tidak valid."
                } else null

            DashboardScreen(
                data = dashboardData,
                isLoading = dashboardState.isLoading ||
                        (dashboardData == null && dashboardError == null),
                errorMessage = dashboardError,
                onRetry = dashboardViewModel::refreshDashboard,
                onHomeClick = dashboardViewModel::refreshDashboard,
                onTransactionsClick = {
                    navigateMain(DestinasiTransaksi.route)
                },
                onPlanClick = {
                    navigateMain(DestinasiRencana.route)
                },
                onProfileClick = {
                    navigateMain(DestinasiProfil.route)
                },
                onBudgetClick = {
                    navigateTo(DestinasiAnggaran.route)
                },
                onSavingsClick = {
                    navigateTo(DestinasiTargetTabungan.route)
                },
                onBillsClick = {
                    navigateTo(DestinasiTagihan.route)
                }
            )
        }

        // ==============================================
        // RENCANA KEUANGAN
        // ==============================================

        composable(DestinasiRencana.route) {
            if (session == null) return@composable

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

        composable(DestinasiTransaksi.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: TransactionViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-list-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId) {
                vm.resetFilters()
                onPauseOrDispose { }
            }
            TransaksiScreen(
                transactions = state.transactions.mapNotNull { it.toOwnedTransaction(ownerId) },
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onRetry = { vm.refreshTransactions() },
                onAddClick = { navigateTo(DestinasiTambahTransaksi.route) },
                onDetailClick = { navigateTo(DestinasiDetailTransaksi.createRoute(it)) },
                onEditClick = { navigateTo(DestinasiEditTransaksi.createRoute(it)) },
                onDeleteClick = { vm.deleteTransaction(it) },
                onHomeClick = { navigateMain(DestinasiDashboard.route) },
                onPlanClick = { navigateMain(DestinasiRencana.route) },
                onProfileClick = { navigateMain(DestinasiProfil.route) }
            )
        }

        // TAMBAH TRANSAKSI
        composable(DestinasiTambahTransaksi.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: TransactionViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-create-$ownerId", factory = factory)
            val categoryVm: CategoryViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-create-categories-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val categoryState by categoryVm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId) {
                categoryVm.loadCategories(query = "", type = null)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isCreateSuccess, state.isSaving, route) {
                if (state.isCreateSuccess && !state.isSaving &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            TambahTransaksiScreen(
                categories = categoryState.categories.mapNotNull { it.toTransactionOption(ownerId) },
                isLoading = categoryState.isLoading,
                isSaving = state.isSaving,
                errorMessage = state.errorMessage ?: categoryState.errorMessage,
                backendReady = true,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onSaveClick = { vm.createTransaction(it.categoryId, it.amount, it.date, it.description) },
                onCategoryClick = { if (!state.isSaving) navigateTo(DestinasiKategori.route) },
                onRetry = { categoryVm.loadCategories(query = "", type = null) }
            )
        }

        // DETAIL TRANSAKSI
        composable(
            route = DestinasiDetailTransaksi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTransaksi.idArg) { type = NavType.LongType })
        ) { entry ->
            val ownerId = session?.userId ?: return@composable
            val transactionId = entry.arguments?.getLong(DestinasiDetailTransaksi.idArg)
                ?: return@composable
            val vm: TransactionViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-detail-$ownerId-$transactionId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId, transactionId) {
                vm.loadTransactionDetail(transactionId)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isDeleteSuccess, state.isDeleting, route) {
                if (state.isDeleteSuccess && !state.isDeleting &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            DetailTransaksiScreen(
                transaction = state.selectedTransaction?.toOwnedTransaction(ownerId)?.takeIf { it.id == transactionId },
                isLoading = state.isDetailLoading,
                isDeleting = state.isDeleting,
                errorMessage = state.errorMessage,
                backendReady = true,
                onBackClick = { if (!state.isDeleting) navigateBack() },
                onEditClick = { navigateTo(DestinasiEditTransaksi.createRoute(transactionId)) },
                onDeleteClick = { vm.deleteTransaction(transactionId) },
                onRetry = { vm.loadTransactionDetail(transactionId) }
            )
        }

        // EDIT TRANSAKSI
        composable(
            route = DestinasiEditTransaksi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditTransaksi.idArg) { type = NavType.LongType })
        ) { entry ->
            val ownerId = session?.userId ?: return@composable
            val transactionId = entry.arguments?.getLong(DestinasiEditTransaksi.idArg)
                ?: return@composable
            val vm: TransactionViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-edit-$ownerId-$transactionId", factory = factory)
            val categoryVm: CategoryViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tx-edit-categories-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val categoryState by categoryVm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId, transactionId) {
                categoryVm.loadCategories(query = "", type = null)
                if (vm.uiState.value.selectedTransaction == null) vm.loadTransactionDetail(transactionId)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isUpdateSuccess, state.isSaving, route) {
                if (state.isUpdateSuccess && !state.isSaving &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            EditTransaksiScreen(
                transaction = state.selectedTransaction?.toOwnedTransaction(ownerId)?.takeIf { it.id == transactionId },
                categories = categoryState.categories.mapNotNull { it.toTransactionOption(ownerId) },
                isLoading = state.isDetailLoading || categoryState.isLoading,
                isSaving = state.isSaving,
                errorMessage = state.errorMessage ?: categoryState.errorMessage,
                backendReady = true,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onUpdateClick = { id, form -> vm.updateTransaction(id, form.categoryId, form.amount, form.date, form.description) },
                onCategoryClick = { if (!state.isSaving) navigateTo(DestinasiKategori.route) },
                onRetry = {
                    categoryVm.loadCategories(query = "", type = null)
                    vm.loadTransactionDetail(transactionId)
                }
            )
        }

        // DAFTAR KATEGORI
        composable(DestinasiKategori.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: CategoryViewModel = viewModel(
                viewModelStoreOwner = entry,
                key = "category-list-$ownerId", factory = factory
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId) {
                vm.loadCategories(query = "", type = null)
                onPauseOrDispose { }
            }
            KategoriScreen(
                categories = state.categories.mapNotNull { it.toOwnedCategory(ownerId) },
                isLoading = state.isLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { navigateBack() },
                onAddClick = { navigateTo(DestinasiTambahKategori.route) },
                onDetailClick = { navigateTo(DestinasiDetailKategori.createRoute(it)) },
                onEditClick = { navigateTo(DestinasiEditKategori.createRoute(it)) },
                onDeleteClick = { vm.deleteCategory(it) },
                onRetry = { vm.refreshCategories() }
            )
        }

        // TAMBAH KATEGORI
        composable(DestinasiTambahKategori.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: CategoryViewModel = viewModel(
                viewModelStoreOwner = entry,
                key = "category-create-$ownerId", factory = factory
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId) {
                vm.loadCategories(query = "", type = null)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isCreateSuccess, state.isSaving, route) {
                if (state.isCreateSuccess && !state.isSaving &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            TambahKategoriScreen(
                categories = state.categories.mapNotNull { it.toOwnedCategory(ownerId) },
                isLoading = state.isLoading,
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onSaveClick = { vm.createCategory(it.name, it.type) }
            )
        }

        // DETAIL KATEGORI
        composable(
            route = DestinasiDetailKategori.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKategori.idArg) {
                type = NavType.LongType
            })
        ) { entry ->
            val ownerId = session?.userId ?: return@composable
            val categoryId = entry.arguments?.getLong(DestinasiDetailKategori.idArg)
                ?: return@composable
            val vm: CategoryViewModel = viewModel(
                viewModelStoreOwner = entry,
                key = "category-detail-$ownerId-$categoryId", factory = factory
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId, categoryId) {
                vm.loadCategoryDetail(categoryId)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isDeleteSuccess, state.isDeleting, route) {
                if (state.isDeleteSuccess && !state.isDeleting &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            val category = state.selectedCategory?.toOwnedCategory(ownerId)
                ?.takeIf { it.id == categoryId }
            DetailKategoriScreen(
                category = category,
                isLoading = state.isDetailLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isDeleting) navigateBack() },
                onEditClick = { navigateTo(DestinasiEditKategori.createRoute(it)) },
                onDeleteClick = { vm.deleteCategory(it) },
                onRetry = { vm.loadCategoryDetail(categoryId) }
            )
        }

        // EDIT KATEGORI
        composable(
            route = DestinasiEditKategori.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditKategori.idArg) {
                type = NavType.LongType
            })
        ) { entry ->
            val ownerId = session?.userId ?: return@composable
            val categoryId = entry.arguments?.getLong(DestinasiEditKategori.idArg)
                ?: return@composable
            val vm: CategoryViewModel = viewModel(
                viewModelStoreOwner = entry,
                key = "category-edit-$ownerId-$categoryId", factory = factory
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifecycleResumeEffect(ownerId, categoryId) {
                vm.loadCategories(query = "", type = null)
                vm.loadCategoryDetail(categoryId)
                onPauseOrDispose { }
            }
            LaunchedEffect(state.isUpdateSuccess, state.isSaving, route) {
                if (state.isUpdateSuccess && !state.isSaving &&
                    navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }
            val category = state.selectedCategory?.toOwnedCategory(ownerId)
                ?.takeIf { it.id == categoryId }
            EditKategoriScreen(
                category = category,
                categories = state.categories.mapNotNull { it.toOwnedCategory(ownerId) },
                isLoading = state.isLoading || state.isDetailLoading,
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onUpdateClick = { id, form -> vm.updateCategory(id, form.name, form.type) },
                onRetry = {
                    vm.loadCategories(query = "", type = null)
                    vm.loadCategoryDetail(categoryId)
                }
            )
        }

        // ==============================================
        // DAFTAR TARGET TABUNGAN
        // ==============================================

        composable(DestinasiTargetTabungan.route) {
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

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
            if (session == null) return@composable

            ProfilScreen(
                onEditClick = {

                    navigateTo(
                        DestinasiEditProfil.route
                    )
                },

                isLoggingOut = authState.isLoading,
                errorMessage = authState.errorMessage,
                onLogoutClick = authViewModel::logout,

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
            if (session == null) return@composable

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
            if (session == null) return@composable

            LaporanScreen(
                backendReady = false,

                onBackClick = {
                    navigateBack()
                }
            )
        }
    }
}


// Hanya petakan kategori milik akun yang sedang aktif.
private fun CategoryDto.toOwnedCategory(ownerId: Long): CategoryUiItem? {
    if (userId.toLongOrNull() != ownerId) return null
    val categoryId = id.toLongOrNull()?.takeIf { it > 0L } ?: return null
    if (type != "income" && type != "expense") return null
    return CategoryUiItem(
        id = categoryId,
        name = name,
        type = type,
        isUsed = isUsed
    )
}

private fun CategoryDto.toTransactionOption(ownerId: Long): TransactionCategoryOption? {
    val category = toOwnedCategory(ownerId) ?: return null
    return TransactionCategoryOption(category.id, category.name, category.type)
}

private fun TransactionDto.toOwnedTransaction(ownerId: Long): TransactionUiItem? {
    if (userId.toLongOrNull() != ownerId) return null
    val txId = id.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val catId = categoryId.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val nominal = amount.toBigDecimalOrNull()?.takeIf { it.signum() > 0 } ?: return null
    if (type !in listOf("income", "expense")) return null
    return TransactionUiItem(txId, catId, categoryName, type, nominal,
        transactionDate, description.orEmpty())
}
