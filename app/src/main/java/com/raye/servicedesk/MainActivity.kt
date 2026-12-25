package com.raye.servicedesk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raye.servicedesk.ui.screen.ServiceDeskScreen
import com.raye.servicedesk.ui.theme.ServiceDeskTheme
import com.raye.servicedesk.ui.viewmodel.ServiceDeskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ServiceDeskApp).container

        setContent {
            val viewModel: ServiceDeskViewModel = viewModel(
                factory = ServiceDeskViewModel.Factory(container)
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            ServiceDeskTheme(
                themePreset = state.preferences.themePreset,
                themeMode = state.preferences.themeMode,
                useExpressiveMotion = state.preferences.useExpressiveMotion
            ) {
                ServiceDeskScreen(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}
