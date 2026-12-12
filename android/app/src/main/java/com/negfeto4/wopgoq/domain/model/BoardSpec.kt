package com.negfeto4.wopgoq.domain.model

enum class LampMode {
    A_ONLY,
    B_ONLY,
    BOTH
}

enum class BoardName {
    FIRST_LIGHT,
    WARM_RAY,
    COLD_RAY,
    SECOND_VIEW,
    BOTH_LAMPS,
    TWIN_PLATES,
    COUPLED_PAIR,
    ROYAL_BENCH,
    ROYAL_ROTATION
}

data class BoardSpec(
    val index: Int,
    val name: BoardName,
    val lampMode: LampMode,
    val pieceCount: Int,
    val links: List<CouplingLink>,
    val scrambleDepth: Int
)
