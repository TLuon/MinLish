package com.minlish.app.utils

import android.content.Context
import android.net.Uri
import com.minlish.app.data.entity.Word
import com.opencsv.CSVReader
import com.opencsv.CSVWriter
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object CsvExcelHelper {

    private val CSV_HEADER = arrayOf(
        "word", "pronunciation", "meaning", "definition", "example", "notes"
    )

    // ══════════════════════════════════════════════════════════
    //  IMPORT CSV
    // ══════════════════════════════════════════════════════════

    fun importCsv(context: Context, uri: Uri): List<Word> {
        val words = mutableListOf<Word>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            CSVReader(InputStreamReader(stream)).use { reader ->
                val rows = reader.readAll()
                val dataRows = if (rows.firstOrNull()?.firstOrNull()
                        ?.equals("word", true) == true
                ) rows.drop(1) else rows
                for (row in dataRows) {
                    if (row.isEmpty() || row[0].isBlank()) continue
                    words += Word(
                        deckId        = 0L,
                        word          = row.getOrElse(0) { "" }.trim(),
                        pronunciation = row.getOrElse(1) { "" }.trim(),
                        meaning       = row.getOrElse(2) { "" }.trim(),
                        definition    = row.getOrElse(3) { "" }.trim(),
                        example       = row.getOrElse(4) { "" }.trim(),
                        notes         = row.getOrElse(5) { "" }.trim(),
                    )
                }
            }
        }
        return words
    }

    // ══════════════════════════════════════════════════════════
    //  IMPORT EXCEL (.xlsx) — đọc XML thủ công từ ZIP
    // ══════════════════════════════════════════════════════════

    fun importExcel(context: Context, uri: Uri): List<Word> {
        val words = mutableListOf<Word>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val zipInput = ZipInputStream(BufferedInputStream(stream))
            var entry: ZipEntry?

            // Bước 1: Tìm shared strings (bảng chuỗi chung của xlsx)
            val sharedStrings = mutableListOf<String>()
            val sheetsXml     = mutableMapOf<String, ByteArray>()

            // Đọc hết các entry trong zip
            val allEntries = mutableMapOf<String, ByteArray>()
            while (zipInput.nextEntry.also { entry = it } != null) {
                val name = entry!!.name
                allEntries[name] = zipInput.readBytes()
                zipInput.closeEntry()
            }
            zipInput.close()

            // Parse sharedStrings.xml
            val ssBytes = allEntries["xl/sharedStrings.xml"]
            if (ssBytes != null) {
                val ssXml = String(ssBytes, Charsets.UTF_8)
                // Lấy nội dung <t>...</t>
                val tPattern = Regex("<t(?:\\s[^>]*)?>([^<]*)</t>")
                tPattern.findAll(ssXml).forEach { m ->
                    sharedStrings.add(m.groupValues[1].xmlUnescape())
                }
            }

            // Parse sheet1.xml
            val sheetBytes = allEntries["xl/worksheets/sheet1.xml"] ?: return@use
            val sheetXml   = String(sheetBytes, Charsets.UTF_8)

            // Lấy từng <row>
            val rowPattern = Regex("<row[^>]*>(.*?)</row>", RegexOption.DOT_MATCHES_ALL)
            val cellPattern = Regex("<c r=\"([A-Z]+)\\d+\"([^>]*)>(.*?)</c>", RegexOption.DOT_MATCHES_ALL)
            val valPattern  = Regex("<v>([^<]*)</v>")

            var isFirstRow = true
            rowPattern.findAll(sheetXml).forEach rowLoop@{ rowMatch ->
                val rowContent = rowMatch.groupValues[1]
                val cells = mutableMapOf<Int, String>() // col index -> value

                cellPattern.findAll(rowContent).forEach { cellMatch ->
                    val col     = colLetterToIndex(cellMatch.groupValues[1])
                    val attrs   = cellMatch.groupValues[2]
                    val inner   = cellMatch.groupValues[3]
                    val rawVal  = valPattern.find(inner)?.groupValues?.get(1) ?: ""
                    val isShared = attrs.contains("t=\"s\"")
                    val value   = if (isShared) {
                        val idx = rawVal.toIntOrNull() ?: -1
                        if (idx >= 0 && idx < sharedStrings.size) sharedStrings[idx] else ""
                    } else rawVal
                    cells[col] = value
                }

                val col0 = cells[0] ?: ""
                // Bỏ header
                if (isFirstRow && col0.equals("word", true)) {
                    isFirstRow = false
                    return@rowLoop
                }
                isFirstRow = false
                if (col0.isBlank()) return@rowLoop

                words += Word(
                    deckId        = 0L,
                    word          = cells[0] ?: "",
                    pronunciation = cells[1] ?: "",
                    meaning       = cells[2] ?: "",
                    definition    = cells[3] ?: "",
                    example       = cells[4] ?: "",
                    notes         = cells[5] ?: "",
                )
            }
        }
        return words
    }

    /** Chuyển tên cột Excel (A, B, ... Z, AA, AB...) sang index 0-based */
    private fun colLetterToIndex(letters: String): Int {
        var result = 0
        for (ch in letters) {
            result = result * 26 + (ch - 'A' + 1)
        }
        return result - 1
    }

    private fun String.xmlUnescape() = this
        .replace("&amp;",  "&")
        .replace("&lt;",   "<")
        .replace("&gt;",   ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")

    // ══════════════════════════════════════════════════════════
    //  EXPORT CSV
    // ══════════════════════════════════════════════════════════

    fun exportCsv(context: Context, words: List<Word>, deckName: String): File {
        val file = File(context.cacheDir, "${deckName}_export.csv")
        CSVWriter(FileWriter(file)).use { writer ->
            writer.writeNext(CSV_HEADER)
            words.forEach { w ->
                writer.writeNext(arrayOf(
                    w.word, w.pronunciation, w.meaning,
                    w.definition, w.example, w.notes
                ))
            }
        }
        return file
    }

    // ══════════════════════════════════════════════════════════
    //  EXPORT EXCEL (.xlsx) — tạo ZIP chứa XML thủ công
    // ══════════════════════════════════════════════════════════

    fun exportExcel(context: Context, words: List<Word>, deckName: String): File {
        val file = File(context.cacheDir, "${deckName}_export.xlsx")
        FileOutputStream(file).use { fos ->
            ZipOutputStream(BufferedOutputStream(fos)).use { zip ->

                // ── [Content_Types].xml ───────────────────────
                zip.putEntry("[Content_Types].xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                      <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                      <Default Extension="xml"  ContentType="application/xml"/>
                      <Override PartName="/xl/workbook.xml"
                        ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                      <Override PartName="/xl/worksheets/sheet1.xml"
                        ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                      <Override PartName="/xl/sharedStrings.xml"
                        ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"/>
                      <Override PartName="/xl/styles.xml"
                        ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                    </Types>
                """.trimIndent())

                // ── _rels/.rels ───────────────────────────────
                zip.putEntry("_rels/.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                      <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument"
                        Target="xl/workbook.xml"/>
                    </Relationships>
                """.trimIndent())

                // ── xl/workbook.xml ───────────────────────────
                zip.putEntry("xl/workbook.xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                      xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                      <sheets>
                        <sheet name="${deckName.take(31).xmlEscape()}" sheetId="1" r:id="rId1"/>
                      </sheets>
                    </workbook>
                """.trimIndent())

                // ── xl/_rels/workbook.xml.rels ─────────────────
                zip.putEntry("xl/_rels/workbook.xml.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                      <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"
                        Target="worksheets/sheet1.xml"/>
                      <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings"
                        Target="sharedStrings.xml"/>
                      <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles"
                        Target="styles.xml"/>
                    </Relationships>
                """.trimIndent())

                // ── xl/styles.xml (bold header style) ─────────
                zip.putEntry("xl/styles.xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                      <fonts>
                        <font><sz val="11"/><name val="Calibri"/></font>
                        <font><b/><sz val="11"/><name val="Calibri"/></font>
                      </fonts>
                      <fills>
                        <fill><patternFill patternType="none"/></fill>
                        <fill><patternFill patternType="gray125"/></fill>
                      </fills>
                      <borders><border><left/><right/><top/><bottom/><diagonal/></border></borders>
                      <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
                      <cellXfs>
                        <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                        <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0"/>
                      </cellXfs>
                    </styleSheet>
                """.trimIndent())

                // ── Build shared strings table ─────────────────
                val allStrings = mutableListOf<String>()
                fun addStr(s: String): Int {
                    val idx = allStrings.indexOf(s)
                    if (idx >= 0) return idx
                    allStrings.add(s)
                    return allStrings.size - 1
                }

                // Header strings
                CSV_HEADER.forEach { addStr(it) }
                // Data strings
                words.forEach { w ->
                    listOf(w.word, w.pronunciation, w.meaning,
                        w.definition, w.example, w.notes).forEach { addStr(it) }
                }

                // ── xl/sharedStrings.xml ──────────────────────
                val ssXml = buildString {
                    append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                    append("""<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" count="${allStrings.size}" uniqueCount="${allStrings.size}">""")
                    allStrings.forEach { s ->
                        append("<si><t xml:space=\"preserve\">${s.xmlEscape()}</t></si>")
                    }
                    append("</sst>")
                }
                zip.putEntry("xl/sharedStrings.xml", ssXml)

                // ── xl/worksheets/sheet1.xml ──────────────────
                val sheetXml = buildString {
                    append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                    append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
                    append("""<cols>""")
                    append("""<col min="1" max="1" width="20" customWidth="1"/>""")
                    append("""<col min="2" max="2" width="15" customWidth="1"/>""")
                    append("""<col min="3" max="3" width="25" customWidth="1"/>""")
                    append("""<col min="4" max="4" width="35" customWidth="1"/>""")
                    append("""<col min="5" max="5" width="40" customWidth="1"/>""")
                    append("""<col min="6" max="6" width="25" customWidth="1"/>""")
                    append("""</cols>""")
                    append("<sheetData>")

                    // Header row — style="1" = bold
                    append("""<row r="1">""")
                    CSV_HEADER.forEachIndexed { col, title ->
                        val colLetter = indexToColLetter(col)
                        val strIdx    = allStrings.indexOf(title)
                        append("""<c r="$colLetter${1}" t="s" s="1"><v>$strIdx</v></c>""")
                    }
                    append("</row>")

                    // Data rows
                    words.forEachIndexed { rowIdx, w ->
                        val rowNum = rowIdx + 2
                        append("""<row r="$rowNum">""")
                        listOf(w.word, w.pronunciation, w.meaning, w.definition, w.example, w.notes)
                            .forEachIndexed { col, value ->
                                val colLetter = indexToColLetter(col)
                                val strIdx    = allStrings.indexOf(value)
                                append("""<c r="$colLetter$rowNum" t="s"><v>$strIdx</v></c>""")
                            }
                        append("</row>")
                    }

                    append("</sheetData></worksheet>")
                }
                zip.putEntry("xl/worksheets/sheet1.xml", sheetXml)
            }
        }
        return file
    }

    /** 0→A, 1→B, 25→Z, 26→AA ... */
    private fun indexToColLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        do {
            sb.insert(0, ('A' + n % 26))
            n = n / 26 - 1
        } while (n >= 0)
        return sb.toString()
    }

    private fun String.xmlEscape() = this
        .replace("&",  "&amp;")
        .replace("<",  "&lt;")
        .replace(">",  "&gt;")
        .replace("\"", "&quot;")
        .replace("'",  "&apos;")

    private fun ZipOutputStream.putEntry(name: String, content: String) {
        putNextEntry(ZipEntry(name))
        write(content.toByteArray(Charsets.UTF_8))
        closeEntry()
    }
}