package com.morphic.studio

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.morphic.studio.ui.MorphicApp
import com.morphic.studio.ui.theme.MorphicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#0B0D12")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0B0D12"))
        )
        setContent {
            MorphicTheme {
                MorphicApp()
            }
        }
    }
}
