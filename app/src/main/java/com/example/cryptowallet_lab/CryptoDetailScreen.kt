package com.example.cryptowallet_lab

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme
import com.example.cryptowallet_lab.ui.theme.Typography
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

data class CryptoDetailUiState(
    val crypto: Crypto? = null,
    val loading: Boolean = false,
    val errorMessage: String? = null
)

class CryptoDetailViewModel(
    val repo: CryptoRepository,
) : ViewModel() {
    var uiState by mutableStateOf(CryptoDetailUiState())
        private set

    fun getCrypto(symbol: String, onFailure: (errorMessage: String) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(crypto = null, loading = true, errorMessage = null)
            try {
                when (val crypto = repo.getCryptoBySymbol(symbol)) {
                    null -> {
                        val errorMessage =
                            "Repository returned null crypto for an existing one (impossible case?)"
                        uiState = uiState.copy(
                            crypto = null,
                            loading = false,
                            errorMessage = errorMessage
                        )
                        onFailure(errorMessage)
                    }

                    else -> {
                        uiState =
                            uiState.copy(crypto = crypto, loading = false, errorMessage = null)
                    }
                }
            } catch (e: HttpException) {
                val errorMessage = "Error ${e.code()}: ${e.message}"
                uiState = uiState.copy(crypto = null, loading = false, errorMessage = errorMessage)
                onFailure(errorMessage)
            } catch (e: IOException) {
                val errorMessage = "Connection lost."
                uiState = uiState.copy(
                    crypto = null, loading = false, errorMessage = errorMessage
                )
                onFailure(errorMessage)
            }
        }
    }
}

@Composable
fun CryptoDetailScreen(
    cryptoSymbol: String,
    onBackClick: () -> Unit,
    vm: CryptoDetailViewModel,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        Alignment.CenterHorizontally,
    ) {
        val errMess = vm.uiState.errorMessage
        val context = LocalContext.current

        when {
            vm.uiState.loading ->
                LoadingBox(Modifier.fillMaxSize(), "Loading crypto information...")

            errMess != null -> {
                ScreenTopBar(
                    "Crypto not found", null, null,
                    onBackClick, Modifier.fillMaxWidth()
                )
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Error loading the crypto informations",
                        style = Typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(errMess, style = Typography.bodyLarge)
                    Spacer(Modifier.size(12.dp))
                    Button(
                        onBackClick,
                    ) { Text("Go back to the market page") }
                }
            }

            else -> {
                val crypto = vm.uiState.crypto!!
                ScreenTopBar(
                    crypto.name,
                    null,
                    null,
                    onBackClick,
                    Modifier.fillMaxWidth()
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(50.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        crypto.symbol,
                        style = Typography.titleLarge,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        String.format(Locale.US, "$%,.2f", crypto.price),
                        style = Typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        String.format(
                            Locale.US,
                            "%.2f%% since the server started",
                            crypto.changePercent
                        ),
                        style = Typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            crypto.changePercent <= 0 -> Color(255, 50, 50)
                            else -> Color(20, 200, 20)
                        }
                    )
                    Column(
                        modifier = Modifier
                            .weight(2f)
                            .fillMaxWidth()
                            .wrapContentHeight() // Usato per mantenere altezza "occupata"
                            // ma essere sempre alto quanto i contenuti
                            .border(1.dp, Color(0, 0, 0), RoundedCornerShape(12.dp))
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Last update:")
                        Text(crypto.updatedAt)
                    }
                    Button(
                        onClick = { vm.getCrypto(cryptoSymbol, {}) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .wrapContentHeight(),
                    ) { Text("Refresh") }
                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(crypto.infoUrl),
                            )
                            context.startActivity(intent)
                        }, //TODO: Aprire link
                        colors = ButtonColors(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.primary,
                            Color.Gray,
                            Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .wrapContentHeight()
                    ) { Text("Learn more") }
                    Text(
                        "opens Wikipedia in the browser",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun CryptoDetailScreenPreview() {
    val vm = viewModel<CryptoDetailViewModel>(factory = viewModelFactory {
        initializer {
            CryptoDetailViewModel(
                repo = TestCryptoRepository()
            )
        }
    })
    vm.getCrypto("BTC", {})
    CryptoWalletLabTheme() {
        CryptoDetailScreen(
            "BTC", {}, vm, modifier = Modifier.fillMaxSize()
        )
    }
}