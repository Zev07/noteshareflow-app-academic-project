package com.example.noteshare.presentation.screens.auth.register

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.presentation.screens.auth.AuthEvent
import com.example.noteshare.presentation.screens.auth.login.FieldLabel
import com.example.noteshare.presentation.screens.auth.login.NoteFlowTextField
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario
import kotlinx.coroutines.flow.collectLatest

private val CURSOS = listOf("Engenharia", "Direito", "Medicina", "TI", "Administração")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { ev ->
            if (ev is AuthEvent.Failure) snackbar.showSnackbar(ev.message)
            // Sucesso: AuthRepository já chamou login() → tokenFlow muda → RootNavGraph troca para AppGraph.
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
                .padding(top = 48.dp, bottom = 32.dp)
        ) {
            // ← Voltar
            Text(
                "← Voltar para login",
                color = TextoSecundario,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(Modifier.height(24.dp))

            // Barra de progresso (2 amarelas, 1 cinza) — "Passo 1 de 3"
            // TODO: passos 2 e 3 ainda não definidos; estrutura preservada do design.
            Row(modifier = Modifier.fillMaxWidth()) {
                ProgressBar(active = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.size(4.dp))
                ProgressBar(active = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.size(4.dp))
                ProgressBar(active = false, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))

            CenterText("Passo 1 de 3", color = Amarelo, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            CenterText("Crie sua conta", color = TextoPrincipal, fontSize = 22.sp, bold = true)
            Spacer(Modifier.height(4.dp))
            CenterText("Preencha os dados abaixo", color = TextoSecundario, fontSize = 13.sp)

            Spacer(Modifier.height(32.dp))

            // NOME COMPLETO — vai como username pra API
            FieldLabel("NOME COMPLETO")
            Spacer(Modifier.height(6.dp))
            NoteFlowTextField(
                value = state.username.value,
                onValueChange = viewModel::onUsernameChange,
                placeholder = "Seu nome completo"
            )

            Spacer(Modifier.height(16.dp))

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
                placeholder = "Mínimo 8 caracteres",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            Spacer(Modifier.height(8.dp))

            // Barra de força (4 segmentos)
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(4) { idx ->
                    StrengthSegment(active = idx < state.passwordStrength, modifier = Modifier.weight(1f))
                    if (idx < 3) Spacer(Modifier.size(3.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // SEU CURSO — chips
            FieldLabel("SEU CURSO")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Coloca em fluxo manual de 2 linhas pra evitar dependência de FlowRow experimental
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CURSOS.take(3).forEach { curso ->
                            CursoChip(
                                label = curso,
                                selected = state.curso == curso,
                                onClick = { viewModel.onCursoChange(if (state.curso == curso) null else curso) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CURSOS.drop(3).forEach { curso ->
                            CursoChip(
                                label = curso,
                                selected = state.curso == curso,
                                onClick = { viewModel.onCursoChange(if (state.curso == curso) null else curso) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Botão Continuar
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
                    Text("Continuar →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(20.dp))

            // "Já tem conta? Entrar"
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                val loginAnnotated = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextoSecundario)) { append("Já tem conta? ") }
                    withStyle(SpanStyle(color = Amarelo, fontWeight = FontWeight.Bold)) { append("Entrar") }
                }
                ClickableText(
                    text = loginAnnotated,
                    onClick = { onBack() },
                    style = TextStyle(fontSize = 14.sp)
                )
            }
        }
    }
}

@Composable
private fun ProgressBar(active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(4.dp)
            .background(if (active) Amarelo else Borda)
    )
}

@Composable
private fun StrengthSegment(active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(4.dp)
            .background(if (active) Amarelo else Borda)
    )
}

@Composable
private fun CenterText(
    text: String,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    bold: Boolean = false
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CursoChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = FundoCampo,
            labelColor = TextoSecundario,
            selectedContainerColor = Amarelo,
            selectedLabelColor = TextoEscuro
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Borda,
            selectedBorderColor = Amarelo
        )
    )
}
