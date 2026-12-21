package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.local.NenzRepository
import com.example.ui.NenzApp
import com.example.ui.NenzViewModel
import com.example.ui.theme.NenzTacticalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val db = AppDatabase.getInstance(applicationContext)
        val repository = NenzRepository(db.cartDao(), db.orderDao())
        val viewModel = ViewModelProvider(
            this,
            NenzViewModel.Factory(repository),
        )[NenzViewModel::class.java]

        setContent {
            NenzTacticalTheme {
                NenzApp(viewModel = viewModel)
            }
        }
    }
}
