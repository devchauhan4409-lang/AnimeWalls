package com.animewalls.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.animewalls.app.ui.AnimeWallsRoot
import com.animewalls.app.ui.theme.AnimeWallsTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = (application as AnimeWallsApp).container

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            AnimeWallsTheme {
                AnimeWallsRoot(
                    container = container,
                    widthSizeClass = windowSizeClass.widthSizeClass
                )
            }
        }
    }
}
