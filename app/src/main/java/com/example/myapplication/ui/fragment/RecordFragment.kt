package com.example.myapplication.ui.fragment

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.Game.Analyze.AnalyzeFragment
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentRecordBinding
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class RecordFragment : Fragment() {

    private lateinit var binding: FragmentRecordBinding
    private var selectedFeeling: String = ""
    private var selectedHour = 0
    private var selectedMinute = 0
    private val manualRecords = mutableListOf<Pair<String, String>>()
    private lateinit var currentDateStr: String

    private fun getTodayFormatted(): String {
        val today = Date()
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(today)
    }

    private fun getTodayFilename(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return "manual_training_" + formatter.format(Date()) + ".json"
    }

    private fun getAutoTrainingFiles(): List<File> {
        val dir = requireContext().filesDir
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        return dir.listFiles()?.filter {
            it.name.startsWith("auto_training_${today}_") && it.name.endsWith(".json")
        } ?: emptyList()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRecordBinding.inflate(inflater, container, false)

        // 儲存目前頁面日期
        currentDateStr = arguments?.getString("record_date") ?: getTodayFormatted()
        binding.textRecordDate.text = currentDateStr

        val file = File(requireContext().filesDir, "manual_training_${currentDateStr}.json")
        if (file.exists() && file.readText().isNotBlank()) {
            binding.saveButton.text = "儲存編輯內容"
        } else {
            binding.saveButton.text = "儲存"
        }

        loadTrainingRecords(currentDateStr)

        binding.saveButton.setOnClickListener {
            val currentText = binding.saveButton.text.toString()
            if (currentText == "儲存編輯內容") {
                AlertDialog.Builder(requireContext())
                    .setTitle("確認修改")
                    .setMessage("是否確定修改紀錄？")
                    .setPositiveButton("確定") { _, _ ->
                        saveRecord(currentDateStr)
                        Toast.makeText(requireContext(), "內容已更新", Toast.LENGTH_SHORT).show()
                        loadTrainingRecords(currentDateStr)
                    }
                    .setNegativeButton("取消", null)
                    .show()
            } else {
                saveRecord(currentDateStr)
                Toast.makeText(requireContext(), "內容已儲存", Toast.LENGTH_SHORT).show()
                loadTrainingRecords(currentDateStr)
                binding.saveButton.text = "儲存編輯內容"
            }
        }

        binding.buttonAddTraining.setOnClickListener {
            showAddTrainingDialog(currentDateStr)  // 傳入目前頁面日期
        }

        binding.editTime.setOnClickListener {
            TimePickerDialog(requireContext(), { _, hour, minute ->
                selectedHour = hour
                selectedMinute = minute
                binding.editTime.setText(String.format("%02d:%02d", hour, minute))
            }, selectedHour, selectedMinute, true).show()
        }

        return binding.root
    }

    private fun showAddTrainingDialog(dateStr: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_training, null)
        val titleInput = dialogView.findViewById<EditText>(R.id.trainingTitleInput)
        val durationInput = dialogView.findViewById<EditText>(R.id.trainingDurationInput)

        AlertDialog.Builder(requireContext())
            .setTitle("新增訓練紀錄")
            .setView(dialogView)
            .setPositiveButton("確定") { _, _ ->
                val title = titleInput.text.toString()
                val duration = durationInput.text.toString()
                if (title.isNotBlank() && duration.isNotBlank()) {
                    manualRecords.add(Pair(title, duration))
                    saveRecord(dateStr)
                    loadTrainingRecords(dateStr)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun saveRecord(dateStr: String) {
        val incontinenceChecked = binding.checkboxIncontinence.isChecked
        val padChecked = binding.checkboxPad.isChecked
        val incontinenceTimes = binding.editIncontinenceTimes.text.toString()
        val padTimes = binding.editPadTimes.text.toString()
        val severity = when {
            binding.radioLow.isChecked -> "低"
            binding.radioMedium.isChecked -> "中"
            binding.radioHigh.isChecked -> "高"
            else -> ""
        }
        val time = binding.editTime.text.toString()

        val file = File(requireContext().filesDir, "manual_training_${dateStr}.json")
        val existingArray = if (file.exists()) {
            try {
                JSONArray(file.readText())
            } catch (e: Exception) {
                JSONArray()
            }
        } else JSONArray()

        // 避免重複加入舊紀錄：過濾掉 manual 的
        val filteredArray = JSONArray()
        for (i in 0 until existingArray.length()) {
            val item = existingArray.getJSONObject(i)
            if (item.optString("source") != "manual") {
                filteredArray.put(item)
            }
        }

        // ✅ 儲存症狀資料（即使沒有新增訓練紀錄）
        val symptomRecord = JSONObject().apply {
            put("title", "症狀紀錄")
            put("duration", "0")
            put("incontinence", if (incontinenceChecked) incontinenceTimes else "0")
            put("pad", if (padChecked) padTimes else "0")
            put("severity", severity)
            put("time", time)
            put("source", "manual")
        }
        filteredArray.put(symptomRecord)

        // ✅ 再加入其他手動訓練資料
        for ((title, duration) in manualRecords) {
            val newRecord = JSONObject().apply {
                put("title", title)
                put("duration", duration)
                put("incontinence", if (incontinenceChecked) incontinenceTimes else "0")
                put("pad", if (padChecked) padTimes else "0")
                put("severity", severity)
                put("time", time)
                put("source", "manual")
            }
            filteredArray.put(newRecord)
        }

        file.writeText(filteredArray.toString(2))
    }

    private fun loadTrainingRecords(dateStr: String) {
        val layout = binding.trainingButtonContainer
        val listLayout = binding.manualTrainingList
        layout.removeAllViews()
        listLayout.removeAllViews()
        manualRecords.clear() // 只清空 manual，不會影響 auto 記錄

        val manualFile = File(requireContext().filesDir, "manual_training_${dateStr}.json")
        if (manualFile.exists()) {
            val jsonArray = try {
                JSONArray(manualFile.readText())
            } catch (e: Exception) {
                JSONArray()
            }

            var restoredSymptom = false

            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val title = item.optString("title")
                val duration = item.optString("duration")
                val source = item.optString("source")

                if (source == "manual") {
                    if (title == "症狀紀錄") {
                        // 還原 summary 文字
                        val incontinence = item.optString("incontinence")
                        val pad = item.optString("pad")
                        val severity = item.optString("severity")
                        val time = item.optString("time")

                        val summary = buildString {
                            append("上次紀錄：\n")
                            append("尿失禁：${if (incontinence.isNotBlank() && incontinence != "0") "$incontinence 次" else "未紀錄"}\n")
                            append("換護墊：${if (pad.isNotBlank() && pad != "0") "$pad 次" else "未紀錄"}\n")
                            append("程度：${if (severity.isNotBlank()) severity else "未紀錄"}\n")
                            append("時間：${if (time.isNotBlank()) time else "未紀錄"}")
                        }
                        binding.lastRecordSummary.text = summary
                    } else {
                        // 這裡才是一般訓練記錄
                        manualRecords.add(Pair(title, duration))
                        val trainingText = TextView(requireContext()).apply {
                            text = "$title $duration 分鐘"
                            setTextColor(Color.BLACK)
                            textSize = 16f
                        }
                        listLayout.addView(trainingText)
                    }
                }
            }
        }

        val dir = requireContext().filesDir
        dir.listFiles()?.filter {
            it.name.startsWith("auto_training_${dateStr}_") && it.name.endsWith(".json")
        }?.forEach { file ->
            val fileTitle = file.name
                .removePrefix("auto_training_${dateStr}_")
                .removeSuffix(".json")

            val fileContent = file.readText()
            val autoItem = JSONObject(fileContent)

            val button = createTrainingButton(fileTitle, autoItem)
            layout.addView(button)
        }
    }

    private fun createTrainingButton(title: String, item: JSONObject): Button {
        return Button(requireContext()).apply {
            text = title
            setTextColor(Color.BLACK)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(requireContext(), R.drawable.training_button_bg)
            textSize = 16f
            setPadding(32, 24, 32, 24)

            val params = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 8, 0, 8)
            layoutParams = params

            setOnClickListener {
                val info = StringBuilder()
                val durationMs = item.optLong("durationMs", 0L)
                val minutes = durationMs / 60000
                val seconds = (durationMs % 60000) / 1000
                val millis = durationMs % 1000

                item.optString("maxPressure")?.takeIf { it.isNotBlank() }?.let {
                    info.append("最大壓力值：$it\n")
                }
                item.optString("average")?.takeIf { it.isNotBlank() }?.let {
                    info.append("平均壓力值：$it\n")
                }
                info.append("持續最久時間：${minutes}分${seconds}秒${millis}毫秒\n")

                item.optString("score")?.takeIf { it.isNotBlank() }?.let {
                    info.append("得分：$it\n")
                }
                item.optString("feelingId")?.takeIf { it.isNotBlank() }?.let {
                    info.append("感受：$it\n")
                }

                AlertDialog.Builder(requireContext())
                    .setTitle("訓練資料")
                    .setMessage(info.toString())
                    .setPositiveButton("確定", null)
                    .show()
            }
        }
    }

    private fun setupSymptomInputs() {
        binding.editIncontinenceTimes.setText("0")
        binding.editPadTimes.setText("0")
        binding.editTime.setText("")
        binding.radioLow.isChecked = false
        binding.radioMedium.isChecked = false
        binding.radioHigh.isChecked = false
    }
}