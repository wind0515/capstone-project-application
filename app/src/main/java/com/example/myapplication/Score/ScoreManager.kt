package com.example.myapplication.Score

import android.content.Context
import android.content.SharedPreferences

object ScoreManager {

    private const val PREF_NAME = "score_pref"
    private const val KEY_SCORE = "total_score"

    fun getScore(context: Context): Int {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return pref.getInt(KEY_SCORE, 0)
    }

    fun addScore(context: Context, score: Int) {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = pref.getInt(KEY_SCORE, 0)
        pref.edit().putInt(KEY_SCORE, current + score).apply()
    }

    fun spendScore(context: Context, amount: Int): Boolean {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = pref.getInt(KEY_SCORE, 0)
        return if (current >= amount) {
            pref.edit().putInt(KEY_SCORE, current - amount).apply()
            true
        } else {
            false
        }
    }
}