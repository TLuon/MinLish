package com.minlish.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
// @HiltViewModel là annotation để Hilt tự động tạo và inject dependency vào ViewModel, thay vì phải viết ViewModelFactory thủ công. Mỗi màn hình gọi hiltViewModel() thì Hilt tìm đúng class ViewModel tương ứng, tạo instance, inject đủ dependency vào rồi trả về — tất cả tự động.
import com.minlish.app.data.entity.Deck
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.viewmodel.HomeViewModel

@Composable
fun HomeScreen( // hàm chính
    onGoToDecks: () -> Unit, // gọi hàm không tham số, không return khi user click vào "bộ thẻ"
    onGoToStats: () -> Unit,// gọi hàm không tham số, không return khi user click vào "thống kê"
    onStartReview: (Long) -> Unit, // gọi hàm nhận 1 tham số long ( deckID), không return khi ôn tập
    vm: HomeViewModel = hiltViewModel() // gọi viewmodel mặc định tạo auto, chấp nhận chỉnh sửa khi user sửa
) {
    val state by vm.uiState.collectAsState()
//    val state
//    Biến local để lưu trữ state
//            by
//    Delegate - giao quyền quản lý cho collectAsState()
//    vm.uiState
//    StateFlow từ ViewModel chứa dữ liệu: totalWords, learnedWords...
//    .collectAsState()
//    Chuyển Flow → State (để Compose có thể tự cập nhật UI)

    Scaffold(
        containerColor = Background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Green700, Green500))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text("MinLish 🌿", color = White,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Học từ vựng mỗi ngày", color = White.copy(alpha = 0.85f),
                        fontSize = 13.sp)
                }
                IconButton(
                    onClick  = onGoToStats,
                    modifier = Modifier.align(Alignment.CenterEnd) // căn chỉnh
                ) {
                    Icon(Icons.Default.BarChart, contentDescription = "Thống kê", tint = White)
                } // button bên trên cùng phải có icon thống kê
            }
        }
    ) { padding ->
        LazyColumn(
            modifier            = Modifier.fillMaxSize().padding(padding),
            contentPadding      = PaddingValues(bottom = 24.dp), // padding bottom = 24dp
            verticalArrangement = Arrangement.spacedBy(12.dp) // cách nhau 12dp
        ) {
            // ── Ôn hôm nay banner ────────────────────────────────
            item {
                if (state.totalDue > 0) {
                    DueBanner( // hiển thị banner nếu có từ cần ôn
                        count    = state.totalDue,   // truyển tham số vào banner, có gọi hàm ở file sau
                        onClick  = {
                            // Ôn tất cả deck – dùng id=0 để FlashcardScreen xử lý
                            onStartReview(0L) // gọi tới onstartreview ở file trước
                        }
                    )
                }
            }

            // ── Thống kê nhanh ────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader("TỔNG QUAN")
                Row(
                    modifier            = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBadge("Tổng từ",   "${state.totalWords}",    Green500,
                        modifier = Modifier.weight(1f))
                    StatBadge("Đã học",    "${state.learnedWords}",  Teal400,
                        modifier = Modifier.weight(1f))
                    StatBadge("Thành thạo","${state.masteredWords}", Green700,
                        modifier = Modifier.weight(1f))
                }
            }

            // ── Deck gần đây ──────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader("BỘ THẺ GẦN ĐÂY")
                    TextButton(onClick = onGoToDecks) {
                        Text("Xem tất cả", color = Green600, fontSize = 13.sp)
                    }
                }
            }

            if (state.recentDecks.isEmpty()) {
                item {
                    EmptyState(
                        emoji    = "📚",
                        title    = "Chưa có bộ thẻ nào",
                        subtitle = "Tạo bộ thẻ đầu tiên để bắt đầu học!"
                    )
                }
            } else {
                items(state.recentDecks) { deck ->
                    RecentDeckCard(
                        deck    = deck,
                        onClick = { onStartReview(deck.id) }
                    )
                }
            }

            // ── Quick actions ─────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader("HÀNH ĐỘNG NHANH")
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        emoji   = "📖",
                        label   = "Bộ thẻ",
                        onClick = onGoToDecks,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        emoji   = "📊",
                        label   = "Thống kê",
                        onClick = onGoToStats,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ─── Sub-composables ──────────────────────────────────────────

@Composable // đánh dấu là hàm UI composable
private fun DueBanner(count: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Green500, Teal400)))
            .padding(20.dp)
    ) {
        Column {
            Text("⏰ Đến giờ ôn tập!", color = White,
                fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Bạn có $count từ cần ôn hôm nay", color = White.copy(alpha = 0.9f),
                fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onClick,
                shape   = RoundedCornerShape(10.dp),
                colors  = ButtonDefaults.buttonColors(
                    containerColor = White,
                    contentColor   = Green700
                )
            ) {
                Text("Bắt đầu ôn", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier) { // modifier mặc định, có thể override
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(vertical = 12.dp)
    ) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = color)
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
private fun RecentDeckCard(deck: Deck, onClick: () -> Unit) {
    MinLishCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick  = onClick
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier          = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Green100),
                contentAlignment  = Alignment.Center
            ) {
                Text("📚", fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(deck.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                if (deck.description.isNotBlank())
                    Text(deck.description, color = TextSecondary, fontSize = 12.sp,
                        maxLines = 1)
            }
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Green500)
        }
    }
}

@Composable
private fun QuickActionCard(
    emoji: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    MinLishCard(modifier = modifier, onClick = onClick, elevation = 1.dp) {
        Column(
            modifier            = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(label, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}
