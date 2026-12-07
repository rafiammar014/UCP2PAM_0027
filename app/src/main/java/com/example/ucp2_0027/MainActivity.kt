package com.example.ucp2_0027

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.ucp2_0027.ui.navigation.AppNavHost
import com.example.ucp2_0027.ui.theme.UCP2_0027Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2_0027Theme {
                AppNavHost(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
