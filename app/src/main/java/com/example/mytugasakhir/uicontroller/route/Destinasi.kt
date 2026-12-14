package com.example.mytugasakhir.uicontroller.route

// Interface untuk seluruh destinasi navigasi

interface DestinasiNavigasi {
    val route: String
    val title: String
}

// ======================================================
// SPLASH DAN AUTENTIKASI
// ======================================================

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val title = "Splash Screen"
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Login"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val title = "Register"
}

// ======================================================
// HALAMAN UTAMA
// ======================================================

object DestinasiDashboard : DestinasiNavigasi {
    override val route = "dashboard"
    override val title = "Beranda"
}

object DestinasiRencana : DestinasiNavigasi {
    override val route = "rencana"
    override val title = "Rencana"
}

// ======================================================
// CRUDS TRANSAKSI
// ======================================================

object DestinasiTransaksi : DestinasiNavigasi {
    override val route = "transaksi"
    override val title = "Transaksi"
}

object DestinasiTambahTransaksi : DestinasiNavigasi {
    override val route = "tambah_transaksi"
    override val title = "Tambah Transaksi"
}

object DestinasiDetailTransaksi : DestinasiNavigasi {
    override val route = "detail_transaksi"
    override val title = "Detail Transaksi"

    const val idArg = "transactionId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

object DestinasiEditTransaksi : DestinasiNavigasi {
    override val route = "edit_transaksi"
    override val title = "Ubah Transaksi"

    const val idArg = "transactionId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

// ======================================================
// CRUDS KATEGORI
// ======================================================

object DestinasiKategori : DestinasiNavigasi {
    override val route = "kategori"
    override val title = "Kategori"
}

object DestinasiTambahKategori : DestinasiNavigasi {
    override val route = "tambah_kategori"
    override val title = "Tambah Kategori"
}

object DestinasiDetailKategori : DestinasiNavigasi {
    override val route = "detail_kategori"
    override val title = "Detail Kategori"

    const val idArg = "categoryId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

object DestinasiEditKategori : DestinasiNavigasi {
    override val route = "edit_kategori"
    override val title = "Ubah Kategori"

    const val idArg = "categoryId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

// ======================================================
// CRUDS TARGET TABUNGAN
// ======================================================

object DestinasiTargetTabungan : DestinasiNavigasi {
    override val route = "target_tabungan"
    override val title = "Target Tabungan"
}

object DestinasiTambahTargetTabungan : DestinasiNavigasi {
    override val route = "tambah_target_tabungan"
    override val title = "Tambah Target Tabungan"
}

object DestinasiDetailTargetTabungan : DestinasiNavigasi {
    override val route = "detail_target_tabungan"
    override val title = "Detail Target Tabungan"

    const val idArg = "goalId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

object DestinasiEditTargetTabungan : DestinasiNavigasi {
    override val route = "edit_target_tabungan"
    override val title = "Ubah Target Tabungan"

    const val idArg = "goalId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

// ======================================================
// CRUDS ANGGARAN BULANAN
// ======================================================

object DestinasiAnggaran : DestinasiNavigasi {
    override val route = "anggaran"
    override val title = "Anggaran Bulanan"
}

object DestinasiTambahAnggaran : DestinasiNavigasi {
    override val route = "tambah_anggaran"
    override val title = "Tambah Anggaran"

    const val monthArg = "month"
    const val yearArg = "year"

    val routeWithArgs = "$route/{$monthArg}/{$yearArg}"

    fun createRoute(month: Int, year: Int): String {
        return "$route/$month/$year"
    }
}

object DestinasiDetailAnggaran : DestinasiNavigasi {
    override val route = "detail_anggaran"
    override val title = "Detail Anggaran"

    const val idArg = "budgetId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

object DestinasiEditAnggaran : DestinasiNavigasi {
    override val route = "edit_anggaran"
    override val title = "Ubah Anggaran"

    const val idArg = "budgetId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

// ======================================================
// CRUDS TAGIHAN
// ======================================================

object DestinasiTagihan : DestinasiNavigasi {
    override val route = "tagihan"
    override val title = "Tagihan Saya"
}

object DestinasiTambahTagihan : DestinasiNavigasi {
    override val route = "tambah_tagihan"
    override val title = "Tambah Tagihan"
}

object DestinasiDetailTagihan : DestinasiNavigasi {
    override val route = "detail_tagihan"
    override val title = "Detail Tagihan"

    const val idArg = "billId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

object DestinasiEditTagihan : DestinasiNavigasi {
    override val route = "edit_tagihan"
    override val title = "Ubah Tagihan"

    const val idArg = "billId"

    val routeWithArgs = "$route/{$idArg}"

    fun createRoute(id: Long): String {
        return "$route/$id"
    }
}

// ======================================================
// PROFIL PENGGUNA
// ======================================================

object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val title = "Profil Saya"
}

object DestinasiEditProfil : DestinasiNavigasi {
    override val route = "edit_profil"
    override val title = "Edit Profil"
}

// ======================================================
// LAPORAN KEUANGAN
// ======================================================

object DestinasiLaporan : DestinasiNavigasi {
    override val route = "laporan"
    override val title = "Laporan Keuangan"
}
