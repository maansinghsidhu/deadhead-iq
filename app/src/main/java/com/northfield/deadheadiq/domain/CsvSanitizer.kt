package com.northfield.deadheadiq.domain

object CsvSanitizer {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_ROWS = 5000

    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val cleaned = raw.replace("\r\n", "\n")
        val firstNonSpace = cleaned.trimStart().firstOrNull()
        val neutralized = if (cleaned.isNotEmpty() &&
            (cleaned.first() in formulaTriggers || (firstNonSpace != null && firstNonSpace in formulaTriggers))
        ) {
            "'$cleaned"
        } else {
            cleaned
        }
        val needsQuotes = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun validateImportBytes(
        bytes: ByteArray,
        maxBytes: Int = MAX_IMPORT_BYTES,
    ): Result<String> {
        if (bytes.size > maxBytes) {
            return Result.failure(
                IllegalArgumentException("Import file exceeds maximum size of ${maxBytes / 1024} KB."),
            )
        }
        return Result.success(bytes.decodeToString())
    }

    fun parseCsvBounded(
        csvText: String,
        maxRows: Int = MAX_IMPORT_ROWS,
    ): Result<List<List<String>>> {
        val lines = csvText.lineSequence()
            .filter { it.isNotBlank() }
            .take(maxRows + 1)
            .toList()
        if (lines.size > maxRows) {
            return Result.failure(
                IllegalArgumentException("Import exceeds maximum limit of $maxRows rows."),
            )
        }
        val parsed = lines.map { line -> parseSingleLine(line) }
        return Result.success(parsed)
    }

    private fun parseSingleLine(line: String): List<String> {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var idx = 0
        while (idx < line.length) {
            val ch = line[idx]
            when {
                ch == '"' && inQuotes && idx + 1 < line.length && line[idx + 1] == '"' -> {
                    current.append('"')
                    idx++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    cells.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            idx++
        }
        cells.add(current.toString())
        return cells
    }
}
