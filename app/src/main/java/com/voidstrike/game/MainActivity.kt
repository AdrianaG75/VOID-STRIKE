package com.voidstrike.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.voidstrike.game.ui.VoidStrikeApp

private val VoidBlack = Color(0xFF08090B)
private val VoidYellow = Color(0xFFFFD21F)
private val VoidRed = Color(0xFFE53935)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = VoidYellow,
                    secondary = VoidRed,
                    background = VoidBlack,
                    surface = Color(0xFF111318),
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                VoidStrikeApp()
            }
        }
    }
}
