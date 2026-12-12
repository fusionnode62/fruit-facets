package com.negfeto4.wopgoq.domain.model

enum class Grade(val rank: Int) {
    NONE(0),
    BRONZE(1),
    SILVER(2),
    GOLD(3);

    companion object {
        fun ofRank(rank: Int): Grade = entries.firstOrNull { it.rank == rank } ?: NONE
    }
}
