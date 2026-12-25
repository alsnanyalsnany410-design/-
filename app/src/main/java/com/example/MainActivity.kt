package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.SmartSolarRoot
import com.example.ui.state.CustomerViewModel
import com.example.ui.state.EngineerViewModel
import com.example.ui.state.MainViewModel
import com.example.ui.state.SellerViewModel
import com.example.ui.theme.SmartSolarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.WHITE,
                Color.WHITE,
            ),
        )

        val repository = (application as SmartSolarApp).container.repository

        setContent {
            val factory = remember(repository) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
                        modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
                        modelClass.isAssignableFrom(CustomerViewModel::class.java) -> CustomerViewModel(repository) as T
                        modelClass.isAssignableFrom(SellerViewModel::class.java) -> SellerViewModel(repository) as T
                        modelClass.isAssignableFrom(EngineerViewModel::class.java) -> EngineerViewModel(repository) as T
                        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                    }
                }
            }

            val mainVm: MainViewModel = viewModel(factory = factory)
            val customerVm: CustomerViewModel = viewModel(factory = factory)
            val sellerVm: SellerViewModel = viewModel(factory = factory)
            val engineerVm: EngineerViewModel = viewModel(factory = factory)

            val appSettings by mainVm.appSettings.collectAsStateWithLifecycle()

            SmartSolarTheme(serverTheme = appSettings?.theme) {
                SmartSolarRoot(
                    mainVm = mainVm,
                    customerVm = customerVm,
                    sellerVm = sellerVm,
                    engineerVm = engineerVm,
                )
            }
        }
    }
}
