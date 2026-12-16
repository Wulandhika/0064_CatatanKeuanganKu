package com.example.mytugasakhir.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val STBackground = Color(0xFF070D19)
private val STNavy = Color(0xFF0B1E3D)
private val STCard = Color(0xFF12243D)
private val STBlue = Color(0xFF2563EB)
private val STCyan = Color(0xFF00BFFF)
private val STPurple = Color(0xFF8B5CF6)
private val STGreen = Color(0xFF10B981)
private val STRed = Color(0xFFEF4444)
private val STMuted = Color(0xFFA6B8D0)
private val STBorder = Color(0xFF344B69)

// ======================================================
// DATA TAMPILAN TARGET TABUNGAN
// ======================================================

data class SavingsGoalUiItem(
    val id: Long,
    val name: String,
    val targetAmount: BigDecimal,
    val savedAmount: BigDecimal = BigDecimal.ZERO,
    val targetDate: String? = null
) {

    val isCompleted: Boolean
        get() = targetAmount.signum() > 0 &&
                savedAmount >= targetAmount

    val remainingAmount: BigDecimal
        get() = targetAmount
            .subtract(savedAmount)
            .max(BigDecimal.ZERO)

    val progress: Float
        get() = if (targetAmount.signum() > 0) {

            savedAmount.divide(
                targetAmount,
                4,
                RoundingMode.DOWN
            ).toFloat().coerceIn(0f, 1f)

        } else {
            0f
        }

    val percentage: Int
        get() = (progress * 100).toInt()
            .coerceIn(0, 100)
}

// ======================================================
// FORMAT RUPIAH
// ======================================================

internal fun savingsRupiah(
    amount: BigDecimal
): String {

    val formatter = NumberFormat
        .getNumberInstance(Locale("id", "ID"))
        .apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }

    return "Rp ${formatter.format(amount)}"
}

// ======================================================
// HALAMAN TARGET TABUNGAN
// ======================================================

@Composable
fun TargetTabunganScreen(
    goals: List<SavingsGoalUiItem> = emptyList(),
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    photoProvider: @Composable (Long) -> Painter? = { null },
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onDetailClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("all")
    }

    var deleteGoal by remember {
        mutableStateOf<SavingsGoalUiItem?>(null)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }

    // ==================================================
    // PENCARIAN DAN FILTER
    // ==================================================

    val filteredGoals = remember(
        goals,
        searchQuery,
        selectedFilter
    ) {

        goals.filter { goal ->

            val matchesSearch = goal.name.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

            val matchesStatus = when (selectedFilter) {
                "active" -> !goal.isCompleted
                "completed" -> goal.isCompleted
                else -> true
            }

            matchesSearch && matchesStatus
        }
    }

    val totalSaved = remember(goals) {
        goals.fold(BigDecimal.ZERO) { total, goal ->
            total.add(goal.savedAmount)
        }
    }

    val totalTarget = remember(goals) {
        goals.fold(BigDecimal.ZERO) { total, goal ->
            total.add(goal.targetAmount)
        }
    }

    val totalProgress = if (totalTarget.signum() > 0) {

        totalSaved.divide(
            totalTarget,
            4,
            RoundingMode.DOWN
        ).toFloat().coerceIn(0f, 1f)

    } else {
        0f
    }

    // ==================================================
    // KONFIRMASI HAPUS
    // ==================================================

    deleteGoal?.let { goal ->

        AlertDialog(
            onDismissRequest = {
                deleteGoal = null
            },

            containerColor = STCard,

            title = {
                Text(
                    "Hapus Target Tabungan?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text =
                        "Target ${goal.name} beserta catatan " +
                                "progresnya akan dihapus. " +
                                "Penghapusan tidak mengubah saldo transaksi.",

                    color = STMuted
                )
            },

            confirmButton = {

                Button(
                    enabled = !isDeleting,

                    onClick = {

                        deleteGoal = null

                        if (!isDeleting) {

                            if (backendReady) {

                                localMessage = null

                                onDeleteClick(goal.id)

                            } else {

                                localMessage =
                                    "Server belum terhubung. " +
                                            "Target belum dapat dihapus."
                            }
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = STRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hapus")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        deleteGoal = null
                    }
                ) {
                    Text("Batal", color = STCyan)
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = STBackground,

        topBar = {

            CategoryPageHeader(
                title = "Target Tabungan",
                enabled = !isDeleting,
                onBackClick = onBackClick
            )
        },

        floatingActionButton = {

            if (!isLoading && !isDeleting) {

                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = STBlue,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        STCyan,
                                        STBlue,
                                        STPurple
                                    )
                                )
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        FinanceIcon(
                            type = "add",
                            color = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        when {

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = STCyan
                    )
                }
            }

            errorMessage != null && goals.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        "Gagal memuat target tabungan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        errorMessage,
                        color = STMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    PremiumGradientButton(
                        text = "Coba Lagi",
                        isLoading = false,
                        onClick = onRetry
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 12.dp,
                        bottom = 100.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    item {

                        SavingsSummaryCard(
                            totalSaved = totalSaved,
                            totalTarget = totalTarget,
                            progress = totalProgress,
                            completedCount = goals.count {
                                it.isCompleted
                            },
                            totalCount = goals.size
                        )
                    }

                    item {

                        OutlinedTextField(
                            value = searchQuery,

                            onValueChange = {
                                searchQuery = it
                            },

                            modifier = Modifier.fillMaxWidth(),

                            singleLine = true,

                            shape = RoundedCornerShape(13.dp),

                            placeholder = {

                                Text(
                                    "Cari target tabungan...",
                                    color = STMuted,
                                    fontSize = 13.sp
                                )
                            },

                            leadingIcon = {

                                FinanceIcon(
                                    type = "search",
                                    color = STCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            },

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = STCard,
                                unfocusedContainerColor = STCard,
                                focusedBorderColor = STCyan,
                                unfocusedBorderColor = STBorder,
                                cursorColor = STCyan
                            )
                        )
                    }

                    item {

                        SavingsFilterTabs(
                            selected = selectedFilter,

                            onSelected = {
                                selectedFilter = it
                            }
                        )
                    }

                    if (isDeleting) {

                        item {

                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = STCyan,
                                trackColor = STCard
                            )
                        }
                    }

                    val message = localMessage ?: errorMessage

                    if (message != null) {

                        item {

                            Text(
                                text = message,
                                color = Color(0xFFFF7474),
                                fontSize = 12.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        STRed.copy(alpha = 0.08f)
                                    )
                                    .padding(14.dp)
                            )
                        }
                    }

                    item {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                "Target Saya",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                "${filteredGoals.size} target",
                                color = STMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (filteredGoals.isEmpty()) {

                        item {

                            SavingsEmptyState(
                                isSearching =
                                    searchQuery.isNotBlank() ||
                                            selectedFilter != "all",

                                onAddClick = onAddClick
                            )
                        }
                    }

                    items(
                        items = filteredGoals,
                        key = { it.id }
                    ) { goal ->

                        SavingsGoalCard(
                            goal = goal,
                            photo = photoProvider(goal.id),
                            enabled = !isDeleting,

                            onDetailClick = {
                                onDetailClick(goal.id)
                            },

                            onEditClick = {
                                onEditClick(goal.id)
                            },

                            onDeleteClick = {
                                deleteGoal = goal
                            }
                        )
                    }
                }
            }
        }
    }
}

// ======================================================
// KARTU RINGKASAN TABUNGAN
// ======================================================

@Composable
private fun SavingsSummaryCard(
    totalSaved: BigDecimal,
    totalTarget: BigDecimal,
    progress: Float,
    completedCount: Int,
    totalCount: Int
) {

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        STNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                STCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(20.dp)
    ) {

        Text(
            "Total Tabungan Terkumpul",
            color = STMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            savingsRupiah(totalSaved),
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        SavingsProgressBar(progress)

        Spacer(Modifier.height(12.dp))

        Text(
            "Dari target ${savingsRupiah(totalTarget)}",
            color = STMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "$completedCount dari $totalCount target tercapai",
            color = STCyan,
            fontSize = 12.sp
        )
    }
}

// ======================================================
// PROGRESS BAR REUSABLE
// ======================================================

@Composable
internal fun SavingsProgressBar(
    progress: Float,
    completed: Boolean = false
) {

    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
            .background(STBorder)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        if (completed) {

                            listOf(
                                STGreen,
                                Color(0xFF34D399)
                            )

                        } else {

                            listOf(
                                STCyan,
                                STBlue,
                                STPurple
                            )
                        }
                    )
                )
        )
    }
}

// ======================================================
// FILTER STATUS TARGET
// ======================================================

@Composable
private fun SavingsFilterTabs(
    selected: String,
    onSelected: (String) -> Unit
) {

    val options = listOf(
        "all" to "Semua",
        "active" to "Aktif",
        "completed" to "Tercapai"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(STCard)
            .padding(3.dp)
    ) {

        options.forEach { (value, label) ->

            val active = selected == value

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (active) {

                                listOf(
                                    STBlue,
                                    STPurple
                                )

                            } else {

                                listOf(
                                    Color.Transparent,
                                    Color.Transparent
                                )
                            }
                        )
                    )
                    .clickable {
                        onSelected(value)
                    }
                    .padding(vertical = 12.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    label,
                    color = if (active) {
                        Color.White
                    } else {
                        STMuted
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ======================================================
// KARTU TARGET TABUNGAN
// ======================================================

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoalUiItem,
    photo: Painter?,
    enabled: Boolean,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val accent = if (goal.isCompleted) {
        STGreen
    } else {
        STCyan
    }

    val shape = RoundedCornerShape(17.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(STCard)
            .border(1.dp, STBorder, shape)
            .clickable(
                enabled = enabled,
                onClick = onDetailClick
            )
            .padding(15.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            SavingsGoalPhoto(
                photo = photo,
                modifier = Modifier.size(65.dp)
            )

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    goal.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    savingsRupiah(goal.savedAmount),
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Target: ${savingsRupiah(goal.targetAmount)}",
                    color = STMuted,
                    fontSize = 11.sp
                )
            }

            Box {

                IconButton(
                    enabled = enabled,

                    onClick = {
                        expanded = true
                    }
                ) {

                    Text(
                        "⋮",
                        color = STMuted,
                        fontSize = 25.sp
                    )
                }

                DropdownMenu(
                    expanded = expanded,

                    onDismissRequest = {
                        expanded = false
                    }
                ) {

                    DropdownMenuItem(
                        enabled = enabled,
                        text = {
                            Text("Lihat Detail")
                        },
                        onClick = {
                            expanded = false
                            onDetailClick()
                        }
                    )

                    DropdownMenuItem(
                        enabled = enabled,
                        text = {
                            Text("Ubah")
                        },
                        onClick = {
                            expanded = false
                            onEditClick()
                        }
                    )

                    DropdownMenuItem(
                        enabled = enabled,
                        text = {
                            Text("Hapus", color = STRed)
                        },
                        onClick = {
                            expanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier.weight(1f)
            ) {

                SavingsProgressBar(
                    progress = goal.progress,
                    completed = goal.isCompleted
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                "${goal.percentage}%",
                color = accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = if (goal.isCompleted) {
                    "Target tercapai"
                } else {
                    "Sedang berjalan"
                },

                color = accent,

                fontSize = 11.sp,

                fontWeight = FontWeight.Medium,

                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(accent.copy(alpha = 0.1f))
                    .padding(
                        horizontal = 9.dp,
                        vertical = 5.dp
                    )
            )

            Spacer(Modifier.width(10.dp))

            Text(
                "Sisa ${savingsRupiah(goal.remainingAmount)}",
                color = STMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ======================================================
// FOTO TARGET TABUNGAN REUSABLE
// ======================================================

@Composable
internal fun SavingsGoalPhoto(
    photo: Painter?,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        STNavy
                    )
                )
            ),

        contentAlignment = Alignment.Center
    ) {

        if (photo != null) {

            Image(
                painter = photo,
                contentDescription = "Foto target tabungan",
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

        } else {

            PlanMenuIcon(
                type = "target",
                color = STCyan,
                modifier = Modifier.fillMaxSize(0.55f)
            )
        }
    }
}

// ======================================================
// KONDISI DATA KOSONG
// ======================================================

@Composable
private fun SavingsEmptyState(
    isSearching: Boolean,
    onAddClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        SavingsGoalPhoto(
            photo = null,
            modifier = Modifier.size(85.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = if (isSearching) {
                "Target tidak ditemukan"
            } else {
                "Belum ada target tabungan"
            },
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isSearching) {
                "Coba gunakan pencarian atau filter lain."
            } else {
                "Mulai menabung untuk mewujudkan tujuan finansialmu."
            },
            color = STMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        if (!isSearching) {

            Spacer(Modifier.height(22.dp))

            PremiumGradientButton(
                text = "Buat Target Tabungan",
                isLoading = false,
                onClick = onAddClick
            )
        }
    }
}

// ======================================================
// PREVIEW TARGET TABUNGAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TargetTabunganPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = STBlue,
            background = STBackground,
            surface = STCard
        )
    ) {

        TargetTabunganScreen(
            goals = listOf(

                SavingsGoalUiItem(
                    id = 1,
                    name = "Laptop Baru",
                    targetAmount = BigDecimal("12000000"),
                    savedAmount = BigDecimal("6000000")
                ),

                SavingsGoalUiItem(
                    id = 2,
                    name = "Dana Liburan",
                    targetAmount = BigDecimal("8000000"),
                    savedAmount = BigDecimal("2500000")
                )
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Target Tabungan Kosong"
)
@Composable
private fun EmptySavingsPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = STBlue,
            background = STBackground,
            surface = STCard
        )
    ) {

        TargetTabunganScreen()
    }
}
