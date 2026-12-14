package com.kaua.jogodamemoria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kaua.jogodamemoria.core.navigation.MemoryGameNavHost
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JogoDaMemoriaTheme {
                MemoryGameNavHost()
            }
        }
    }
}