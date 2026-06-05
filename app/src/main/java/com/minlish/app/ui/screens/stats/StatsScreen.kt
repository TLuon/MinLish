package com.minlish.app.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.repository.DeckRepository
import com.minlish.app.data.repository.WordRepository
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

// ─── ViewModel ────────────────────────────────────────────────
data class StatsUiState(
    val totalWords: Int    = 0,
    val learnedWords: Int  = 0,
    val masteredWords: Int = 0,
    val totalDue: Int      = 0,
    val totalDecks: Int    = 0,
    val newWords: Int      = 0       // chưa học lần nào
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val wordRepo: WordRepository,
    private val deckRepo: DeckRepository
) : ViewModel() {

    val state: StateFlow<StatsUiState> = combine(
        wordRepo.getTotalWordCount(),
        wordRepo.getLearnedWordCount(),
        wordRepo.getMasteredWordCount(),
        wordRepo.getTotalDueCount(),
        deckRepo.getAllDecks()
    ) { total, learned, mastered, due, decks ->
        StatsUiState(
            totalWords    = total,
            learnedWords  = learned,
            masteredWords = mastered,
            totalDue      = due,
            totalDecks    = decks.size,
            newWords      = total - learned
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())
}

// ─── Screen ───────────────────────────────────────────────────
@Composable
fun StatsScreen(
    onBack: () -> Unit,
    vm: StatsViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = { MinLishTopBar(title = "Thống kê", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier        = Modifier.fillMaxSize().padding(padding),
            contentPadding  = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Tổng quan ──────────────────────────────────────
            item {
                SectionHeader("TỔNG QUAN")
                MinLishCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BigStatItem("📚", "Bộ thẻ",  "${state.totalDecks}", Green500,
                                Modifier.weight(1f))
                            BigStatItem("📝", "Tổng từ", "${state.totalWords}", Teal400,
                                Modifier.weight(1f))
                        }
                    }
                }
            }

            // ── Tiến độ học ────────────────────────────────────
            item {
                SectionHeader("TIẾN ĐỘ HỌC")
                MinLishCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        ProgressRow(
                            label    = "Chưa học",
                            value    = state.newWords,
                            total    = state.totalWords,
                            color    = TextHint
                        )
                        ProgressRow(
                            label    = "Đang học",
                            value    = state.learnedWords,
                            total    = state.totalWords,
                            color    = Warning
                        )
                        ProgressRow(
                            label    = "Thành thạo",
                            value    = state.masteredWords,
                            total    = state.totalWords,
                            color    = Green500
                        )
                    }
                }
            }

            // ── Hôm nay ────────────────────────────────────────
            item {
                SectionHeader("HÔM NAY")
                MinLishCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        DueItem(
                            count = state.totalDue,
                            label = "Từ cần ôn",
                            color = if (state.totalDue > 0) Warning else Green500
                        )
                        Divider(modifier = Modifier.height(50.dp).width(1.dp), color = Divider)
                        DueItem(
                            count = state.masteredWords,
                            label = "Thành thạo",
                            color = Green600
                        )
                    }
                }
            }

            // ── Tỉ lệ hoàn thành ──────────────────────────────
            item {
                val completionRate = if (state.totalWords > 0)
                    state.masteredWords.toFloat() / state.totalWords else 0f

                SectionHeader("TỈ LỆ THÀNH THẠO")
                MinLishCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${state.masteredWords}/${state.totalWords} từ",
                                fontSize = 13.sp, color = TextSecondary)
                            Text("${"%.0f".format(completionRate * 100)}%",
                                fontWeight = FontWeight.Bold,
                                color = if (completionRate >= 0.7f) Green600 else Warning)
                        }
                        Spacer(Modifier.height(8.dp))
                        MinLishProgressBar(completionRate)
                    }
                }
            }
        }
    }
}

// ─── Sub-composables ──────────────────────────────────────────

@Composable
private fun BigStatItem(
    emoji: String, label: String, value: String,
    color: Color, modifier: Modifier = Modifier
) {
    Column(
        modifier            = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 28.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = color)
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
private fun ProgressRow(label: String, value: Int, total: Int, color: Color) {
    val fraction = if (total > 0) value.toFloat() / total else 0f
    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 13.sp, color = TextPrimary)
            Text("$value từ (${"%.0f".format(fraction * 100)}%)",
                fontSize = 13.sp, color = color, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress  = fraction,
            modifier  = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color     = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

@Composable
private fun DueItem(count: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", fontWeight = FontWeight.Bold, fontSize = 32.sp, color = color)
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}
