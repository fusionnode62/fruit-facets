package com.negfeto4.wopgoq.domain.model

import com.negfeto4.wopgoq.core.config.GameConfig

data class FruitPiece(
    val id: Int,
    val spriteIndex: Int,
    val veins: List<Int>,
    val targetA: Int,
    val targetB: Int,
    val detent: Int,
    val isSealed: Boolean
)

fun FruitPiece.lampA(): Int = veins[detent % veins.size]

fun FruitPiece.lampB(): Int = veins[(detent + GameConfig.LAMP_B_OFFSET) % veins.size]

fun FruitPiece.isAligned(mode: LampMode): Boolean = when (mode) {
    LampMode.A_ONLY -> lampA() == targetA
    LampMode.B_ONLY -> lampB() == targetB
    LampMode.BOTH -> lampA() == targetA && lampB() == targetB
}

fun wrapDetent(value: Int): Int {
    val span = GameConfig.DETENTS
    return ((value % span) + span) % span
}
