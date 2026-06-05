package com.minlish.app.ui.screens.flashcard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.viewmodel.FlashcardViewModel

@Composable
fun FlashcardScreen(
    deckId: Long,
    onBack: () -> Unit,
    vm: FlashcardViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = {
            MinLishTopBar(title = "Ôn thẻ", onBack = onBack)
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color    = Green500
                    )
                }
                state.isFinished || state.cards.isEmpty() -> {
                    FinishedView(
                        reviewed = state.reviewedCount,
                        total    = state.cards.size,
                        onRestart = vm::restart,
                        onBack    = onBack
                    )
                }
                else -> {
                    FlashcardContent(
                        state  = state,
                        onFlip = vm::flip,
                        onRate = vm::rate
                    )
                }
            }
        }
    }
}

// ─── Main card content ────────────────────────────────────────
@Composable
private fun FlashcardContent(
    state: com.minlish.app.viewmodel.FlashcardUiState,
    onFlip: () -> Unit,
    onRate: (Int) -> Unit
) {
    val card = state.currentCard ?: return

    Column(
        modifier            = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress
        Spacer(Modifier.height(8.dp))
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                "${state.currentIndex + 1} / ${state.cards.size}",
                fontSize = 13.sp, color = TextSecondary
            )
            Text(
                "${"%.0f".format(state.progress * 100)}%",
                fontSize = 13.sp, color = Green600, fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        MinLishProgressBar(progress = state.progress)

        Spacer(Modifier.height(24.dp))

        // ── Flip card ─────────────────────────────────────────
        FlipCard(
            isFlipped = state.isFlipped,
            onClick   = onFlip,
            front = {
                CardFace(
                    topLabel  = "TỪ VỰNG",
                    mainText  = card.word,
                    subText   = if (card.pronunciation.isNotBlank()) "/${card.pronunciation}/" else "",
                    hint      = "Nhấn để xem nghĩa",
                    bgColor   = White
                )
            },
            back = {
                CardFace(
                    topLabel  = "NGHĨA",
                    mainText  = card.meaning,
                    subText   = card.definition,
                    hint      = if (card.example.isNotBlank()) "💬 ${card.example}" else "",
                    bgColor   = Green50
                )
            }
        )

        Spacer(Modifier.height(24.dp))

        // ── Rating buttons (chỉ hiện khi lật rồi) ────────────
        if (state.isFlipped) {
            Text(
                "Bạn nhớ tốt không?",
                fontWeight = FontWeight.SemiBold,
                fontSize   = 15.sp,
                color      = TextPrimary
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RatingButton("😵 Quên", Error,   { onRate(2) }, Modifier.weight(1f))
                RatingButton("😤 Khó",  Warning, { onRate(3) }, Modifier.weight(1f))
                RatingButton("😊 Dễ",   Green500,{ onRate(5) }, Modifier.weight(1f))
            }
        } else {
            Text(
                "Nhấn vào thẻ để lật",
                color    = TextHint,
                fontSize = 13.sp
            )
        }
    }
}

// ─── Flip card animation ──────────────────────────────────────
@Composable
private fun FlipCard(
    isFlipped: Boolean,
    onClick: () -> Unit,
    front: @Composable () -> Unit,
    back: @Composable () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue    = if (isFlipped) 180f else 0f,
        animationSpec  = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label          = "flip"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        if (rotation <= 90f) front() else {
            Box(modifier = Modifier.graphicsLayer { rotationY = 180f }.fillMaxSize()) {
                back()
            }
        }
    }
}

// ─── Card face template ───────────────────────────────────────
@Composable
private fun CardFace(
    topLabel: String,
    mainText: String,
    subText: String,
    hint: String,
    bgColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text      = topLabel,
                fontSize  = 10.sp,
                color     = TextHint,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text      = mainText,
                fontSize  = 28.sp,
                fontWeight = FontWeight.Bold,
                color     = TextPrimary,
                textAlign = TextAlign.Center
            )
            if (subText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(subText, fontSize = 15.sp, color = Teal400, textAlign = TextAlign.Center)
            }
            if (hint.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Text(hint, fontSize = 12.sp, color = TextHint, textAlign = TextAlign.Center)
            }
        }
    }
}

// ─── Finished view ────────────────────────────────────────────
@Composable
private fun FinishedView(
    reviewed: Int,
    total: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier            = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("Hoàn thành!", fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Green700)
        Spacer(Modifier.height(8.dp))
        Text(
            if (total == 0) "Hôm nay không có thẻ nào cần ôn 😌"
            else "Bạn đã ôn $reviewed thẻ. Tốt lắm!",
            color     = TextSecondary,
            fontSize  = 15.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        if (total > 0) {
            GreenButton("Ôn lại", onRestart, Modifier.fillMaxWidth(), icon = Icons.Default.Refresh)
            Spacer(Modifier.height(12.dp))
        }
        OutlineGreenButton("Về trang trước", onBack, Modifier.fillMaxWidth())
    }
}
