package com.example.ucp2pam_0122

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2pam_0122.ui.navigation.TernakKuNavGraph
import com.example.ucp2pam_0122.ui.theme.TernakKuTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()
        setContent {
            TernakKuTheme {
                TernakKuNavGraph(appContainer = appContainer)
            }
        }
    }
}
