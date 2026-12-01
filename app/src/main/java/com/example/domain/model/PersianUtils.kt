package com.example.domain.model

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun Long.toPersianDigits(): String = toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '0'..'9' -> sb.append(('۰'.code + (ch - '0')).toChar())
            ',' -> sb.append('،')
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun formatPersianNumber(value: Int): String {
    val formatted = "%,d".format(java.util.Locale.US, value)
    return formatted.toPersianDigits()
}

fun normalizePersianChar(ch: Char): Char = when (ch) {
    'ي' -> 'ی'
    'ك' -> 'ک'
    'ة' -> 'ه'
    'ؤ' -> 'و'
    'إ', 'أ' -> 'ا'
    else -> ch
}

fun normalizePersianWord(word: String): String =
    word.filter { !it.isWhitespace() && it != '\u200C' }
        .map { normalizePersianChar(it) }
        .joinToString("")
