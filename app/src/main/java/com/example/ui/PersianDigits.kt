package com.example.ui

private const val PERSIAN_DIGITS = "۰۱۲۳۴۵۶۷۸۹"

private fun Char.isLatinLetter(): Boolean = this in 'a'..'z' || this in 'A'..'Z'

/**
 * Converts Latin digits to Persian digits, except digits that are part of chess
 * notation such as squares and moves (e.g. e4, f7f8, Qxh7, a1a8).
 */
fun String.toPersianDigits(): String {
    if (isEmpty()) return this
    val sb = StringBuilder(length)
    for (i in indices) {
        val ch = this[i]
        if (ch in '0'..'9') {
            val prev = if (i > 0) this[i - 1] else null
            val next = if (i + 1 < length) this[i + 1] else null
            val isChessNotation = (prev != null && prev.isLatinLetter()) ||
                (next != null && next.isLatinLetter())
            if (isChessNotation) {
                sb.append(ch)
            } else {
                sb.append(PERSIAN_DIGITS[ch - '0'])
            }
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}
