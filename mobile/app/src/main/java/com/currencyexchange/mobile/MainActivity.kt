package com.currencyexchange.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.currencyexchange.mobile.data.Network
import com.currencyexchange.mobile.data.RegisterRequest
import com.currencyexchange.mobile.ui.CurrencyViewModel
import com.currencyexchange.mobile.ui.RatesState
import com.currencyexchange.mobile.ui.RegistrationState

class MainActivity : ComponentActivity() {
    private val model: CurrencyViewModel by viewModels {
        viewModelFactory { initializer { CurrencyViewModel(Network.repository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { CurrencyApp(model) } }
    }
}

@Composable
private fun CurrencyApp(model: CurrencyViewModel) {
    var registerSelected by rememberSaveable { mutableStateOf(false) }
    val rates by model.rates.collectAsStateWithLifecycle()
    val registration by model.registration.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !registerSelected,
                    onClick = { registerSelected = false },
                    icon = { Text("⇄") },
                    label = { Text("Exchange Rates") },
                    alwaysShowLabel = true,
                )
                NavigationBarItem(
                    selected = registerSelected,
                    onClick = { registerSelected = true },
                    icon = { Text("+") },
                    label = { Text("Register") },
                    alwaysShowLabel = true,
                )
            }
        },
    ) { padding ->
        val screen = Modifier.fillMaxSize().padding(padding).imePadding()
        if (registerSelected) {
            Screen(screen, "Register") {
                RegistrationForm(registration, model::fieldEdited, model::register)
            }
        } else {
            Screen(screen, "Exchange Rates") {
                RatesContent(rates, model::refreshRates)
            }
        }
    }
}

@Composable
private fun Screen(modifier: Modifier, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

@Composable
private fun RatesContent(state: RatesState, refresh: () -> Unit) {
    Text("Simulated test rates")
    Button(onClick = refresh, enabled = state != RatesState.Loading) {
        Text(if (state is RatesState.Error) "Retry" else "Refresh Rates")
    }

    when (state) {
        RatesState.Initial -> Status("Tap Refresh Rates to load rates from the service.")
        RatesState.Loading -> Loading("Loading exchange rates…")
        RatesState.Empty -> Status("No exchange rates are available.")
        is RatesState.Error -> Status(state.message, error = true)
        is RatesState.Loaded -> state.rates.forEach { rate ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            "${rate.baseCurrency} / ${rate.targetCurrency}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(rate.rate, style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Effective date ${rate.effectiveDate}")
                }
            }
        }
    }
}

@Composable
private fun RegistrationForm(
    state: RegistrationState,
    fieldEdited: (String) -> Unit,
    register: (RegisterRequest) -> Unit,
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val submitting = state == RegistrationState.Submitting
    val error = state as? RegistrationState.Error
    val focusManager = LocalFocusManager.current

    fun submit() {
        focusManager.clearFocus()
        register(RegisterRequest(fullName, email, password))
    }

    Field("Full name", fullName, !submitting, error?.fields?.get("fullName")) {
        fullName = it
        fieldEdited("fullName")
    }
    Field("Email", email, !submitting, error?.fields?.get("email"), KeyboardType.Email) {
        email = it
        fieldEdited("email")
    }
    Field("Password", password, !submitting, error?.fields?.get("password"), KeyboardType.Password) {
        password = it
        fieldEdited("password")
    }
    Button(onClick = ::submit, enabled = !submitting && state !is RegistrationState.Created) {
        Text(if (error?.allowRetry == true) "Retry Registration" else "Create Account")
    }

    when (state) {
        RegistrationState.Initial -> Unit
        RegistrationState.Submitting -> Loading("Creating account…")
        is RegistrationState.Error -> Status(state.message, error = true)
        is RegistrationState.Created -> {
            LaunchedEffect(state) { password = "" }
            Status("${state.user.message}. Registered email: ${state.user.email}")
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    enabled: Boolean,
    error: String?,
    type: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    val supportingText: (@Composable () -> Unit)? =
        if (error == null) null else { { Text(error) } }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        supportingText = supportingText,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (type == KeyboardType.Password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
    )
}

@Composable
private fun Loading(message: String) {
    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    Status(message)
}

@Composable
private fun Status(message: String, error: Boolean = false) {
    Text(
        message,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
    )
}
