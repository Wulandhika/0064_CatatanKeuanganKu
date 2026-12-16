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
import android.net.Uri
import android.graphics.Bitmap
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.example.mytugasakhir.utils.LocalPhotoManager
import com.example.mytugasakhir.utils.ReportFileManager
import com.example.mytugasakhir.network.dto.SavingsGoalDto
import com.example.mytugasakhir.network.dto.BudgetDto
import com.example.mytugasakhir.network.dto.BillDto
import com.example.mytugasakhir.network.dto.ProfileDto
import com.example.mytugasakhir.viewmodel.SavingsGoalViewModel
import com.example.mytugasakhir.viewmodel.BudgetViewModel
import com.example.mytugasakhir.viewmodel.BillViewModel
import com.example.mytugasakhir.viewmodel.ProfileViewModel
import com.example.mytugasakhir.viewmodel.ReportViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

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

            LifecycleResumeEffect(activeUserId) {
                dashboardViewModel.refreshDashboard()
                onPauseOrDispose { }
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

        composable(DestinasiTargetTabungan.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: SavingsGoalViewModel = viewModel(viewModelStoreOwner = entry,
                key = "targettabungan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var deletedGoalId by remember(ownerId) { mutableStateOf<Long?>(null) }
            var photoVersion by remember(ownerId) { mutableIntStateOf(0) }

            LifecycleResumeEffect(ownerId) {
                photoVersion++
                vm.loadSavingsGoals(query = "")
                onPauseOrDispose { }
            }

            LaunchedEffect(state.isDeleteSuccess, state.isDeleting) {
                if (state.isDeleteSuccess && !state.isDeleting) {
                    deletedGoalId?.let { id ->
                        try { photoManager.deleteSavingsPhoto(ownerId, id) }
                        catch (e: CancellationException) { throw e }
                        catch (_: Exception) { }
                    }
                    deletedGoalId = null
                    vm.resetActionStatus()
                }
            }

            TargetTabunganScreen(
                goals = state.goals.mapNotNull { it.toOwnedGoal(ownerId) },
                isLoading = state.isLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                photoProvider = { id -> LocalPhotoPainter(ownerId, id to photoVersion) { photoManager.getSavingsPhoto(ownerId, id)?.let { photoManager.loadPhoto(it) } } },
                onBackClick = { if (!state.isDeleting) navigateBack() },
                onAddClick = { navigateTo(DestinasiTambahTargetTabungan.route) },
                onDetailClick = { navigateTo(DestinasiDetailTargetTabungan.createRoute(it)) },
                onEditClick = { navigateTo(DestinasiEditTargetTabungan.createRoute(it)) },
                onDeleteClick = { id -> if (!state.isDeleting) { deletedGoalId = id; vm.deleteSavingsGoal(id) } },
                onRetry = vm::refreshSavingsGoals
            )
        }

        composable(DestinasiTambahTargetTabungan.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: SavingsGoalViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tambahtargettabungan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var photoError by remember(ownerId) { mutableStateOf<String?>(null) }
            var photoBusy by remember(ownerId) { mutableStateOf(false) }
            var pending by remember(ownerId) { mutableStateOf<SavingsGoalFormData?>(null) }

            val savedId = state.selectedGoal?.toOwnedGoal(ownerId)?.id
            LaunchedEffect(state.isCreateSuccess, state.isSaving, savedId, route) {
                if (state.isCreateSuccess && !state.isSaving && savedId != null &&
                    navController.currentBackStackEntry == entry && container.sessionManager.session.value?.userId == ownerId) {
                    photoBusy = true
                    try {
                        pending?.let { form ->
                            if (form.photoUri != null) photoManager.saveSavingsPhoto(ownerId, savedId, Uri.parse(form.photoUri))
                            else if (form.removeExistingPhoto) photoManager.deleteSavingsPhoto(ownerId, savedId)
                        }
                        vm.resetActionStatus()
                        if (container.sessionManager.session.value?.userId == ownerId) navigateBack()
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) {
                        if (container.sessionManager.session.value?.userId == ownerId && navController.currentBackStackEntry == entry) {
                            android.widget.Toast.makeText(app, "Data tersimpan, tetapi foto gagal disimpan. Edit foto kembali.", android.widget.Toast.LENGTH_LONG).show()
                            vm.resetActionStatus()
                            navigateBack()
                        }
                    }
                    finally { photoBusy = false }
                }
            }

            TambahTargetTabunganScreen(
                isSaving = state.isSaving || photoBusy || (state.isCreateSuccess && photoError == null),
                backendReady = true,
                errorMessage = photoError ?: state.errorMessage,
                photoProvider = { uri -> LocalPhotoPainter(ownerId, uri) { photoManager.loadPhoto(Uri.parse(uri)) } },
                onBackClick = { if (!state.isSaving && !photoBusy) navigateBack() },
                onSaveClick = { form -> if (!state.isCreateSuccess) { pending = form; vm.createSavingsGoal(form.name, form.targetAmount, form.targetDate) } }
            )
        }

        composable(route = DestinasiDetailTargetTabungan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTargetTabungan.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val goalId = entry.arguments?.getLong(DestinasiDetailTargetTabungan.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: SavingsGoalViewModel = viewModel(viewModelStoreOwner = entry,
                key = "detailtargettabungan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var photoError by remember(ownerId) { mutableStateOf<String?>(null) }
            var photoBusy by remember(ownerId) { mutableStateOf(false) }

            var photoVersion by remember(ownerId) { mutableIntStateOf(0) }
            LifecycleResumeEffect(ownerId) {
                photoVersion++
                vm.loadSavingsGoalDetail(goalId)
                onPauseOrDispose { }
            }

            val goal = state.selectedGoal?.toOwnedGoal(ownerId)?.takeIf { it.id == goalId }
            val photo = LocalPhotoPainter(ownerId, goal?.id to photoVersion) {
                goal?.let { photoManager.getSavingsPhoto(ownerId, it.id) }?.let { photoManager.loadPhoto(it) }
            }

            LaunchedEffect(state.isDeleteSuccess, state.isDeleting, route) {
                if (state.isDeleteSuccess && !(state.isDeleting) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    try { photoManager.deleteSavingsPhoto(ownerId, goalId) }
                    catch (e: CancellationException) { throw e }
                    catch (_: Exception) { }
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            DetailTargetTabunganScreen(
                goal = goal,
                photo = photo,
                isLoading = state.isDetailLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isDeleting) navigateBack() },
                onEditClick = { navigateTo(DestinasiEditTargetTabungan.createRoute(it)) },
                onDeleteClick = vm::deleteSavingsGoal,
                onRetry = { vm.loadSavingsGoalDetail(goalId) }
            )
        }

        composable(route = DestinasiEditTargetTabungan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditTargetTabungan.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val goalId = entry.arguments?.getLong(DestinasiEditTargetTabungan.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: SavingsGoalViewModel = viewModel(viewModelStoreOwner = entry,
                key = "edittargettabungan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var photoError by remember(ownerId) { mutableStateOf<String?>(null) }
            var photoBusy by remember(ownerId) { mutableStateOf(false) }
            var pending by remember(ownerId) { mutableStateOf<SavingsGoalFormData?>(null) }

            LifecycleResumeEffect(ownerId) {
                if (vm.uiState.value.selectedGoal == null) vm.loadSavingsGoalDetail(goalId)
                onPauseOrDispose { }
            }

            val goal = state.selectedGoal?.toOwnedGoal(ownerId)?.takeIf { it.id == goalId }
            val photo = LocalPhotoPainter(ownerId, goal?.id) {
                goal?.let { photoManager.getSavingsPhoto(ownerId, it.id) }?.let { photoManager.loadPhoto(it) }
            }

            val savedId = state.selectedGoal?.toOwnedGoal(ownerId)?.id
            LaunchedEffect(state.isUpdateSuccess, state.isSaving, savedId, route) {
                if (state.isUpdateSuccess && !state.isSaving && savedId != null &&
                    navController.currentBackStackEntry == entry && container.sessionManager.session.value?.userId == ownerId) {
                    photoBusy = true
                    try {
                        pending?.let { form ->
                            if (form.photoUri != null) photoManager.saveSavingsPhoto(ownerId, savedId, Uri.parse(form.photoUri))
                            else if (form.removeExistingPhoto) photoManager.deleteSavingsPhoto(ownerId, savedId)
                        }
                        vm.resetActionStatus()
                        if (container.sessionManager.session.value?.userId == ownerId) navigateBack()
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) {
                        if (container.sessionManager.session.value?.userId == ownerId && navController.currentBackStackEntry == entry) {
                            android.widget.Toast.makeText(app, "Data tersimpan, tetapi foto gagal disimpan. Edit foto kembali.", android.widget.Toast.LENGTH_LONG).show()
                            vm.resetActionStatus()
                            navigateBack()
                        }
                    }
                    finally { photoBusy = false }
                }
            }

            EditTargetTabunganScreen(
                goal = goal,
                existingPhoto = photo,
                isLoading = state.isDetailLoading,
                isSaving = state.isSaving || photoBusy || (state.isUpdateSuccess && photoError == null),
                backendReady = true,
                errorMessage = photoError ?: state.errorMessage,
                photoProvider = { uri -> LocalPhotoPainter(ownerId, uri) { photoManager.loadPhoto(Uri.parse(uri)) } },
                onBackClick = { if (!state.isSaving && !photoBusy) navigateBack() },
                onUpdateClick = { id, form -> if (!state.isUpdateSuccess) { pending = form; vm.updateSavingsGoal(id, form.name, form.targetAmount, form.savedAmount, form.targetDate) } },
                onRetry = { vm.loadSavingsGoalDetail(goalId) }
            )
        }

        composable(DestinasiAnggaran.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: BudgetViewModel = viewModel(viewModelStoreOwner = entry,
                key = "anggaran-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                vm.refreshBudgets()
                onPauseOrDispose { }
            }

            AnggaranScreen(
                budgets = state.budgets.mapNotNull { it.toOwnedBudget(ownerId) },
                initialMonth = state.selectedMonth,
                initialYear = state.selectedYear,
                isLoading = state.isLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { navigateBack() },
                onAddClick = { month, year -> navigateTo(DestinasiTambahAnggaran.createRoute(month, year)) },
                onDetailClick = { navigateTo(DestinasiDetailAnggaran.createRoute(it)) },
                onEditClick = { navigateTo(DestinasiEditAnggaran.createRoute(it)) },
                onDeleteClick = vm::deleteBudget,
                onPeriodChanged = vm::changePeriod,
                onRetry = vm::refreshBudgets
            )
        }

        composable(route = DestinasiTambahAnggaran.routeWithArgs, arguments = listOf(
            navArgument(DestinasiTambahAnggaran.monthArg) { type = NavType.IntType },
            navArgument(DestinasiTambahAnggaran.yearArg) { type = NavType.IntType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val month = entry.arguments?.getInt(DestinasiTambahAnggaran.monthArg) ?: YearMonth.now().monthValue
            val year = entry.arguments?.getInt(DestinasiTambahAnggaran.yearArg) ?: YearMonth.now().year
            val vm: BudgetViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tambahanggaran-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val categoryVm: CategoryViewModel = viewModel(viewModelStoreOwner = entry,
                key = "budget-categories-$ownerId", factory = factory)
            val categoryState by categoryVm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                categoryVm.loadCategories(query = "", type = "expense")
                vm.loadBudgets(month = month, year = year)
                onPauseOrDispose { }
            }

            LaunchedEffect(state.isCreateSuccess, state.isSaving, route) {
                if (state.isCreateSuccess && !(state.isSaving) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            TambahAnggaranScreen(
                initialMonth = month,
                initialYear = year,
                categories = categoryState.categories.mapNotNull { it.toOwnedCategory(ownerId) }.filter { it.type == "expense" },
                budgets = state.budgets.mapNotNull { it.toOwnedBudget(ownerId) },
                isLoading = state.isLoading || state.isDetailLoading || categoryState.isLoading,
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage ?: categoryState.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onCategoryClick = { if (!state.isSaving) navigateTo(DestinasiKategori.route) },
                onRetry = { categoryVm.loadCategories(query = "", type = "expense"); vm.loadBudgets(month = month, year = year) },
                onSaveClick = { vm.createBudget(it.categoryId, it.limitAmount, it.month, it.year) }
            )
        }

        composable(route = DestinasiDetailAnggaran.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailAnggaran.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val budgetId = entry.arguments?.getLong(DestinasiDetailAnggaran.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: BudgetViewModel = viewModel(viewModelStoreOwner = entry,
                key = "detailanggaran-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                vm.loadBudgetDetail(budgetId)
                onPauseOrDispose { }
            }

            val budget = state.selectedBudget?.toOwnedBudget(ownerId)?.takeIf { it.id == budgetId }

            LaunchedEffect(state.isDeleteSuccess, state.isDeleting, route) {
                if (state.isDeleteSuccess && !(state.isDeleting) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            DetailAnggaranScreen(
                budget = budget,
                isLoading = state.isDetailLoading,
                isDeleting = state.isDeleting,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isDeleting) navigateBack() },
                onEditClick = { navigateTo(DestinasiEditAnggaran.createRoute(it)) },
                onDeleteClick = vm::deleteBudget,
                onRetry = { vm.loadBudgetDetail(budgetId) }
            )
        }

        composable(route = DestinasiEditAnggaran.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditAnggaran.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val budgetId = entry.arguments?.getLong(DestinasiEditAnggaran.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: BudgetViewModel = viewModel(viewModelStoreOwner = entry,
                key = "editanggaran-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val categoryVm: CategoryViewModel = viewModel(viewModelStoreOwner = entry,
                key = "budget-categories-$ownerId", factory = factory)
            val categoryState by categoryVm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                categoryVm.loadCategories(query = "", type = "expense")
                if (vm.uiState.value.selectedBudget == null) vm.loadBudgetDetail(budgetId)
                onPauseOrDispose { }
            }

            val budget = state.selectedBudget?.toOwnedBudget(ownerId)?.takeIf { it.id == budgetId }

            LaunchedEffect(budget?.month, budget?.year) {
                budget?.let { vm.loadBudgets(month = it.month, year = it.year) }
            }

            LaunchedEffect(state.isUpdateSuccess, state.isSaving, route) {
                if (state.isUpdateSuccess && !(state.isSaving) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            EditAnggaranScreen(
                budget = budget,
                categories = categoryState.categories.mapNotNull { it.toOwnedCategory(ownerId) }.filter { it.type == "expense" },
                budgets = state.budgets.mapNotNull { it.toOwnedBudget(ownerId) },
                isLoading = state.isLoading || state.isDetailLoading || categoryState.isLoading,
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage ?: categoryState.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onCategoryClick = { if (!state.isSaving) navigateTo(DestinasiKategori.route) },
                onRetry = { categoryVm.loadCategories(query = "", type = "expense"); vm.loadBudgetDetail(budgetId); vm.refreshBudgets() },
                onUpdateClick = { id, f -> vm.updateBudget(id, f.categoryId, f.limitAmount, f.month, f.year) }
            )
        }

        composable(DestinasiTagihan.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: BillViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tagihan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                vm.resetFilters()
                onPauseOrDispose { }
            }

            TagihanScreen(
                bills = state.bills.mapNotNull { it.toOwnedBill(ownerId) },
                isLoading = state.isLoading,
                isDeleting = state.isDeleting,
                isUpdatingStatus = state.isUpdatingStatus,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { navigateBack() },
                onAddClick = { navigateTo(DestinasiTambahTagihan.route) },
                onDetailClick = { navigateTo(DestinasiDetailTagihan.createRoute(it)) },
                onEditClick = { navigateTo(DestinasiEditTagihan.createRoute(it)) },
                onDeleteClick = vm::deleteBill,
                onStatusChange = vm::updateBillStatus,
                onRetry = vm::refreshBills
            )
        }

        composable(DestinasiTambahTagihan.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: BillViewModel = viewModel(viewModelStoreOwner = entry,
                key = "tambahtagihan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.isCreateSuccess, state.isSaving, route) {
                if (state.isCreateSuccess && !(state.isSaving) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            TambahTagihanScreen(
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onSaveClick = { vm.createBill(it.name, it.amount, it.dueDate, it.notes) }
            )
        }

        composable(route = DestinasiDetailTagihan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTagihan.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val billId = entry.arguments?.getLong(DestinasiDetailTagihan.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: BillViewModel = viewModel(viewModelStoreOwner = entry,
                key = "detailtagihan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                vm.loadBillDetail(billId)
                onPauseOrDispose { }
            }

            val bill = state.selectedBill?.toOwnedBill(ownerId)?.takeIf { it.id == billId }

            LaunchedEffect(state.isDeleteSuccess, state.isDeleting, route) {
                if (state.isDeleteSuccess && !(state.isDeleting) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            DetailTagihanScreen(
                bill = bill,
                isLoading = state.isDetailLoading,
                isDeleting = state.isDeleting,
                isUpdatingStatus = state.isUpdatingStatus,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isDeleting && !state.isUpdatingStatus) navigateBack() },
                onEditClick = { navigateTo(DestinasiEditTagihan.createRoute(it)) },
                onDeleteClick = vm::deleteBill,
                onStatusChange = vm::updateBillStatus,
                onRetry = { vm.loadBillDetail(billId) }
            )
        }

        composable(route = DestinasiEditTagihan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditTagihan.idArg) { type = NavType.LongType })) { entry ->
            val ownerId = session?.userId ?: return@composable
            val billId = entry.arguments?.getLong(DestinasiEditTagihan.idArg)?.takeIf { it > 0L } ?: return@composable
            val vm: BillViewModel = viewModel(viewModelStoreOwner = entry,
                key = "edittagihan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()

            LifecycleResumeEffect(ownerId) {
                vm.loadBillDetail(billId)
                onPauseOrDispose { }
            }

            val bill = state.selectedBill?.toOwnedBill(ownerId)?.takeIf { it.id == billId }

            LaunchedEffect(state.isUpdateSuccess, state.isSaving, route) {
                if (state.isUpdateSuccess && !(state.isSaving) && navController.currentBackStackEntry == entry &&
                    container.sessionManager.session.value?.userId == ownerId) {
                    vm.resetActionStatus()
                    navigateBack()
                }
            }

            EditTagihanScreen(
                bill = bill,
                isLoading = state.isDetailLoading,
                isSaving = state.isSaving,
                backendReady = true,
                errorMessage = state.errorMessage,
                onBackClick = { if (!state.isSaving) navigateBack() },
                onUpdateClick = { id, f -> vm.updateBill(id, f.name, f.amount, f.dueDate, f.status, f.notes) },
                onRetry = { vm.loadBillDetail(billId) }
            )
        }

        composable(DestinasiProfil.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: ProfileViewModel = viewModel(viewModelStoreOwner = entry,
                key = "profil-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var photoVersion by remember(ownerId) { mutableIntStateOf(0) }

            LifecycleResumeEffect(ownerId) {
                vm.refreshProfile()
                photoVersion++
                onPauseOrDispose { }
            }

            val profile = state.profile?.toOwnedProfile(ownerId)
            val photo = LocalPhotoPainter(ownerId, photoVersion) {
                photoManager.getProfilePhoto(ownerId)?.let { photoManager.loadPhoto(it) }
            }

            ProfilScreen(
                profile = profile,
                photo = photo,
                isLoading = state.isLoading,
                isLoggingOut = authState.isLoading,
                errorMessage = authState.errorMessage ?: state.errorMessage,
                onEditClick = { navigateTo(DestinasiEditProfil.route) },
                onLogoutClick = authViewModel::logout,
                onHomeClick = { navigateMain(DestinasiDashboard.route) },
                onTransactionsClick = { navigateMain(DestinasiTransaksi.route) },
                onPlanClick = { navigateMain(DestinasiRencana.route) },
                onRetry = vm::refreshProfile
            )
        }

        composable(DestinasiEditProfil.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: ProfileViewModel = viewModel(viewModelStoreOwner = entry,
                key = "editprofil-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val photoManager = remember(ownerId) { LocalPhotoManager(app) }
            var photoError by remember(ownerId) { mutableStateOf<String?>(null) }
            var photoBusy by remember(ownerId) { mutableStateOf(false) }
            var pending by remember(ownerId) { mutableStateOf<ProfileFormData?>(null) }

            LifecycleResumeEffect(ownerId) {
                if (vm.uiState.value.profile == null) vm.loadProfile()
                onPauseOrDispose { }
            }

            val profile = state.profile?.toOwnedProfile(ownerId)
            val photo = LocalPhotoPainter(ownerId, "profile") {
                photoManager.getProfilePhoto(ownerId)?.let { photoManager.loadPhoto(it) }
            }
            LaunchedEffect(state.isUpdateSuccess, state.isSaving, route) {
                if (state.isUpdateSuccess && !state.isSaving && profile != null &&
                    navController.currentBackStackEntry == entry && container.sessionManager.session.value?.userId == ownerId) {
                    photoBusy = true
                    try {
                        // Jangan menimpa token atau sesi akun lain.
                        val current = container.sessionManager.session.value
                        if (current?.userId == ownerId) {
                            container.sessionManager.updateProfile(current, profile.name, profile.email)
                        }
                        pending?.let { f ->
                            if (f.photoUri != null) photoManager.saveProfilePhoto(ownerId, Uri.parse(f.photoUri))
                            else if (f.removeExistingPhoto) photoManager.deleteProfilePhoto(ownerId)
                        }
                        vm.resetActionStatus()
                        if (container.sessionManager.session.value?.userId == ownerId) navigateBack()
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) {
                        if (container.sessionManager.session.value?.userId == ownerId && navController.currentBackStackEntry == entry) {
                            android.widget.Toast.makeText(app, "Profil tersimpan di server, tetapi penyimpanan lokal gagal. Edit profil kembali.", android.widget.Toast.LENGTH_LONG).show()
                            vm.resetActionStatus()
                            navigateBack()
                        }
                    }
                    finally { photoBusy = false }
                }
            }

            EditProfilScreen(
                profile = profile,
                existingPhoto = photo,
                isLoading = state.isLoading,
                isSaving = state.isSaving || photoBusy || (state.isUpdateSuccess && photoError == null),
                backendReady = true,
                errorMessage = photoError ?: state.errorMessage,
                photoProvider = { uri -> LocalPhotoPainter(ownerId, uri) { photoManager.loadPhoto(Uri.parse(uri)) } },
                onBackClick = { if (!state.isSaving && !photoBusy) navigateBack() },
                onSaveClick = { f -> if (!state.isUpdateSuccess) { pending = f; vm.updateProfile(f.name, f.email) } },
                onRetry = vm::refreshProfile
            )
        }

        composable(DestinasiLaporan.route) { entry ->
            val ownerId = session?.userId ?: return@composable
            val vm: ReportViewModel = viewModel(viewModelStoreOwner = entry,
                key = "laporan-$ownerId", factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val manager = remember(ownerId) { ReportFileManager(app) }
            val scope = rememberCoroutineScope()
            var localReport by remember(ownerId) { mutableStateOf<LocalReportUiData?>(null) }
            var exporting by remember(ownerId) { mutableStateOf(false) }
            var reading by remember(ownerId) { mutableStateOf(false) }
            var fileError by remember(ownerId) { mutableStateOf<String?>(null) }
            var fileSuccess by remember(ownerId) { mutableStateOf<String?>(null) }

            LifecycleResumeEffect(ownerId) {
                vm.refreshReport()
                onPauseOrDispose { }
            }

            LaporanScreen(
                report = if (state.isLoaded && state.ownerId == ownerId) ReportUiData(state.month, state.year, state.totalIncome, state.totalExpense, state.transactionCount) else null,
                localReport = localReport,
                initialMonth = state.month,
                initialYear = state.year,
                isLoading = state.isLoading,
                isExporting = exporting,
                isReading = reading,
                backendReady = true,
                errorMessage = fileError ?: state.errorMessage,
                successMessage = fileSuccess,
                onBackClick = { if (!exporting && !reading) navigateBack() },
                onPeriodChanged = { month, year -> fileError = null; fileSuccess = null; vm.changePeriod(month, year) },
                onExportFile = { uri, format, month, year ->
                    if (!exporting && !reading) {
                        val raw = vm.getTransactionsForExport(month, year)
                        val items = raw?.mapNotNull { it.toOwnedTransaction(ownerId) }
                        if (raw == null || items == null || items.size != raw.size || items.isEmpty() || container.sessionManager.session.value?.userId != ownerId) {
                            fileError = "Data laporan belum tersedia atau tidak valid. Muat ulang laporan."
                        } else {
                            exporting = true; fileError = null; fileSuccess = null
                            scope.launch {
                                try {
                                    if (container.sessionManager.session.value?.userId == ownerId) {
                                        manager.exportReport(uri, format, month, year, items)
                                        if (container.sessionManager.session.value?.userId == ownerId) fileSuccess = "Laporan berhasil disimpan."
                                    }
                                } catch (e: CancellationException) { throw e }
                                catch (_: Exception) { fileError = "Laporan gagal disimpan." }
                                finally { exporting = false }
                            }
                        }
                    }
                },
                onReadFile = { uri ->
                    if (!reading && !exporting) {
                        reading = true; fileError = null; fileSuccess = null; localReport = null
                        scope.launch {
                            try {
                                val result = manager.readReport(uri)
                                if (container.sessionManager.session.value?.userId == ownerId) localReport = result
                            } catch (e: CancellationException) { throw e }
                            catch (_: Exception) { fileError = "File laporan gagal dibaca." }
                            finally { reading = false }
                        }
                    }
                },
                onCloseReport = { localReport = null },
                onRetry = { fileError = null; fileSuccess = null; vm.refreshReport() }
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


@Composable
private fun LocalPhotoPainter(ownerId: Long, photoKey: Any?, load: suspend () -> Bitmap?): Painter? {
    // key membuang state gambar lama secara langsung ketika akun/ID berubah.
    return androidx.compose.runtime.key(ownerId, photoKey) {
        val bitmap by produceState<Bitmap?>(null, ownerId, photoKey) {
            value = try { load() } catch (e: CancellationException) { throw e }
            catch (_: Exception) { null }
        }
        remember(bitmap) { bitmap?.let { BitmapPainter(it.asImageBitmap()) } }
    }
}

private fun SavingsGoalDto.toOwnedGoal(ownerId: Long): SavingsGoalUiItem? {
    if (userId.toLongOrNull() != ownerId) return null
    val goalId = id.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val target = targetAmount.toBigDecimalOrNull()?.takeIf { it.signum() > 0 } ?: return null
    val saved = currentAmount.toBigDecimalOrNull()?.takeIf { it.signum() >= 0 } ?: return null
    return SavingsGoalUiItem(goalId, goalName, target, saved, targetDate)
}

private fun BudgetDto.toOwnedBudget(ownerId: Long): BudgetUiItem? {
    if (userId.toLongOrNull() != ownerId || month !in 1..12 || year !in 1900..9999) return null
    val budgetId = id.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val catId = categoryId.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val limit = limitAmount.toBigDecimalOrNull()?.takeIf { it.signum() > 0 } ?: return null
    val used = usedAmount.toBigDecimalOrNull()?.takeIf { it.signum() >= 0 } ?: return null
    return BudgetUiItem(budgetId, catId, categoryName, limit, used, month, year)
}

private fun BillDto.toOwnedBill(ownerId: Long): BillUiItem? {
    if (userId.toLongOrNull() != ownerId || status !in listOf("belum_lunas", "lunas")) return null
    val billId = id.toLongOrNull()?.takeIf { it > 0L } ?: return null
    val nominal = amount.toBigDecimalOrNull()?.takeIf { it.signum() > 0 } ?: return null
    return BillUiItem(billId, billName, nominal, dueDate, status, notes)
}

private fun ProfileDto.toOwnedProfile(ownerId: Long): ProfileUiData? {
    if (id.toLongOrNull() != ownerId) return null
    return ProfileUiData(ownerId, name, email)
}
