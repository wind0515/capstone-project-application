package com.example.myapplication.Game.Model

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

object TrainingRecordManager {
    private const val FILE_NAME = "training_records.json"

    fun saveRecord(context: Context, record: TrainingRecord) {
        val records = loadRecords(context).toMutableList()
        records.add(record)
        val json = Gson().toJson(records)
        File(context.filesDir, FILE_NAME).writeText(json)
    }

    fun loadRecords(context: Context): List<TrainingRecord> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()

        val json = file.readText()
        return try {
            val type = object : TypeToken<List<TrainingRecord>>() {}.type
            Gson().fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}