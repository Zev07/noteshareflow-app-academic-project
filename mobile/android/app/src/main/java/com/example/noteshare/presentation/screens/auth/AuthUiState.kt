package com.example.noteshare.presentation.screens.auth

data class FormFieldState(
    val value: String = "",
    val error: String? = null
)

sealed interface AuthEvent {
    data object Success : AuthEvent
    data class Failure(val message: String) : AuthEvent
}
