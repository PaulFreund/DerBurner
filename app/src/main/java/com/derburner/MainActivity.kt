package com.derburner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.derburner.ui.DerBurnerApp
import com.derburner.ui.MainViewModel
import com.derburner.ui.MainViewModelFactory
import com.derburner.ui.theme.DerBurnerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels { MainViewModelFactory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DerBurnerTheme {
                DerBurnerApp(viewModel)
            }
        }
    }
}

