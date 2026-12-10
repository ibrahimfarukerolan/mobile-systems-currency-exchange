package com.currencyexchange.mobile.ui

import com.currencyexchange.mobile.data.ExchangeRate
import com.currencyexchange.mobile.data.RegisterResponse

sealed interface RatesState {
    data object Initial : RatesState
    data object Loading : RatesState
    data object Empty : RatesState
    data class Loaded(val rates: List<ExchangeRate>) : RatesState
    data class Error(val message: String) : RatesState
}

sealed interface RegistrationState {
    data object Initial : RegistrationState
    data object Submitting : RegistrationState
    data class Created(val user: RegisterResponse) : RegistrationState
    data class Error(
        val message: String,
        val fields: Map<String, String> = emptyMap(),
        val allowRetry: Boolean = false,
    ) : RegistrationState
}
