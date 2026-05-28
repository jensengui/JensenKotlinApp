package com.example.jensenkotlinapp.feature.login

/**
 * UI state for the login screen.
 *
 * @property phoneNumber Current phone-number input value.
 * @property password Current password input value.
 * @property isLoading Whether a login request is in progress.
 * @property phoneNumberError Validation error for the phone-number field, if any.
 * @property passwordError Validation error for the password field, if any.
 * @property loginError General login error (e.g. wrong credentials), if any.
 */
data class LoginUiState(
    val phoneNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val phoneNumberError: String? = null,
    val passwordError: String? = null,
    val loginError: String? = null,
)

/**
 * User actions that the login screen can emit.
 */
sealed class LoginUiAction {
    data class PhoneNumberChanged(
        val value: String,
    ) : LoginUiAction()

    data class PasswordChanged(
        val value: String,
    ) : LoginUiAction()

    object LoginClicked : LoginUiAction()
}

/**
 * One-time effects emitted by the login screen.
 */
sealed class LoginUiEffect {
    object LoginSuccess : LoginUiEffect()
}
