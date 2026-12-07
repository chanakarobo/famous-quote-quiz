package com.flatrock.famousquotequiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.flatrock.famousquotequiz.debug.DebugOverlay
import com.flatrock.famousquotequiz.ui.navigation.AppNavHost
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamousQuoteQuizTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavHost()
                        // added debug-overlay as assessment requirement
                        DebugOverlay()
                    }
                }
            }
        }
    }
}
