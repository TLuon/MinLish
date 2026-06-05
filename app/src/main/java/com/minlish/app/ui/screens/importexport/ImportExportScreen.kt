package com.minlish.app.ui.screens.importexport

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.repository.WordRepository
import com.minlish.app.ui.components.*
import com.minlish.app.ui.theme.*
import com.minlish.app.utils.CsvExcelHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── ViewModel ────────────────────────────────────────────────
sealed class ImportExportEvent {
    data class Success(val msg: String) : ImportExportEvent()
    data class Error(val msg: String)   : ImportExportEvent()
}

@HiltViewModel
class ImportExportViewModel @Inject constructor(
    private val wordRepo: WordRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val ctx: Context
) : ViewModel() {

    private val deckId: Long = savedStateHandle["deckId"] ?: 0L

    private val _event = MutableSharedFlow<ImportExportEvent>()
    val event: SharedFlow<ImportExportEvent> = _event.asSharedFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun importFile(uri: Uri, isExcel: Boolean) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val words = if (isExcel)
                    CsvExcelHelper.importExcel(ctx, uri)
                else
                    CsvExcelHelper.importCsv(ctx, uri)

                if (words.isEmpty()) {
                    _event.emit(ImportExportEvent.Error("File không có dữ liệu hoặc sai định dạng"))
                } else {
                    wordRepo.importWords(words, deckId)
                    _event.emit(ImportExportEvent.Success("Đã nhập ${words.size} từ thành công!"))
                }
            } catch (e: Exception) {
                _event.emit(ImportExportEvent.Error("Lỗi khi đọc file: ${e.message}"))
            } finally {
                _loading.value = false
            }
        }
    }

    fun exportCsv(onFileReady: (Uri) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val words = wordRepo.getWordsForExport(deckId)
                if (words.isEmpty()) {
                    _event.emit(ImportExportEvent.Error("Bộ thẻ này chưa có từ vựng nào"))
                    return@launch
                }
                val file = CsvExcelHelper.exportCsv(ctx, words, "minlish_deck")
                val uri  = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                onFileReady(uri)
                _event.emit(ImportExportEvent.Success("Đã xuất ${words.size} từ ra file CSV"))
            } catch (e: Exception) {
                _event.emit(ImportExportEvent.Error("Lỗi khi xuất CSV: ${e.message}"))
            } finally {
                _loading.value = false
            }
        }
    }

    fun exportExcel(onFileReady: (Uri) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val words = wordRepo.getWordsForExport(deckId)
                if (words.isEmpty()) {
                    _event.emit(ImportExportEvent.Error("Bộ thẻ này chưa có từ vựng nào"))
                    return@launch
                }
                val file = CsvExcelHelper.exportExcel(ctx, words, "minlish_deck")
                val uri  = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                onFileReady(uri)
                _event.emit(ImportExportEvent.Success("Đã xuất ${words.size} từ ra file Excel"))
            } catch (e: Exception) {
                _event.emit(ImportExportEvent.Error("Lỗi khi xuất Excel: ${e.message}"))
            } finally {
                _loading.value = false
            }
        }
    }
}

// ─── Screen ───────────────────────────────────────────────────
@Composable
fun ImportExportScreen(
    deckId: Long,
    onBack: () -> Unit,
    vm: ImportExportViewModel = hiltViewModel()
) {
    val ctx     = LocalContext.current
    val loading by vm.loading.collectAsState()
    var snackMsg by remember { mutableStateOf<String?>(null) }
    var isError  by remember { mutableStateOf(false) }

    val snackState = remember { SnackbarHostState() }

    // Share file intent
    fun shareFile(uri: Uri, mimeType: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type    = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(intent, "Xuất file"))
    }

    // File pickers
    val csvPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { vm.importFile(it, isExcel = false) } }

    val excelPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { vm.importFile(it, isExcel = true) } }

    // Collect events
    LaunchedEffect(Unit) {
        vm.event.collect { ev ->
            when (ev) {
                is ImportExportEvent.Success -> snackState.showSnackbar(ev.msg)
                is ImportExportEvent.Error   -> snackState.showSnackbar("❌ ${ev.msg}")
            }
        }
    }

    Scaffold(
        containerColor  = Background,
        topBar          = { MinLishTopBar(title = "Import / Export", onBack = onBack) },
        snackbarHost    = { SnackbarHost(snackState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Format guide
            FormatGuideCard()

            // ── IMPORT ────────────────────────────────────────
            SectionHeader("NHẬP DỮ LIỆU")
            MinLishCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionRow(
                        icon    = Icons.Default.TableChart,
                        label   = "Nhập từ CSV",
                        desc    = "Chọn file .csv đã định dạng",
                        onClick = { csvPicker.launch("text/*") }
                    )
                    Divider(color = Divider)
                    ActionRow(
                        icon    = Icons.Default.GridOn,
                        label   = "Nhập từ Excel",
                        desc    = "Chọn file .xlsx",
                        onClick = { excelPicker.launch("application/*") }
                    )
                }
            }

            // ── EXPORT ────────────────────────────────────────
            SectionHeader("XUẤT DỮ LIỆU")
            MinLishCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionRow(
                        icon    = Icons.Default.FileDownload,
                        label   = "Xuất ra CSV",
                        desc    = "Chia sẻ hoặc backup dạng .csv",
                        onClick = {
                            vm.exportCsv { uri -> shareFile(uri, "text/csv") }
                        }
                    )
                    Divider(color = Divider)
                    ActionRow(
                        icon    = Icons.Default.FileDownload,
                        label   = "Xuất ra Excel",
                        desc    = "Chia sẻ hoặc backup dạng .xlsx",
                        onClick = {
                            vm.exportExcel { uri ->
                                shareFile(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                            }
                        }
                    )
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    modifier   = Modifier.fillMaxWidth(),
                    color      = Green500,
                    trackColor = Green100
                )
            }
        }
    }
}

// ─── Format guide ─────────────────────────────────────────────
@Composable
private fun FormatGuideCard() {
    MinLishCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("📋 Định dạng file", fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp, color = Green700)
            Spacer(Modifier.height(8.dp))
            Text(
                "Cột theo thứ tự:\nword | pronunciation | meaning | definition | example | notes",
                fontSize = 12.sp, color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Hàng đầu tiên có thể là tiêu đề hoặc dữ liệu đều được.",
                fontSize = 11.sp, color = TextHint
            )
        }
    }
}

// ─── Action row ───────────────────────────────────────────────
@Composable
private fun ActionRow(
    icon: ImageVector,
    label: String,
    desc: String,
    onClick: () -> Unit
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Green500,
            modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(desc, fontSize = 12.sp, color = TextSecondary)
        }
        IconButton(onClick = onClick) {
            Icon(Icons.Default.ChevronRight, null, tint = Green400)
        }
    }
}
