package com.negfeto4.wopgoq.domain.model

enum class LampView {
    BOTH,
    A,
    B;

    fun next(): LampView = when (this) {
        BOTH -> A
        A -> B
        B -> BOTH
    }

    fun showsA(): Boolean = this != B

    fun showsB(): Boolean = this != A
}
