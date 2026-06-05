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
import com.minlish.app.data.entity.Word
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.viewmodel.DeckDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckDetailScreen(
    deckId: Long,
    onBack: () -> Unit,
    onAddCard: () -> Unit,
    onEditCard: (Long) -> Unit,
    onStartFlashcard: () -> Unit,
    onStartQuiz: () -> Unit,
    onImportExport: () -> Unit,
    vm: DeckDetailViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = {
            MinLishTopBar(
                title  = state.deck?.name ?: "Bộ thẻ",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onImportExport) {
                        Icon(Icons.Default.ImportExport, contentDescription = "Import/Export",
                            tint = Green700)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = onAddCard,
                containerColor = Green600,
                contentColor   = White,
                shape          = RoundedCornerShape(16.dp)
            ) { Icon(Icons.Default.Add, "Thêm thẻ") }
        }
    ) { padding ->
        LazyColumn(
            modifier        = Modifier.fillMaxSize().padding(padding),
            contentPadding  = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Thống kê deck ──────────────────────────────────
            item {
                DeckStatsBar(
                    total = state.totalWords,
                    due   = state.dueWords
                )
            }

            // ── Nút hành động ─────────────────────────────────
            item {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GreenButton(
                        text     = "🗂 Ôn thẻ",
                        onClick  = onStartFlashcard,
                        modifier = Modifier.weight(1f),
                        enabled  = state.totalWords > 0
                    )
                    OutlineGreenButton(
                        text     = "🎯 Quiz",
                        onClick  = onStartQuiz,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Tìm kiếm ──────────────────────────────────────
            item {
                OutlinedTextField(
                    value         = state.searchQuery,
                    onValueChange = { vm.onSearch(it) },
                    modifier      = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder   = { Text("Tìm từ vựng...", color = TextHint) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = Green500) },
                    trailingIcon  = {
                        if (state.searchQuery.isNotEmpty())
                            IconButton(onClick = { vm.onSearch("") }) {
                                Icon(Icons.Default.Clear, null, tint = TextSecondary)
                            }
                    },
                    singleLine    = true,
                    shape         = RoundedCornerShape(12.dp),
                    colors        = greenTextFieldColors()
                )
            }

            // ── Danh sách từ ───────────────────────────────────
            if (state.words.isEmpty()) {
                item {
                    EmptyState(
                        emoji    = "✏️",
                        title    = if (state.searchQuery.isBlank()) "Chưa có thẻ nào" else "Không tìm thấy",
                        subtitle = if (state.searchQuery.isBlank()) "Nhấn + để thêm từ vựng" else "Thử từ khoá khác"
                    )
                }
            } else {
                items(state.words, key = { it.id }) { word ->
                    WordItem(
                        word     = word,
                        onEdit   = { onEditCard(word.id) },
                        onDelete = { vm.deleteWord(word) }
                    )
                }
            }
        }
    }
}

// ─── Stats bar ────────────────────────────────────────────────
@Composable
private fun DeckStatsBar(total: Int, due: Int) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatBadge("Tổng từ", "$total", Green500, modifier = Modifier.weight(1f))
        StatBadge("Cần ôn", "$due", if (due > 0) Warning else Green300,
            modifier = Modifier.weight(1f))
    }
}

// ─── Word item row ────────────────────────────────────────────
@Composable
private fun WordItem(word: Word, onEdit: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    MinLishCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick  = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text       = word.word,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 15.sp,
                            color      = TextPrimary
                        )
                        if (word.pronunciation.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text     = "/${word.pronunciation}/",
                                fontSize = 12.sp,
                                color    = Teal400
                            )
                        }
                    }
                    Text(
                        text     = word.meaning,
                        fontSize = 13.sp,
                        color    = TextSecondary,
                        maxLines = if (expanded) Int.MAX_VALUE else 1
                    )
                }
                // SM-2 interval badge
                if (word.interval > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Green50)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${word.interval}d", fontSize = 11.sp, color = Green600,
                            fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, null, tint = TextSecondary)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Sửa") },
                            leadingIcon = { Icon(Icons.Default.Edit, null, tint = Green600) },
                            onClick = { showMenu = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text("Xóa", color = Error) },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Error) },
                            onClick = { showMenu = false; onDelete() }
                        )
                    }
                }
            }

            // Expanded detail
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                Divider(color = Divider)
                Spacer(Modifier.height(8.dp))
                if (word.definition.isNotBlank()) {
                    LabeledText("Định nghĩa", word.definition)
                }
                if (word.example.isNotBlank()) {
                    LabeledText("Ví dụ", word.example)
                }
                if (word.notes.isNotBlank()) {
                    LabeledText("Ghi chú", word.notes)
                }
                // SM-2 progress
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lặp lại: ${word.repetitions}x", fontSize = 11.sp, color = TextHint)
                    Text("EF: ${"%.1f".format(word.easinessFactor)}", fontSize = 11.sp, color = TextHint)
                }
            }
        }
    }
}

@Composable
private fun LabeledText(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(label, fontSize = 10.sp, color = TextHint,
            fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp)
        Text(value, fontSize = 13.sp, color = TextPrimary)
    }
}
