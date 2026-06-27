package com.example.noteshare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.HintCampo
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditNoteScreen(
    onBack: () -> Unit = {},
    viewModel: EditNoteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { ev ->
            when (ev) {
                EditNoteEvent.Saved -> onBack()
                is EditNoteEvent.Failure -> snackbar.showSnackbar(ev.message)
            }
        }
    }

    Scaffold(
        containerColor = FundoPrincipal,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Editar Anotação", color = TextoPrincipal, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextoPrincipal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FundoPrincipal)
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Amarelo)
                }
            }

            state.loadError != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.loadError ?: "", color = TextoSecundario)
                        Text(
                            "Voltar",
                            color = Amarelo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .clickable { onBack() }
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = viewModel::onTitleChange,
                        label = { Text("Título", color = TextoSecundario) },
                        placeholder = { Text("Dê um título à sua nota", color = HintCampo) },
                        isError = state.titleError != null,
                        supportingText = { state.titleError?.let { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = editNoteTextFieldColors(),
                        textStyle = TextStyle(color = TextoPrincipal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.content,
                        onValueChange = viewModel::onContentChange,
                        label = { Text("Conteúdo", color = TextoSecundario) },
                        placeholder = { Text("Escreva sua anotação...", color = HintCampo) },
                        shape = RoundedCornerShape(8.dp),
                        colors = editNoteTextFieldColors(),
                        textStyle = TextStyle(color = TextoPrincipal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        minLines = 5
                    )

                    if (state.availableCategories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Categorias", color = TextoSecundario, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            state.availableCategories.forEach { cat ->
                                val selected = cat.id in state.selectedCategoryIds
                                val chipColor = cat.color?.let {
                                    runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
                                } ?: Amarelo
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (selected) chipColor.copy(alpha = 0.25f) else FundoCampo,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) chipColor else Borda,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.toggleCategory(cat.id) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat.name,
                                        color = if (selected) chipColor else TextoSecundario,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Compartilhar na comunidade", color = TextoSecundario, fontSize = 13.sp)
                        Switch(
                            checked = state.isPublic,
                            onCheckedChange = { viewModel.togglePublic() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Amarelo,
                                checkedTrackColor = Amarelo.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextoSecundario,
                                uncheckedTrackColor = FundoCampo
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = viewModel::save,
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Amarelo,
                            contentColor = TextoEscuro,
                            disabledContainerColor = Amarelo.copy(alpha = 0.5f),
                            disabledContentColor = TextoEscuro.copy(alpha = 0.5f)
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TextoEscuro,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Salvar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun editNoteTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = FundoCampo,
    unfocusedContainerColor = FundoCampo,
    disabledContainerColor = FundoCampo,
    focusedBorderColor = Borda,
    unfocusedBorderColor = Borda,
    cursorColor = Amarelo,
    focusedTextColor = TextoPrincipal,
    unfocusedTextColor = TextoPrincipal,
    errorBorderColor = Color(0xFFCF6679)
)
