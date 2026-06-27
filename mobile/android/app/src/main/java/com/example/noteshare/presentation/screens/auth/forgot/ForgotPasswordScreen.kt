package com.example.noteshare.presentation.screens.auth.forgot

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.presentation.screens.auth.login.FieldLabel
import com.example.noteshare.presentation.screens.auth.login.NoteFlowTextField
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.HintCampo
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(containerColor = FundoPrincipal) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp)
                .padding(top = 48.dp, bottom = 32.dp)
        ) {
            // ← Voltar (não exibe na etapa de sucesso)
            if (state.step != ForgotStep.SUCCESS) {
                Text(
                    "← Voltar para login",
                    color = TextoSecundario,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onBack() }
                )
                Spacer(Modifier.height(32.dp))
            }

            // Ícone amarelo central
            Box(
                modifier = Modifier
                    .size(if (state.step == ForgotStep.SUCCESS) 72.dp else 64.dp)
                    .background(Amarelo)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.step == ForgotStep.SUCCESS) "✓" else "🔑",
                    fontSize = if (state.step == ForgotStep.SUCCESS) 36.sp else 28.sp,
                    color = TextoEscuro,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(if (state.step == ForgotStep.SUCCESS) 24.dp else 20.dp))

            when (state.step) {
                ForgotStep.EMAIL -> StepEmail(state, viewModel)
                ForgotStep.CODE -> StepCode(state, viewModel)
                ForgotStep.NEW_PASSWORD -> StepNewPassword(state, viewModel)
                ForgotStep.SUCCESS -> StepSuccess(onBack)
            }
        }
    }
}

@Composable
private fun StepEmail(state: ForgotPasswordUiState, vm: ForgotPasswordViewModel) {
    CenterTitle("Recuperar senha")
    Spacer(Modifier.height(8.dp))
    CenterBody("Digite seu e-mail e enviaremos um código de verificação")
    Spacer(Modifier.height(32.dp))

    FieldLabel("E-MAIL")
    Spacer(Modifier.height(6.dp))
    NoteFlowTextField(
        value = state.email.value,
        onValueChange = vm::onEmailChange,
        placeholder = "seu@email.com",
        keyboardType = KeyboardType.Email
    )

    Spacer(Modifier.height(24.dp))
    PrimaryButton(
        text = "Enviar código",
        loading = state.isLoading,
        onClick = vm::submitEmail
    )
}

@Composable
private fun StepCode(state: ForgotPasswordUiState, vm: ForgotPasswordViewModel) {
    CenterTitle("Digite o código")
    Spacer(Modifier.height(8.dp))
    CenterBody("Enviamos um código de 6 dígitos para\n${state.email.value.ifBlank { "seu@email.com" }}")
    Spacer(Modifier.height(32.dp))

    FieldLabel("CÓDIGO DE 6 DÍGITOS")
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = state.code.value,
        onValueChange = vm::onCodeChange,
        placeholder = {
            Text(
                "000000",
                color = HintCampo,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        singleLine = true,
        textStyle = TextStyle(
            color = Amarelo,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        ),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = FundoCampo,
            unfocusedContainerColor = FundoCampo,
            focusedBorderColor = Borda,
            unfocusedBorderColor = Borda,
            cursorColor = Amarelo
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    )

    Spacer(Modifier.height(12.dp))
    Text(
        "Não recebeu? Reenviar código",
        color = Amarelo,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO reenvio */ }
    )

    Spacer(Modifier.height(24.dp))
    PrimaryButton(
        text = "Verificar código",
        loading = state.isLoading,
        onClick = vm::submitCode
    )
}

@Composable
private fun StepNewPassword(state: ForgotPasswordUiState, vm: ForgotPasswordViewModel) {
    CenterTitle("Nova senha")
    Spacer(Modifier.height(8.dp))
    CenterBody("Escolha uma senha forte para\nproteger sua conta")
    Spacer(Modifier.height(32.dp))

    FieldLabel("NOVA SENHA")
    Spacer(Modifier.height(6.dp))
    NoteFlowTextField(
        value = state.newPassword.value,
        onValueChange = vm::onNewPasswordChange,
        placeholder = "Mínimo 8 caracteres",
        keyboardType = KeyboardType.Password,
        isPassword = true
    )

    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        repeat(4) { idx ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(if (idx < state.passwordStrength) Amarelo else Borda)
            )
            if (idx < 3) Spacer(Modifier.size(3.dp))
        }
    }

    Spacer(Modifier.height(16.dp))
    FieldLabel("CONFIRMAR NOVA SENHA")
    Spacer(Modifier.height(6.dp))
    NoteFlowTextField(
        value = state.confirmPassword.value,
        onValueChange = vm::onConfirmPasswordChange,
        placeholder = "Repita a senha",
        keyboardType = KeyboardType.Password,
        isPassword = true
    )

    Spacer(Modifier.height(24.dp))
    PrimaryButton(
        text = "Redefinir senha",
        loading = state.isLoading,
        onClick = vm::submitNewPassword
    )
}

@Composable
private fun StepSuccess(onBack: () -> Unit) {
    CenterTitle("Senha redefinida!")
    Spacer(Modifier.height(8.dp))
    CenterBody("Sua senha foi alterada com sucesso.\nAgora você pode fazer login.")
    Spacer(Modifier.height(32.dp))
    PrimaryButton(text = "Ir para o Login", loading = false, onClick = onBack)
}

@Composable
private fun CenterTitle(text: String) {
    Text(
        text = text,
        color = TextoPrincipal,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CenterBody(text: String) {
    Text(
        text = text,
        color = TextoSecundario,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PrimaryButton(text: String, loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !loading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Amarelo,
            contentColor = TextoEscuro,
            disabledContainerColor = Amarelo.copy(alpha = 0.5f),
            disabledContentColor = TextoEscuro.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = TextoEscuro,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
