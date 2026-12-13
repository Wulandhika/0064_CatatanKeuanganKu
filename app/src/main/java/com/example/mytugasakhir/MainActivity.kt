package com.example.mytugasakhir

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.mytugasakhir.ui.theme.CatatanKeuanganKuTheme
import com.example.mytugasakhir.view.LoginScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CatatanKeuanganKuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LoginScreen(
                        onLogin = { _, _ ->
                            Toast.makeText(
                                this,
                                "Login belum terhubung ke API",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onRegisterClick = {
                            Toast.makeText(
                                this,
                                "Halaman Register belum dibuat",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }
    }
}