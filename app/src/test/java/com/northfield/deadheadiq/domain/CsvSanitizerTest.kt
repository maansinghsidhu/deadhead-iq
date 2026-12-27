package com.northfield.deadheadiq.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CsvSanitizerTest {
    @Test
    fun `escapeCell neutralizes formula injection prefixes cleanly without double-quoting bug`() {
        assertThat(CsvSanitizer.escapeCell("=SUM(A1:A2)")).isEqualTo("'=SUM(A1:A2)")
        assertThat(CsvSanitizer.escapeCell("+1234")).isEqualTo("'+1234")
        assertThat(CsvSanitizer.escapeCell("-29.64")).isEqualTo("'-29.64")
        assertThat(CsvSanitizer.escapeCell("@cmd")).isEqualTo("'@cmd")
        assertThat(CsvSanitizer.escapeCell("\tcmd")).isEqualTo("'\tcmd")
        assertThat(CsvSanitizer.escapeCell(" =1+1")).isEqualTo("' =1+1")
    }

    @Test
    fun `escapeCell quotes commas and double quotes properly`() {
        assertThat(CsvSanitizer.escapeCell("Dallas, TX")).isEqualTo("\"Dallas, TX\"")
        assertThat(CsvSanitizer.escapeCell("=HYPERLINK(\"http://x\",\"y\")"))
            .isEqualTo("\"'=HYPERLINK(\"\"http://x\"\",\"\"y\"\")\"")
    }

    @Test
    fun `validateImportBytes and parseCsvBounded enforce size and row limits`() {
        val oversized = ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1)
        assertThat(CsvSanitizer.validateImportBytes(oversized).isFailure).isTrue()

        val tooManyRows = (1..(CsvSanitizer.MAX_IMPORT_ROWS + 1)).joinToString("\n") { "TX,$it,10" }
        assertThat(CsvSanitizer.parseCsvBounded(tooManyRows).isFailure).isTrue()
    }
}
