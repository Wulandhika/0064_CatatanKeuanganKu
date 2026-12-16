package com.example.mytugasakhir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mytugasakhir.ui.theme.CatatanKeuanganKuTheme
import com.example.mytugasakhir.uicontroller.NavigasiApp
import com.example.mytugasakhir.viewmodel.AuthViewModel
import com.example.mytugasakhir.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val app = application as CatatanKeuanganApplication
        val container = app.container

        setContent {

            val factory = remember(container) {
                ViewModelFactory(container)
            }

            val authViewModel: AuthViewModel = viewModel(
                factory = factory
            )

            CatatanKeuanganKuTheme {

                NavigasiApp(
                    modifier = Modifier
                )
            }
        }
    }
}
