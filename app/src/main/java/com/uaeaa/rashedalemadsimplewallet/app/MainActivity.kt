package com.uaeaa.rashedalemadsimplewallet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.uaeaa.rashedalemadsimplewallet.app.navigation.WalletNavHost
import com.uaeaa.rashedalemadsimplewallet.app.theme.WalletTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WalletApplication).container
        setContent {
            WalletTheme {
                WalletNavHost(container = container)
            }
        }
    }
}
