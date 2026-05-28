package com.example.jensenkotlinapp.feature.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.component.JensenPrimaryButton
import com.example.jensenkotlinapp.core.designsystem.component.JensenTextField
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onAction: (LoginUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(horizontal = JensenDimens.screenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "登录",
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(modifier = Modifier.height(JensenDimens.sectionSpacingXl))

        JensenTextField(
            value = uiState.phoneNumber,
            onValueChange = { onAction(LoginUiAction.PhoneNumberChanged(it)) },
            label = "手机号",
            isError = uiState.phoneNumberError != null,
            errorMessage = uiState.phoneNumberError,
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone,
        )

        Spacer(modifier = Modifier.height(JensenDimens.itemSpacingLarge))

        JensenTextField(
            value = uiState.password,
            onValueChange = { onAction(LoginUiAction.PasswordChanged(it)) },
            label = "密码",
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError,
            isPassword = true,
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Password,
        )

        uiState.loginError?.let { error ->
            Spacer(modifier = Modifier.height(JensenDimens.itemSpacingMedium))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(modifier = Modifier.height(JensenDimens.sectionSpacing))

        JensenPrimaryButton(
            text = "登录",
            onClick = { onAction(LoginUiAction.LoginClicked) },
            isLoading = uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    JensenKotlinAppTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenWithErrorPreview() {
    JensenKotlinAppTheme {
        LoginScreen(
            uiState =
                LoginUiState(
                    phoneNumber = "138",
                    password = "123",
                    phoneNumberError = "手机号格式不正确",
                    passwordError = "密码长度不能少于6位",
                ),
            onAction = {},
        )
    }
}
