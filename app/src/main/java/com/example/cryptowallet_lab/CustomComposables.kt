package com.example.cryptowallet_lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cryptowallet_lab.ui.theme.Typography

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
        if (message != null) Text(message, style = Typography.bodyLarge,
            modifier = Modifier, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingBoxPreview(
    modifier: Modifier = Modifier
) {
    LoadingBox(modifier, "Prova")
}