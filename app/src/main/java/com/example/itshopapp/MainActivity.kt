package com.example.itshopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.itshopapp.ui.HomeScreen
import com.example.itshopapp.ui.theme.ITShopAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ITShopAppTheme {
                HomeScreen()
            }
        }
    }
}