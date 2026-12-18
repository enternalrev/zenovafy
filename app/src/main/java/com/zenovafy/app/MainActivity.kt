package com.zenovafy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zenovafy.app.ui.ZenovafyApp
import com.zenovafy.app.ui.theme.ZenovafyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZenovafyTheme {
                ZenovafyApp()
            }
        }
    }
}
