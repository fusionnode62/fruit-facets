package com.negfeto4.wopgoq.data.local

import android.content.Context
import android.content.SharedPreferences

class FacetPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int = 0): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readFlag(key: String, fallback: Boolean = false): Boolean = prefs.getBoolean(key, fallback)

    fun writeFlag(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    private companion object {
        const val FILE_NAME = "fruit_facets_prefs"
    }
}
