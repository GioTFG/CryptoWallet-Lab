/**
 * @author Giovanni Ancora
 * @matricola 391457
 * Data assegnazione: 03/12/2026
 * Data consegna: 14/12/2026
 */

package com.example.cryptowallet_lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CryptoWalletLabTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CryptoWalletApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CryptoWalletApp(
    modifier: Modifier = Modifier,
) {
    Box {
        LoginScreen(
            modifier = Modifier.align(Alignment.Center).fillMaxSize(),
            onLogin = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    CryptoWalletLabTheme {
        CryptoWalletApp()
    }
}