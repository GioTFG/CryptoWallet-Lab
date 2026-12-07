package com.example.cryptowallet_lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptowallet_lab.ui.theme.Typography

data class ErrorUiState(
    val errorMessage: String? = null,
)

class ErrorScreenViewModel(
    startingMessage: String? = null,
    val onNullError: () -> Unit = {},
) : ViewModel() {
    var uiState: ErrorUiState by mutableStateOf(ErrorUiState(errorMessage = startingMessage))
        private set

    fun onErrorChange(s: String?) {
        uiState = uiState.copy(errorMessage = s)
        if (s == null) onNullError()
    }
}

@Composable
fun ErrorScreen(
    vm: ErrorScreenViewModel = ErrorScreenViewModel {},
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        Text("Errore", style = Typography.headlineLarge)
        Spacer(Modifier.size(12.dp))
        if (vm.uiState.errorMessage != null)
            Text(
                text = vm.uiState.errorMessage!!,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        Spacer(Modifier.size(24.dp))
        ElevatedButton(onClick = { vm.onErrorChange(null) }) { Text("Got it") }
    }
}


@Preview(showBackground = true)
@Composable
fun ErrorScreenPreview() {
    ErrorScreen(
        viewModel(
            factory =
                viewModelFactory {
                    initializer {
                        ErrorScreenViewModel(startingMessage = "Prova errore")
                    }
                }
        ),
    )
}