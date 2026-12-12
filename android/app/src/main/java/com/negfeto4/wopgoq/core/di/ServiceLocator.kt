package com.negfeto4.wopgoq.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.negfeto4.wopgoq.data.local.FacetPreferences
import com.negfeto4.wopgoq.data.repository.ProgressRepositoryImpl
import com.negfeto4.wopgoq.domain.repository.ProgressRepository

object ServiceLocator {

    private var progressRepository: ProgressRepository? = null
    private var factory: ViewModelProvider.Factory? = null

    fun init(context: Context) {
        if (progressRepository == null) {
            progressRepository = ProgressRepositoryImpl(FacetPreferences(context))
        }
    }

    fun progress(): ProgressRepository =
        requireNotNull(progressRepository) { NOT_READY }

    fun viewModelFactory(): ViewModelProvider.Factory {
        val existing = factory
        if (existing != null) return existing
        val created = AppViewModelFactory(progress())
        factory = created
        return created
    }

    private const val NOT_READY = "ServiceLocator.init must run before the first screen"
}
