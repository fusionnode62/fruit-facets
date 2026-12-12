package com.negfeto4.wopgoq.core.ui

import kotlin.math.roundToInt

fun formatScore(value: Int): String {
    val digits = value.toString()
    val builder = StringBuilder()
    digits.forEachIndexed { index, character ->
        if (index > 0 && (digits.length - index) % 3 == 0) builder.append(' ')
        builder.append(character)
    }
    return builder.toString()
}

fun formatStreak(value: Float): String {
    val tenths = (value * 10f).roundToInt()
    return (tenths / 10).toString() + "." + (tenths % 10).toString()
}
