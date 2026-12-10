package com.currencyexchange.mobile.data

data class ExchangeRate(
    val rateId: String,
    val baseCurrency: String,
    val targetCurrency: String,
    // Moshi reads the JSON number as text to keep the service's decimal precision.
    val rate: String,
    val effectiveDate: String,
    val fetchedAt: String,
)

class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
)

data class RegisterResponse(
    val userId: String,
    val email: String,
    val fullName: String,
    val message: String,
)

data class ApiError(
    val message: String? = null,
    val errors: Map<String, String> = emptyMap(),
)
