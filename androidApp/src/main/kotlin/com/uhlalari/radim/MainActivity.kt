package com.uhlalari.radim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.uhlalari.radim.designsystem.theme.RadimTheme
import com.uhlalari.radim.navigation.RadimApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as RadimApplication).container
        setContent {
            RadimTheme {
                RadimApp(container)
            }
        }
    }
}
