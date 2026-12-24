package org.dsqrwym.shared.util.formatter

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import io.michaelrocks.libphonenumber.kotlin.PhoneNumberUtil

const val WILD: Char = 'N'
const val WAIT: Char = ';'
const val PAUSE: Char = ','

class PhoneNumberOutputTransformation(
    phoneNumberUtil: PhoneNumberUtil,
    private val countryCode: String,
) : OutputTransformation {

    private val phoneNumberFormatter = phoneNumberUtil.getAsYouTypeFormatter(countryCode)

    override fun TextFieldBuffer.transformOutput() {
        val raw = asCharSequence().toString()
        if (raw.isEmpty()) return
        val formatted = runCatching { format(raw) }.getOrNull().orEmpty()
        if (formatted.isEmpty() || formatted == raw) return
        if (raw.all { isNonSeparator(it) }) {
            val insertions = computeInsertions(raw, formatted)
            if (insertions != null) {
                for ((index, text) in insertions.asReversed()) {
                    insert(index, text)
                }
                return
            }
        }
        // 用户粘贴了带分隔符的号码等复杂场景：直接显示格式化后的号码，底层 TextFieldState 仍保留原始输入。
        replace(0, length, formatted)
    }

    private fun format(raw: String): String {
        phoneNumberFormatter.clear()
        var formatted = ""
        for (char in raw) {
            if (isNonSeparator(char)) {
                formatted = phoneNumberFormatter.inputDigit(char)
            }
        }
        return formatted
    }

    /**
     * 计算为展示格式化号码需要在原始文本中插入的分隔符位置。
     * 返回的 index 是原始文本中的插入位置（0..raw.length），按插入位置升序排列。
     * 若 formatted 无法与 raw 中的字符按顺序一一对应，则返回 null。
     */
    private fun computeInsertions(raw: String, formatted: String): List<Pair<Int, String>>? {
        val insertions = mutableListOf<Pair<Int, String>>()
        var rawIndex = 0
        var formattedIndex = 0
        var pendingSeparators = StringBuilder()
        while (formattedIndex < formatted.length) {
            val formattedChar = formatted[formattedIndex]
            if (rawIndex < raw.length && formattedChar == raw[rawIndex]) {
                if (pendingSeparators.isNotEmpty()) {
                    insertions += rawIndex to pendingSeparators.toString()
                    pendingSeparators = StringBuilder()
                }
                rawIndex++
                formattedIndex++
            } else if (formattedChar !in raw) {
                pendingSeparators.append(formattedChar)
                formattedIndex++
            } else {
                return null
            }
        }
        if (pendingSeparators.isNotEmpty()) {
            insertions += raw.length to pendingSeparators.toString()
        }
        return if (rawIndex == raw.length) insertions else null
    }

    private fun isNonSeparator(c: Char): Boolean {
        return (c in '0'..'9') || c == '*' || c == '#' || c == '+' || c == WILD || c == WAIT || c == PAUSE
    }
}
