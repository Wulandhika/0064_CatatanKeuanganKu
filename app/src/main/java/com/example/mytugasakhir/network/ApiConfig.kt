
package com.example.mytugasakhir.network

import com.example.mytugasakhir.BuildConfig

object ApiConfig {

    // Alamat backend lokal untuk Android Emulator.
    val BASE_URL: String
        get() {
            check(BuildConfig.DEBUG) {
                "Alamat HTTPS untuk versi release belum dikonfigurasi."
            }

            return "http://10.0.2.2:3000/"
        }

    // Batas waktu koneksi dalam detik.
    const val CONNECT_TIMEOUT = 15L

    const val READ_TIMEOUT = 30L

    const val WRITE_TIMEOUT = 30L

    // Jenis autentikasi JWT.
    const val TOKEN_TYPE = "Bearer"
}
