package com.minlish.app.ui.screens.addcard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minlish.app.ui.components.*
import com.minlish.app.ui.screens.deck.greenTextFieldColors
import com.minlish.app.ui.theme.*

@Composable
fun AddCardScreen(
    deckId: Long,
    wordId: Long?,
    onBack: () -> Unit,
    vm: AddCardViewModel = hiltViewModel()
) {
    val saved    by vm.saved.collectAsState()
    val editWord by vm.editWord.collectAsState()

    // Form fields
    var word          by remember { mutableStateOf("") }
    var pronunciation by remember { mutableStateOf("") }
    var meaning       by remember { mutableStateOf("") }
    var definition    by remember { mutableStateOf("") }
    var example       by remember { mutableStateOf("") }
    var notes         by remember { mutableStateOf("") }

    // Pre-fill khi edit
    LaunchedEffect(editWord) {
        editWord?.let {
            word          = it.word
            pronunciation = it.pronunciation
            meaning       = it.meaning
            definition    = it.definition
            example       = it.example
            notes         = it.notes
        }
    }

    LaunchedEffect(saved) { if (saved) onBack() }

    val isEdit  = wordId != null
    val isValid = word.isNotBlank() && meaning.isNotBlank()

    Scaffold(
        containerColor = Background,
        topBar = {
            MinLishTopBar(
                title  = if (isEdit) "Sửa thẻ" else "Thêm thẻ mới",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Thông tin bắt buộc ────────────────────────────
            SectionCard(title = "Thông tin chính") {
                MinLishTextField(
                    value    = word,
                    onChange = { word = it },
                    label    = "Từ vựng *",
                    hint     = "e.g. resilience"
                )
                MinLishTextField(
                    value    = pronunciation,
                    onChange = { pronunciation = it },
                    label    = "Phiên âm",
                    hint     = "e.g. rɪˈzɪliəns"
                )
                MinLishTextField(
                    value    = meaning,
                    onChange = { meaning = it },
                    label    = "Nghĩa tiếng Việt *",
                    hint     = "e.g. sự kiên cường"
                )
            }

            // ── Thông tin mở rộng ─────────────────────────────
            SectionCard(title = "Chi tiết (tuỳ chọn)") {
                MinLishTextField(
                    value    = definition,
                    onChange = { definition = it },
                    label    = "Định nghĩa tiếng Anh",
                    hint     = "e.g. the ability to recover quickly from difficulties",
                    maxLines = 3
                )
                MinLishTextField(
                    value    = example,
                    onChange = { example = it },
                    label    = "Câu ví dụ",
                    hint     = "e.g. She showed great resilience after the setback.",
                    maxLines = 3
                )
                MinLishTextField(
                    value    = notes,
                    onChange = { notes = it },
                    label    = "Ghi chú cá nhân",
                    hint     = "Viết thứ gì đó giúp bạn nhớ...",
                    maxLines = 3
                )
            }

            Spacer(Modifier.height(8.dp))

            GreenButton(
                text     = if (isEdit) "Cập nhật thẻ" else "Lưu thẻ",
                onClick  = {
                    vm.saveWord(word, pronunciation, meaning, definition, example, notes)
                },
                enabled  = isValid,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ─── Section card wrapper ─────────────────────────────────────
@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    MinLishCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text       = title,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 13.sp,
                color      = Green700,
                letterSpacing = 0.5.sp
            )
            content()
        }
    }
}

// ─── Text field helper ────────────────────────────────────────
@Composable
private fun MinLishTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    hint: String,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        label         = { Text(label, fontSize = 13.sp) },
        placeholder   = { Text(hint, fontSize = 13.sp, color = TextHint) },
        modifier      = Modifier.fillMaxWidth(),
        maxLines      = maxLines,
        shape         = RoundedCornerShape(10.dp),
        colors        = greenTextFieldColors()
    )
}
