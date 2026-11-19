package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.SaluNavHost
import com.example.ui.theme.SaluLearnTheme
import com.example.viewmodel.SaluViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SaluViewModel = viewModel()
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            SaluLearnTheme(equippedThemeId = progress.equippedTheme) {
                SaluNavHost(viewModel = viewModel)
            }
        }
    }
}
