package com.negfeto4.wopgoq.domain.repository

import com.negfeto4.wopgoq.domain.model.BoardResult
import com.negfeto4.wopgoq.domain.model.Grade

interface ProgressRepository {
    fun bestScore(): Int
    fun boardsCleared(): Int
    fun highestUnlockedBoard(): Int
    fun gradeFor(boardIndex: Int): Grade
    fun bestScoreFor(boardIndex: Int): Int
    fun saveBoardResult(result: BoardResult)
    fun facetTagsEnabled(): Boolean
    fun setFacetTagsEnabled(value: Boolean)
    fun leftHandBarEnabled(): Boolean
    fun setLeftHandBarEnabled(value: Boolean)
}
