package com.currencyexchange.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.currencyexchange.mobile.data.ApiResult
import com.currencyexchange.mobile.data.CurrencyRepository
import com.currencyexchange.mobile.data.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CurrencyViewModel(private val repository: CurrencyRepository) : ViewModel() {
    private val mutableRates = MutableStateFlow<RatesState>(RatesState.Initial)
    val rates = mutableRates.asStateFlow()

    private val mutableRegistration = MutableStateFlow<RegistrationState>(RegistrationState.Initial)
    val registration = mutableRegistration.asStateFlow()

    fun refreshRates() {
        if (mutableRates.value == RatesState.Loading) return
        mutableRates.value = RatesState.Loading
        viewModelScope.launch {
            mutableRates.value = when (val result = repository.rates()) {
                is ApiResult.Success -> {
                    if (result.data.isEmpty()) RatesState.Empty else RatesState.Loaded(result.data)
                }
                ApiResult.ConnectionUnavailable -> RatesState.Error(
                    "Connection unavailable. Check your network and make sure the service is running."
                )
                ApiResult.ServerError -> RatesState.Error("The server could not load rates. Try again later.")
                else -> RatesState.Error("The service returned an unexpected response. Try again.")
            }
        }
    }

    fun register(form: RegisterRequest) {
        if (mutableRegistration.value == RegistrationState.Submitting) return
        mutableRegistration.value = RegistrationState.Submitting
        viewModelScope.launch {
            mutableRegistration.value = when (val result = repository.register(form)) {
                is ApiResult.Success -> RegistrationState.Created(result.data)
                is ApiResult.Invalid -> RegistrationState.Error(
                    result.error.message ?: "Check your registration details.",
                    result.error.errors,
                )
                ApiResult.DuplicateEmail -> RegistrationState.Error(
                    "This email is already registered.", mapOf("email" to "Use a different email address.")
                )
                ApiResult.ConnectionUnavailable -> RegistrationState.Error(
                    "Connection unavailable. Check your network and make sure the service is running.",
                    allowRetry = true,
                )
                ApiResult.ServerError -> RegistrationState.Error(
                    "The server returned an error. Verify whether the account exists before trying again."
                )
                else -> RegistrationState.Error(
                    "The registration result could not be confirmed. Verify whether the account exists before trying again."
                )
            }
        }
    }

    fun fieldEdited(field: String) {
        when (val current = mutableRegistration.value) {
            is RegistrationState.Error -> {
                if (field in current.fields) {
                    val remaining = current.fields - field
                    mutableRegistration.value = if (remaining.isEmpty()) {
                        RegistrationState.Initial
                    } else {
                        current.copy(fields = remaining)
                    }
                }
            }
            is RegistrationState.Created -> mutableRegistration.value = RegistrationState.Initial
            else -> Unit
        }
    }
}
