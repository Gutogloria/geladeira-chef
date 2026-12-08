package com.geladeirachef

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.geladeirachef.core.designsystem.theme.GeladeiraChefTheme
import com.geladeirachef.navigation.GeladeiraChefNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GeladeiraChefTheme {
                GeladeiraChefNavHost(navController = rememberNavController())
            }
        }
    }
}
