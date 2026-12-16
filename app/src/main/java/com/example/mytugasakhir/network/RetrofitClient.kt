
package com.example.mytugasakhir.network

import com.example.mytugasakhir.network.service.AuthApiService
import com.example.mytugasakhir.network.service.CategoryApiService
import com.example.mytugasakhir.network.service.TransactionApiService
import com.example.mytugasakhir.network.service.SavingsGoalApiService
import com.example.mytugasakhir.network.service.BudgetApiService
import com.example.mytugasakhir.network.service.BillApiService
import com.example.mytugasakhir.network.service.DashboardApiService
import com.example.mytugasakhir.network.service.ProfileApiService

import com.google.gson.Gson
import com.google.gson.GsonBuilder

import okhttp3.OkHttpClient

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ============================================
    // KONFIGURASI JSON
    // ============================================

    val gson: Gson by lazy {
        GsonBuilder()
            .create()
    }

    // ============================================
    // KONFIGURASI OKHTTP
    // ============================================

    private val okHttpClient: OkHttpClient by lazy {

        OkHttpClient.Builder()

            .connectTimeout(
                ApiConfig.CONNECT_TIMEOUT,
                TimeUnit.SECONDS
            )

            .readTimeout(
                ApiConfig.READ_TIMEOUT,
                TimeUnit.SECONDS
            )

            .writeTimeout(
                ApiConfig.WRITE_TIMEOUT,
                TimeUnit.SECONDS
            )

            // Mencegah pengiriman ulang request otomatis.
            .retryOnConnectionFailure(false)

            // Mencegah pengalihan request ke alamat lain.
            .followRedirects(false)
            .followSslRedirects(false)

            // Tidak mencatat password, token,
            // maupun data keuangan pengguna.

            .build()
    }

    // ============================================
    // KONFIGURASI RETROFIT
    // ============================================

    private val retrofit: Retrofit by lazy {

        Retrofit.Builder()

            .baseUrl(ApiConfig.BASE_URL)

            .client(okHttpClient)

            .addConverterFactory(
                GsonConverterFactory.create(gson)
            )

            .build()
    }

    // ============================================
    // AUTENTIKASI
    // ============================================

    val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    // ============================================
    // KATEGORI
    // ============================================

    val categoryApiService: CategoryApiService by lazy {
        retrofit.create(CategoryApiService::class.java)
    }

    // ============================================
    // TRANSAKSI
    // ============================================

    val transactionApiService: TransactionApiService by lazy {
        retrofit.create(TransactionApiService::class.java)
    }

    // ============================================
    // TARGET TABUNGAN
    // ============================================

    val savingsGoalApiService: SavingsGoalApiService by lazy {
        retrofit.create(SavingsGoalApiService::class.java)
    }

    // ============================================
    // ANGGARAN BULANAN
    // ============================================

    val budgetApiService: BudgetApiService by lazy {
        retrofit.create(BudgetApiService::class.java)
    }

    // ============================================
    // TAGIHAN
    // ============================================

    val billApiService: BillApiService by lazy {
        retrofit.create(BillApiService::class.java)
    }

    // ============================================
    // DASHBOARD
    // ============================================

    val dashboardApiService: DashboardApiService by lazy {
        retrofit.create(DashboardApiService::class.java)
    }

    // ============================================
    // PROFIL PENGGUNA
    // ============================================

    val profileApiService: ProfileApiService by lazy {
        retrofit.create(ProfileApiService::class.java)
    }
}
