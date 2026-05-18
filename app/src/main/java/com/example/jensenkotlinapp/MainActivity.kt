package com.example.jensenkotlinapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppLog.i("MainActivity created")

        val app = application as JensenKotlinApp

        setContent {
            JensenKotlinAppTheme {
                AppNavHost(appContainer = app.container)
            }
        }
    }
}