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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.domain.model.Note
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.Borda
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.TextoEscuro
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario

@Composable
fun FeedScreen(
    onNewNote: () -> Unit = {},
    onOpenTrash: () -> Unit = {},
    onEditNote: (Long) -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenCategories: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onOpenCommunity: () -> Unit = {},
    viewModel: FeedViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = FundoPrincipal,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewNote,
                containerColor = Amarelo,
                contentColor = TextoEscuro
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nova Anotação")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Minhas Anotações",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextoPrincipal,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = viewModel::logout) {
                    Icon(Icons.AutoMirrored.Filled.Logout, "Sair", tint = TextoSecundario)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onOpenCommunity) {
                    Icon(Icons.Filled.People, "Comunidade", tint = TextoSecundario)
                }
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Filled.Search, "Buscar", tint = TextoSecundario)
                }
                IconButton(onClick = onOpenCategories) {
                    Icon(Icons.Filled.Category, "Categorias", tint = TextoSecundario)
                }
                IconButton(onClick = onOpenProfile) {
                    Icon(Icons.Filled.Person, "Perfil", tint = TextoSecundario)
                }
                IconButton(onClick = onOpenTrash) {
                    Icon(Icons.Filled.Delete, "Lixeira", tint = TextoSecundario)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (!isOnline || pendingCount > 0) {
                SyncBanner(isOnline = isOnline, pendingCount = pendingCount)
                Spacer(modifier = Modifier.height(8.dp))
            }

            when (val s = state.notes) {
                NotesUiState.Loading -> LoadingBox()
                is NotesUiState.Error -> ErrorBox(s.message, onRetry = viewModel::load)
                is NotesUiState.Success -> {
                    if (s.notes.isEmpty()) {
                        EmptyBox()
                    } else {
                        NotesList(
                            notes = s.notes,
                            onDelete = viewModel::delete,
                            onEdit = onEditNote
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncBanner(isOnline: Boolean, pendingCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Borda, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Filled.CloudQueue else Icons.Filled.CloudOff,
            contentDescription = null,
            tint = if (isOnline) Amarelo else Color(0xFFCF6679),
            modifier = Modifier.size(18.dp)
        )
        val text = if (!isOnline && pendingCount > 0) {
            "Sem conexão · $pendingCount ${if (pendingCount == 1) "nota pendente" else "notas pendentes"}"
        } else if (!isOnline) {
            "Sem conexão · notas serão salvas localmente"
        } else {
            "$pendingCount ${if (pendingCount == 1) "nota pendente" else "notas pendentes"} · sincronizando…"
        }
        Text(text = text, color = TextoPrincipal, fontSize = 12.sp)
    }
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Amarelo)
    }
}

@Composable
private fun ErrorBox(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, color = TextoSecundario)
            Text(
                "Tentar novamente",
                color = Amarelo,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clickable { onRetry() }
            )
        }
    }
}

@Composable
private fun EmptyBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Você ainda não tem anotações",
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

@Composable
private fun NotesList(notes: List<Note>, onDelete: (Long) -> Unit, onEdit: (Long) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            NoteCard(
                note = note,
                onDelete = { onDelete(note.id) },
                onClick = { if (!note.isPending) onEdit(note.id) }
            )
        }
    }
}

@Composable
private fun NoteCard(note: Note, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = FundoCampo,
            contentColor = TextoPrincipal
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal,
                        fontWeight = FontWeight.Bold
                    )
                    if (note.isPending) {
                        Icon(
                            Icons.Filled.CloudOff,
                            contentDescription = "Pendente",
                            tint = Amarelo,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "✕",
                    color = TextoSecundario,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable { onDelete() }
                )
            }
            if (!note.content.isNullOrBlank()) {
                Text(
                    text = note.content,
                    color = TextoSecundario,
                    fontSize = 13.sp,
                    maxLines = 3,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
