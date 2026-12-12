package com.negfeto4.wopgoq.data.repository

import com.negfeto4.wopgoq.data.local.FacetPreferences
import com.negfeto4.wopgoq.domain.model.BoardResult
import com.negfeto4.wopgoq.domain.model.Grade
import com.negfeto4.wopgoq.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val prefs: FacetPreferences) : ProgressRepository {

    override fun bestScore(): Int = prefs.readInt(KEY_BEST_SCORE)

    override fun boardsCleared(): Int = prefs.readInt(KEY_BOARDS_CLEARED)

    override fun highestUnlockedBoard(): Int = prefs.readInt(KEY_HIGHEST_BOARD, 1).coerceAtLeast(1)

    override fun gradeFor(boardIndex: Int): Grade =
        Grade.ofRank(prefs.readInt(KEY_GRADE_PREFIX + boardIndex))

    override fun bestScoreFor(boardIndex: Int): Int = prefs.readInt(KEY_SCORE_PREFIX + boardIndex)

    override fun saveBoardResult(result: BoardResult) {
        if (result.score > bestScore()) {
            prefs.writeInt(KEY_BEST_SCORE, result.score)
        }
        if (!result.win) return
        prefs.writeInt(KEY_BOARDS_CLEARED, boardsCleared() + 1)
        if (result.boardIndex + 1 > highestUnlockedBoard()) {
            prefs.writeInt(KEY_HIGHEST_BOARD, result.boardIndex + 1)
        }
        if (result.grade.rank > gradeFor(result.boardIndex).rank) {
            prefs.writeInt(KEY_GRADE_PREFIX + result.boardIndex, result.grade.rank)
        }
        if (result.score > bestScoreFor(result.boardIndex)) {
            prefs.writeInt(KEY_SCORE_PREFIX + result.boardIndex, result.score)
        }
    }

    override fun facetTagsEnabled(): Boolean = prefs.readFlag(KEY_FACET_TAGS, true)

    override fun setFacetTagsEnabled(value: Boolean) {
        prefs.writeFlag(KEY_FACET_TAGS, value)
    }

    override fun leftHandBarEnabled(): Boolean = prefs.readFlag(KEY_LEFT_HAND)

    override fun setLeftHandBarEnabled(value: Boolean) {
        prefs.writeFlag(KEY_LEFT_HAND, value)
    }

    private companion object {
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BOARDS_CLEARED = "boards_cleared"
        const val KEY_HIGHEST_BOARD = "highest_board"
        const val KEY_GRADE_PREFIX = "grade_board_"
        const val KEY_SCORE_PREFIX = "score_board_"
        const val KEY_FACET_TAGS = "facet_tags"
        const val KEY_LEFT_HAND = "left_hand_bar"
    }
}
