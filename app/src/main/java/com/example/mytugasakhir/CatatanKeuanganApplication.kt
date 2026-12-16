
package com.example.mytugasakhir

import android.app.Application
import com.example.mytugasakhir.di.AppContainer

class CatatanKeuanganApplication : Application() {

    // Menyediakan satu container untuk seluruh aplikasi.
    lateinit var container: AppContainer
        private set

    override fun onCreate() {

        super.onCreate()

        container = AppContainer(this)
    }
}
