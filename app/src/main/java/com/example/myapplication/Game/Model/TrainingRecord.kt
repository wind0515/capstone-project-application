package com.example.myapplication.Game.Model

data class TrainingRecord(
    val title: String,
    val timestamp: String,
    val maxPressure: Int,
    val durationMs: Int,
    val score: Int,
    val average: Int,
    val feelingId: Int
)