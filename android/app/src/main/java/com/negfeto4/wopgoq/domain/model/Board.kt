package com.negfeto4.wopgoq.domain.model

data class Board(
    val index: Int,
    val name: BoardName,
    val lampMode: LampMode,
    val pieces: List<FruitPiece>,
    val links: List<CouplingLink>,
    val clusterOf: List<Int>,
    val signs: List<Int>,
    val seed: Int,
    val optimalRolls: Int
) {
    fun clusterMembers(pieceId: Int): List<Int> {
        val cluster = clusterOf[pieceId]
        return clusterOf.indices.filter { clusterOf[it] == cluster }
    }

    fun clusterFrozen(pieceId: Int): Boolean = clusterMembers(pieceId).any { pieces[it].isSealed }

    fun partnerOf(pieceId: Int): Int? = clusterMembers(pieceId).firstOrNull { it != pieceId }
}
