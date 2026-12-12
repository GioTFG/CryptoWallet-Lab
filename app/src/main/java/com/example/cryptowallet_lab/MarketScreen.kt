package com.example.cryptowallet_lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class MarketUiState(
    val loading: Boolean = false,
    val cryptos: List<Crypto> = listOf()
)

class MarketViewModel(val repo: CryptoRepository) : ViewModel() {
    var uiState by mutableStateOf(MarketUiState())
        private set

    fun getCryptoInfo(
        onFailure: (e: String) -> Unit,
    ): List<Crypto>? {
        var cryptos: List<Crypto>? = null
        viewModelScope.launch {
            uiState = uiState.copy(loading = true)
            try {
                cryptos = repo.getAllCryptos()
                uiState = uiState.copy(loading = false, cryptos = cryptos)
            } catch (e: Exception) {
                uiState = uiState.copy(loading = false)
                onFailure("Connection lost.")
            }
        }

        return cryptos
    }
}

@Composable
fun MarketScreen(
    onBackClick: () -> Unit,
    onCryptoClick: (Crypto) -> Unit,
    onError: (e: String) -> Unit,
    vm: MarketViewModel,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScreenTopBar(
            "Market", "Refresh",
            { vm.getCryptoInfo(onError) },
            onBackClick,
            Modifier.fillMaxWidth()
        )
        when (vm.uiState.loading) {
            true -> LoadingBox(Modifier.fillMaxSize(), "Loading crypto information")
            false -> LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (vm.uiState.cryptos) {
                    else -> items(vm.uiState.cryptos) {
                        CryptoInfoCard(it,
                            Modifier.fillMaxWidth(0.90f),
                            onClick = { onCryptoClick(it) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MarketScreenPreview() {
    val vm = viewModel<MarketViewModel>(factory = viewModelFactory {
        initializer { MarketViewModel(TestCryptoRepository()) }
    })
    vm.getCryptoInfo({})
    MarketScreen(
        {}, {}, {}, vm, Modifier.fillMaxSize()
    )
}