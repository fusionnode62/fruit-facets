package com.negfeto4.wopgoq.domain.usecase

import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.domain.model.Board
import com.negfeto4.wopgoq.domain.model.BoardSpec
import com.negfeto4.wopgoq.domain.model.FruitPiece
import com.negfeto4.wopgoq.domain.model.LampMode
import com.negfeto4.wopgoq.domain.model.isAligned
import com.negfeto4.wopgoq.domain.model.wrapDetent
import kotlin.math.abs
import kotlin.random.Random

class GenerateBoardUseCase(private val fallbackBoard: Board) {

    operator fun invoke(spec: BoardSpec, run: Int): Board {
        val baseSeed = spec.index * 7919 xor (run * 104729)
        val display = (baseSeed and 0x7FFFFFFF) % 100000
        for (attempt in 0 until BOARD_ATTEMPTS) {
            val built = build(spec, baseSeed xor (attempt * 7717), display)
            if (built != null) return built
        }
        return rebuildFallback(spec, display)
    }

    private fun build(spec: BoardSpec, seed: Int, display: Int): Board? {
        val random = Random(seed)
        val count = spec.pieceCount.coerceAtLeast(1)
        val clusterOf = IntArray(count) { it }
        val signs = IntArray(count) { 1 }
        for (link in spec.links) {
            if (link.a >= count || link.b >= count) continue
            val source = clusterOf[link.b]
            val destination = clusterOf[link.a]
            if (source == destination) continue
            val flip = signs[link.a] * link.dir * signs[link.b]
            for (i in 0 until count) {
                if (clusterOf[i] == source) {
                    clusterOf[i] = destination
                    signs[i] = signs[i] * flip
                }
            }
        }

        val sprites = (1..SPRITE_COUNT).shuffled(random)
        val solved = ArrayList<FruitPiece>(count)
        for (i in 0 until count) {
            val piece = makePiece(i, sprites[i % sprites.size], spec.lampMode, random) ?: return null
            solved.add(piece)
        }

        val pieces = ArrayList(solved)
        val clusters = clusterOf.distinct()
        for (cluster in clusters) {
            val members = (0 until count).filter { clusterOf[it] == cluster }
            val offset = pickOffset(pieces, members, signs, spec, random) ?: return null
            for (i in members) {
                val piece = pieces[i]
                pieces[i] = piece.copy(detent = wrapDetent(piece.detent + offset * signs[i]))
            }
        }

        var optimal = 0
        for (cluster in clusters) {
            val members = (0 until count).filter { clusterOf[it] == cluster }
            val cost = clusterCost(pieces, members, signs, spec.lampMode) ?: return null
            optimal += cost
        }
        if (optimal == 0) return null

        return Board(
            index = spec.index,
            name = spec.name,
            lampMode = spec.lampMode,
            pieces = pieces,
            links = spec.links.filter { it.a < count && it.b < count },
            clusterOf = clusterOf.toList(),
            signs = signs.toList(),
            seed = display,
            optimalRolls = optimal
        )
    }

    private fun makePiece(id: Int, sprite: Int, mode: LampMode, random: Random): FruitPiece? {
        repeat(RING_ATTEMPTS) {
            val veins = List(GameConfig.DETENTS) { random.nextInt(GameConfig.VEIN_KINDS) }
            val solvedDetent = random.nextInt(GameConfig.DETENTS)
            val targetA = veins[solvedDetent]
            val targetB = veins[(solvedDetent + GameConfig.LAMP_B_OFFSET) % GameConfig.DETENTS]
            val countA = veins.count { it == targetA }
            val countB = veins.count { it == targetB }
            val both = (0 until GameConfig.DETENTS).count { r ->
                veins[r] == targetA &&
                    veins[(r + GameConfig.LAMP_B_OFFSET) % GameConfig.DETENTS] == targetB
            }
            val accepted = when (mode) {
                LampMode.BOTH -> countA >= MIN_SINGLE_LAMP && countB >= MIN_SINGLE_LAMP && both == 1
                LampMode.A_ONLY -> countA in MIN_SINGLE_LAMP..MAX_SINGLE_LAMP
                LampMode.B_ONLY -> countB in MIN_SINGLE_LAMP..MAX_SINGLE_LAMP
            }
            if (accepted) {
                return FruitPiece(
                    id = id,
                    spriteIndex = sprite,
                    veins = veins,
                    targetA = targetA,
                    targetB = targetB,
                    detent = solvedDetent,
                    isSealed = false
                )
            }
        }
        return null
    }

    private fun pickOffset(
        pieces: List<FruitPiece>,
        members: List<Int>,
        signs: IntArray,
        spec: BoardSpec,
        random: Random
    ): Int? {
        val depth = spec.scrambleDepth.coerceIn(1, GameConfig.DETENTS / 2)
        val candidates = (1 until GameConfig.DETENTS)
            .shuffled(random)
            .sortedBy { abs(distance(it) - depth) }
        for (offset in candidates) {
            val clean = members.none { i ->
                pieces[i]
                    .copy(detent = wrapDetent(pieces[i].detent + offset * signs[i]))
                    .isAligned(spec.lampMode)
            }
            if (clean) return offset
        }
        return null
    }

    private fun clusterCost(
        pieces: List<FruitPiece>,
        members: List<Int>,
        signs: IntArray,
        mode: LampMode
    ): Int? {
        var best = Int.MAX_VALUE
        for (delta in 0 until GameConfig.DETENTS) {
            val solvable = members.all { i ->
                pieces[i]
                    .copy(detent = wrapDetent(pieces[i].detent + delta * signs[i]))
                    .isAligned(mode)
            }
            if (solvable) {
                val cost = distance(delta)
                if (cost < best) best = cost
            }
        }
        return if (best == Int.MAX_VALUE) null else best
    }

    private fun rebuildFallback(spec: BoardSpec, display: Int): Board {
        val cost = clusterCost(fallbackBoard.pieces, listOf(0), intArrayOf(1), spec.lampMode) ?: 1
        return fallbackBoard.copy(
            index = spec.index,
            name = spec.name,
            lampMode = spec.lampMode,
            seed = display,
            optimalRolls = cost.coerceAtLeast(1)
        )
    }

    private fun distance(offset: Int): Int {
        val normalised = wrapDetent(offset)
        return minOf(normalised, GameConfig.DETENTS - normalised)
    }

    private companion object {
        const val BOARD_ATTEMPTS = 20
        const val RING_ATTEMPTS = 400
        const val SPRITE_COUNT = 5
        const val MIN_SINGLE_LAMP = 3
        const val MAX_SINGLE_LAMP = 4
    }
}
