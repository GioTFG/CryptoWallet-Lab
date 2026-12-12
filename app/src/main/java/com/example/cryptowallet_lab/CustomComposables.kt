package com.example.cryptowallet_lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme
import com.example.cryptowallet_lab.ui.theme.Typography
import java.util.Locale

@Composable
fun LoadingBox(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Loading", style = Typography.titleLarge, modifier = Modifier)
        Spacer(modifier = Modifier.size(8.dp))
        CircularProgressIndicator(modifier = Modifier)
        Spacer(modifier = Modifier.size(15.dp))
        if (message != null) Text(
            message, style = Typography.bodyLarge,
            modifier = Modifier, textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ScreenTopBar(
    labelText: String,
    buttonText: String?,
    onButtonClick: (() -> Unit)?,
    onBackClick: (() -> Unit)?,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .background(color = MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBackClick != null)
            Button(onBackClick) {
                Text(
                    "←", textAlign = TextAlign.Center, style = Typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        Text(labelText, style = Typography.titleLarge, fontWeight = FontWeight.Bold)
        if (onButtonClick != null || buttonText != null)
            Button(
                onClick = onButtonClick ?: {},
            ) { Text(buttonText ?: "") }
    }
}

@Composable
fun CryptoInfoCard(
    crypto: Crypto,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier
            .padding(5.dp),
        onClick = onClick ?: {}
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(crypto.name, style = Typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("$${crypto.price}", style = Typography.headlineLarge, fontWeight = FontWeight.Bold)
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, bottom = 10.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(crypto.symbol, style = Typography.headlineMedium)
            Text(
                "${crypto.changePercent}%", style = Typography.headlineLarge,
                fontWeight = FontWeight.Bold, color = when {
                    crypto.changePercent <= 0 -> Color(255, 50, 50)
                    else -> Color(red = 20, green = 200, blue = 20)
                }
            )
        }
    }
}

// Wallet Screen Composables
@Preview(showBackground = true)
@Composable
fun EmptyWalletMessage(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Your wallet is empty!", style = Typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.size(10.dp))
        Text(
            "Open the market to see the current prices.",
            style = Typography.bodyLarge
        )
    }
}

@Composable
fun HoldingCard(
    holding: Holding,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.padding(5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(holding.name, style = Typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                String.format(Locale.US, "$%,.2f", holding.value),
                style = Typography.titleLarge, fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("${holding.amount} ${holding.symbol}", style = Typography.titleLarge)
            Text(
                String.format(Locale.US, "$%,.2f", holding.price),
                style = Typography.titleLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingBoxPreview(
    modifier: Modifier = Modifier
) {
    LoadingBox(modifier, "Prova")
}

@Preview(showBackground = true)
@Composable
fun HoldingCardPreview() {
    HoldingCard(
        holding = Holding(
            "PRV", "ProvolaCoin", 0.2, 65536.0,
            65536.0 * 0.2
        )
    )
}

@Preview(showBackground = true)
@Composable
fun ScreenTopBarPreview() {
    ScreenTopBar("Prova", "Tasto", {}, {}, Modifier.fillMaxWidth())
}

@Preview(showBackground = true)
@Composable
fun CryptoInfoCardPreview() {
    CryptoWalletLabTheme() {
        CryptoInfoCard(
            Crypto(
                "BTC", "Bitcoin", 10000.0, -0.5,
                "https://www.wikipedia.org/wiki/Bitcoin", "2026-12-12T13:39:20Z"
            ),
            Modifier.fillMaxWidth()
        )
    }
}