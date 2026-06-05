package com.minlish.app.ui.screens.quiz

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.viewmodel.QuizUiState
import com.minlish.app.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    deckId: Long,
    onBack: () -> Unit,
    vm: QuizViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = { MinLishTopBar(title = "Quiz", onBack = onBack) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = Green500
                )
                state.questions.isEmpty() || (state.isFinished && state.questions.isEmpty()) -> {
                    EmptyState("📭", "Không đủ thẻ để Quiz",
                        "Cần ít nhất 2 thẻ trong bộ. Hãy thêm thêm thẻ!", Modifier.align(Alignment.Center))
                }
                state.isFinished -> QuizFinished(
                    score    = state.score,
                    total    = state.questions.size,
                    onRestart = vm::restart,
                    onBack    = onBack
                )
                else -> QuizQuestion(state = state, onAnswer = vm::answer, onNext = vm::next)
            }
        }
    }
}

// ─── Quiz question ────────────────────────────────────────────
@Composable
private fun QuizQuestion(
    state: QuizUiState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    val q = state.current ?: return

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Câu ${state.currentIndex + 1}/${state.questions.size}",
                fontSize = 13.sp, color = TextSecondary)
            Text("Điểm: ${state.score}", fontSize = 13.sp,
                color = Green600, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        MinLishProgressBar(state.progress)

        Spacer(Modifier.height(28.dp))

        // Word card
        MinLishCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier            = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nghĩa của từ nào sau đây?", fontSize = 12.sp,
                    color = TextHint, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text       = q.word.word,
                    fontSize   = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary,
                    textAlign  = TextAlign.Center
                )
                if (q.word.pronunciation.isNotBlank()) {
                    Text("/${q.word.pronunciation}/", fontSize = 13.sp, color = Teal400)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Answer choices
        q.choices.forEachIndexed { index, choice ->
            ChoiceItem(
                text       = choice,
                index      = index,
                isAnswered = state.isAnswered,
                selected   = state.selectedAnswer == index,
                isCorrect  = index == q.correctIndex,
                onClick    = { if (!state.isAnswered) onAnswer(index) }
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.weight(1f))

        // Next button
        if (state.isAnswered) {
            AnimatedVisibility(visible = true, enter = slideInVertically { it }) {
                GreenButton(
                    text     = if (state.currentIndex + 1 >= state.questions.size) "Xem kết quả" else "Câu tiếp theo →",
                    onClick  = onNext,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ─── Choice item ──────────────────────────────────────────────
@Composable
private fun ChoiceItem(
    text: String,
    index: Int,
    isAnswered: Boolean,
    selected: Boolean,
    isCorrect: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        !isAnswered -> White
        isCorrect   -> Easy.copy(alpha = 0.15f)
        selected    -> Hard.copy(alpha = 0.12f)
        else        -> White
    }
    val borderColor = when {
        !isAnswered -> Divider
        isCorrect   -> Easy
        selected    -> Hard
        else        -> Divider
    }
    val label = listOf("A", "B", "C", "D").getOrElse(index) { "" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = !isAnswered, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier         = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isCorrect && isAnswered) Easy else if (selected && !isCorrect && isAnswered) Hard else Green50),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                color = if (isAnswered && (isCorrect || selected)) White else Green600)
        }
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(1f))
    }
}

// ─── Quiz finished ────────────────────────────────────────────
@Composable
private fun QuizFinished(
    score: Int, total: Int,
    onRestart: () -> Unit, onBack: () -> Unit
) {
    val percent = if (total > 0) score * 100 / total else 0
    val emoji   = when {
        percent >= 90 -> "🏆"
        percent >= 70 -> "🎉"
        percent >= 50 -> "👍"
        else          -> "📖"
    }

    Column(
        modifier            = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("Kết quả Quiz", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Green700)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            StatBadge("Đúng", "$score", Green500)
            StatBadge("Sai", "${total - score}", Error)
            StatBadge("Tỉ lệ", "$percent%",
                if (percent >= 70) Green600 else Warning)
        }
        Spacer(Modifier.height(32.dp))
        GreenButton("Làm lại", onRestart, Modifier.fillMaxWidth(), icon = Icons.Default.Refresh)
        Spacer(Modifier.height(12.dp))
        OutlineGreenButton("Quay về", onBack, Modifier.fillMaxWidth())
    }
}
