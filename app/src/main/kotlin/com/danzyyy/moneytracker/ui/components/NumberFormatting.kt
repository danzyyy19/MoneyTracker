package com.danzyyy.moneytracker.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

fun sanitizeNumericInput(
    raw: String,
    allowNegative: Boolean = false,
    maxDigits: Int = 14
): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder(raw.length)
    var hasLeadingMinus = false
    var digitsCount = 0
    for (i in raw.indices) {
        val ch = raw[i]
        if (allowNegative && ch == '-' && sb.isEmpty() && !hasLeadingMinus) {
            hasLeadingMinus = true
            sb.append('-')
        } else if (ch in '0'..'9' && digitsCount < maxDigits) {
            sb.append(ch)
            digitsCount++
        }
    }
    return sb.toString()
}

fun sanitizeDecimalInput(raw: String, maxDigitsBeforeDot: Int = 3, maxDecimals: Int = 2): String {
    if (raw.isEmpty()) return ""
    val normalized = raw.replace(',', '.')
    val sb = StringBuilder(normalized.length)
    var seenDot = false
    var beforeCount = 0
    var afterCount = 0
    for (ch in normalized) {
        when {
            ch in '0'..'9' && !seenDot && beforeCount < maxDigitsBeforeDot -> {
                sb.append(ch)
                beforeCount++
            }
            ch in '0'..'9' && seenDot && afterCount < maxDecimals -> {
                sb.append(ch)
                afterCount++
            }
            ch == '.' && !seenDot -> {
                if (sb.isEmpty()) {
                    sb.append('0')
                    beforeCount = 1
                }
                sb.append('.')
                seenDot = true
            }
        }
    }
    return sb.toString()
}

class ThousandSeparatorTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val orig = text.text
        if (orig.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val startDigit = if (orig.startsWith('-')) 1 else 0
        val out = StringBuilder(orig.length + 5)
        val origToTrans = IntArray(orig.length + 1)
        val transToOrigList = ArrayList<Int>(orig.length + 6)

        for (i in orig.indices) {
            if (i > startDigit) {
                val posFromRight = orig.length - i
                val isDigitBlockBoundary = posFromRight > 0 && posFromRight % 3 == 0 && orig[i] in '0'..'9'
                if (isDigitBlockBoundary) {
                    transToOrigList.add(i)
                    out.append('.')
                }
            }
            origToTrans[i] = out.length
            transToOrigList.add(i)
            out.append(orig[i])
        }
        origToTrans[orig.length] = out.length
        transToOrigList.add(orig.length)

        val transToOrig = transToOrigList.toIntArray()
        val transformedStr = out.toString()

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, orig.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, transformedStr.length)]
            }
        }

        return TransformedText(AnnotatedString(transformedStr), mapping)
    }
}
