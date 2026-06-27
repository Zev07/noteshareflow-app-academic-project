package com.example.noteshare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tema fixo escuro (design NoteFlow é dark-only).
private val NoteFlowColorScheme = darkColorScheme(
    primary = Amarelo,
    onPrimary = TextoEscuro,
    secondary = Amarelo,
    onSecondary = TextoEscuro,
    background = FundoPrincipal,
    onBackground = TextoPrincipal,
    surface = FundoPrincipal,
    onSurface = TextoPrincipal,
    surfaceVariant = FundoCampo,
    onSurfaceVariant = TextoSecundario,
    outline = Borda,
    error = Color(0xFFCF6679),
    onError = TextoPrincipal
)

@Composable
fun NoteShareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoteFlowColorScheme,
        typography = Typography,
        content = content
    )
}
