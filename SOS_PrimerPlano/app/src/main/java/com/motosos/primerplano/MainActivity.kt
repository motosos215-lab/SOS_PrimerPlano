package com.motosos.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.motosos.driver.ui.designsystem.theme.MotoSOSTheme
import com.motosos.driver.ui.navigation.MotoSosNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotoSOSTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MotoSosNavHost(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
