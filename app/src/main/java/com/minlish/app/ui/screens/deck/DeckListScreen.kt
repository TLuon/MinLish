package com.minlish.app.ui.screens.deck

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minlish.app.data.entity.Deck
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.viewmodel.DeckListViewModel

@Composable
fun DeckListScreen(
    onBack: () -> Unit,
    onDeckClick: (Long) -> Unit,
    vm: DeckListViewModel = hiltViewModel()
) {
    val decks by vm.decks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDeck   by remember { mutableStateOf<Deck?>(null) }

    Scaffold(
        containerColor = Background,
        topBar = {
            MinLishTopBar(title = "Bộ thẻ của tôi", onBack = onBack)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick          = { showAddDialog = true },
                containerColor   = Green600,
                contentColor     = White,
                shape            = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Thêm bộ thẻ")
            }
        }
    ) { padding ->
        if (decks.isEmpty()) {
            Box(
                modifier          = Modifier.fillMaxSize().padding(padding),
                contentAlignment  = Alignment.Center
            ) {
                EmptyState(
                    emoji    = "📦",
                    title    = "Chưa có bộ thẻ nào",
                    subtitle = "Nhấn + để tạo bộ thẻ đầu tiên"
                )
            }
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize().padding(padding),
                contentPadding  = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(decks, key = { it.id }) { deck ->
                    DeckCard(
                        deck      = deck,
                        onClick   = { onDeckClick(deck.id) },
                        onEdit    = { editingDeck = deck },
                        onDelete  = { vm.deleteDeck(deck) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showAddDialog) {
        DeckFormDialog(
            title    = "Tạo bộ thẻ mới",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, desc ->
                vm.createDeck(name, desc)
                showAddDialog = false
            }
        )
    }

    editingDeck?.let { deck ->
        DeckFormDialog(
            title       = "Sửa bộ thẻ",
            initialName = deck.name,
            initialDesc = deck.description,
            onDismiss   = { editingDeck = null },
            onConfirm   = { name, desc ->
                vm.renameDeck(deck, name, desc)
                editingDeck = null
            }
        )
    }
}

// ─── Deck Card ────────────────────────────────────────────────
@Composable
fun DeckCard(
    deck: Deck,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    MinLishCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Green100),
                contentAlignment = Alignment.Center
            ) {
                Text("📚", fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(deck.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                    color = TextPrimary)
                if (deck.description.isNotBlank())
                    Text(deck.description, fontSize = 12.sp, color = TextSecondary,
                        maxLines = 1)
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null,
                        tint = TextSecondary)
                }
                DropdownMenu(
                    expanded         = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text      = { Text("Sửa") },
                        leadingIcon = { Icon(Icons.Default.Edit, null, tint = Green600) },
                        onClick   = { showMenu = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text      = { Text("Xóa", color = Error) },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = Error) },
                        onClick   = { showMenu = false; onDelete() }
                    )
                }
            }
        }
    }
}

// ─── Dialog thêm/sửa deck ────────────────────────────────────
@Composable
fun DeckFormDialog(
    title: String,
    initialName: String = "",
    initialDesc: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDesc) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = White,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value       = name,
                    onValueChange = { name = it },
                    label       = { Text("Tên bộ thẻ *") },
                    singleLine  = true,
                    modifier    = Modifier.fillMaxWidth(),
                    colors      = greenTextFieldColors()
                )
                OutlinedTextField(
                    value       = desc,
                    onValueChange = { desc = it },
                    label       = { Text("Mô tả (tuỳ chọn)") },
                    modifier    = Modifier.fillMaxWidth(),
                    maxLines    = 2,
                    colors      = greenTextFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name, desc) },
                enabled = name.isNotBlank()
            ) { Text("Lưu", color = Green600, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Huỷ", color = TextSecondary) }
        }
    )
}

@Composable
fun greenTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = Green500,
    focusedLabelColor    = Green600,
    cursorColor          = Green600,
    unfocusedBorderColor = Divider
)
