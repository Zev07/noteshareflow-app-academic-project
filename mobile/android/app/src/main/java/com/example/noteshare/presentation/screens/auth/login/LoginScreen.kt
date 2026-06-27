package com.example.noteshare.presentation.screens.auth.login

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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.presentation.screens.auth.AuthEvent
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.HintCampo
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
    onNavigateRegister: () -> Unit,
    onNavigateForgot: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { ev ->
            when (ev) {
                AuthEvent.Success -> keyboard?.hide()
                is AuthEvent.Failure -> snackbar.showSnackbar(ev.message)
            }
        }
    }

    Scaffold(
        containerColor = FundoPrincipal,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp)
                .padding(top = 64.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Box amarelo com o "✎"
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Amarelo),
                contentAlignment = Alignment.Center
            ) {
                Text("✎", fontSize = 32.sp, color = TextoEscuro)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "NoteFlow",
                color = TextoPrincipal,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Anotações que conectam pessoas",
                color = TextoSecundario,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(40.dp))

            // E-MAIL
            FieldLabel("E-MAIL")
            Spacer(Modifier.height(6.dp))
            NoteFlowTextField(
                value = state.email.value,
                onValueChange = viewModel::onEmailChange,
                placeholder = "seu@email.com",
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(16.dp))

            // SENHA
            FieldLabel("SENHA")
            Spacer(Modifier.height(6.dp))
            NoteFlowTextField(
                value = state.password.value,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "••••••••",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            Spacer(Modifier.height(8.dp))

            // Esqueci a senha — alinhado à direita, clicável
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "Esqueci minha senha",
                    color = Amarelo,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onNavigateForgot() }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Botão Entrar (amarelo, texto escuro)
            Button(
                onClick = viewModel::submit,
                enabled = !state.isLoading,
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
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TextoEscuro,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Entrar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(32.dp))

            // "Não tem conta? Cadastre-se"
            val cadastroAnnotated = buildAnnotatedString {
                withStyle(SpanStyle(color = TextoSecundario)) { append("Não tem conta? ") }
                withStyle(SpanStyle(color = Amarelo, fontWeight = FontWeight.Bold)) { append("Cadastre-se") }
            }
            ClickableText(
                text = cadastroAnnotated,
                onClick = { onNavigateRegister() },
                style = TextStyle(fontSize = 14.sp)
            )
        }
    }
}

@Composable
internal fun FieldLabel(text: String) {
    Text(
        text = text,
        color = TextoSecundario,
        fontSize = 11.sp,
        letterSpacing = 1.1.sp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun NoteFlowTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = HintCampo, fontSize = 15.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(8.dp),
        textStyle = TextStyle(color = TextoPrincipal, fontSize = 15.sp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = FundoCampo,
            unfocusedContainerColor = FundoCampo,
            disabledContainerColor = FundoCampo,
            focusedBorderColor = Borda,
            unfocusedBorderColor = Borda,
            cursorColor = Amarelo,
            focusedTextColor = TextoPrincipal,
            unfocusedTextColor = TextoPrincipal
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    )
}
