package com.example.cryptowallet_lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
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

@Composable
fun WalletScreenTopBar(
    onLogout: () -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .background(color = MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Your wallet")
        Button(
            onClick = onLogout,
        ) { Text("Logout") }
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
fun WalletScreenTopBarPreview() {
    WalletScreenTopBar({}, Modifier)
}