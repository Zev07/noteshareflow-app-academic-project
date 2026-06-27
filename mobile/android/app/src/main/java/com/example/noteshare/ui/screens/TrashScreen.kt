package com.example.noteshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.noteshare.domain.model.Note
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.FundoCampo
import com.example.noteshare.ui.theme.FundoPrincipal
import com.example.noteshare.ui.theme.TextoPrincipal
import com.example.noteshare.ui.theme.TextoSecundario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    onBack: () -> Unit,
    viewModel: TrashViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = FundoPrincipal,
        topBar = {
            TopAppBar(
                title = { Text("Lixeira", color = TextoPrincipal, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextoPrincipal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FundoPrincipal)
            )
        }
    ) { pad ->
        Box(modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = Amarelo)
                }
                state.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(state.error ?: "", color = TextoSecundario)
                }
                state.notes.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Lixeira vazia", color = TextoSecundario)
                }
                else -> LazyColumn {
                    items(state.notes, key = { it.id }) { note ->
                        TrashRow(
                            note = note,
                            onRestore = { viewModel.restore(note.id) },
                            onDelete = { viewModel.deleteForever(note.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrashRow(note: Note, onRestore: () -> Unit, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FundoCampo, contentColor = TextoPrincipal),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(note.title, color = TextoPrincipal, fontWeight = FontWeight.Bold)
            if (!note.content.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(note.content, color = TextoSecundario, maxLines = 2)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDelete) {
                    Text("Apagar", color = TextoSecundario)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onRestore) {
                    Text("Restaurar", color = Amarelo)
                }
            }
        }
    }
}
