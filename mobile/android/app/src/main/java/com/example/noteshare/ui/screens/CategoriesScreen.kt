package com.example.noteshare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.domain.model.Category
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.HintCampo
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario
import kotlinx.coroutines.flow.collectLatest

private val presetColors = listOf(
    "#F4E04D", "#4DCAF4", "#4DF49A", "#F44D4D",
    "#F4A24D", "#A24DF4", "#F44DA2", "#4D7CF4"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit = {},
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { ev ->
            when (ev) {
                is CategoriesEvent.Success -> snackbar.showSnackbar(ev.message)
                is CategoriesEvent.Failure -> snackbar.showSnackbar(ev.message)
            }
        }
    }

    Scaffold(
        containerColor = FundoPrincipal,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Categorias", color = TextoPrincipal, fontWeight = FontWeight.Bold)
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openNewDialog,
                containerColor = Amarelo,
                contentColor = TextoEscuro
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nova Categoria")
            }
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
                            "Tentar novamente",
                            color = Amarelo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .clickable { viewModel.load() }
                        )
                    }
                }
            }

            state.categories.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Nenhuma categoria",
                            color = TextoPrincipal,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Toque no + para criar a primeira",
                            color = TextoSecundario,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(state.categories, key = { it.id }) { category ->
                        CategoryCard(
                            category = category,
                            onEdit = { viewModel.openEditDialog(category) },
                            onDelete = { viewModel.delete(category.id) }
                        )
                    }
                }
            }
        }
    }

    if (state.showDialog) {
        CategoryDialog(
            name = state.dialogName,
            color = state.dialogColor,
            nameError = state.dialogNameError,
            isSaving = state.isSaving,
            isEditing = state.editingCategory != null,
            onNameChange = viewModel::onDialogNameChange,
            onColorChange = viewModel::onDialogColorChange,
            onSave = viewModel::saveCategory,
            onDismiss = viewModel::dismissDialog
        )
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = FundoCampo,
            contentColor = TextoPrincipal
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(category.color))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = category.name,
                color = TextoPrincipal,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = TextoSecundario)
            }

            Text(
                text = "✕",
                color = TextoSecundario,
                fontSize = 18.sp,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clickable { onDelete() }
            )
        }
    }
}

@Composable
private fun CategoryDialog(
    name: String,
    color: String,
    nameError: String?,
    isSaving: Boolean,
    isEditing: Boolean,
    onNameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FundoCampo,
        title = {
            Text(
                text = if (isEditing) "Editar categoria" else "Nova categoria",
                color = TextoPrincipal,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    placeholder = { Text("Nome da categoria", color = HintCampo) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it, color = Color(0xFFCF6679)) } },
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FundoPrincipal,
                        unfocusedContainerColor = FundoPrincipal,
                        focusedBorderColor = Borda,
                        unfocusedBorderColor = Borda,
                        cursorColor = Amarelo,
                        focusedTextColor = TextoPrincipal,
                        unfocusedTextColor = TextoPrincipal,
                        errorBorderColor = Color(0xFFCF6679)
                    ),
                    textStyle = TextStyle(color = TextoPrincipal),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Cor", color = TextoPrincipal, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presetColors.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(preset))
                                .then(
                                    if (color == preset) Modifier.background(
                                        Color.White.copy(alpha = 0.3f),
                                        CircleShape
                                    ) else Modifier
                                )
                                .clickable { onColorChange(preset) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (color == preset) {
                                Text("✓", color = TextoEscuro, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amarelo,
                    contentColor = TextoEscuro,
                    disabledContainerColor = Amarelo.copy(alpha = 0.5f),
                    disabledContentColor = TextoEscuro.copy(alpha = 0.5f)
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = TextoEscuro,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextoSecundario)
            }
        }
    )
}

private fun parseHexColor(hex: String?): Color {
    if (hex == null) return Color(0xFFF4E04D)
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color(0xFFF4E04D)
    }
}
