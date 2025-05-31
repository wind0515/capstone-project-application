package com.example.myapplication.Game.Analyze

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.myapplication.databinding.FragmentAnalyzeBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.myapplication.Game.Model.AnalyzeRecordManager
import org.json.JSONObject

class AnalyzeFragment : Fragment() {

    private var _binding: FragmentAnalyzeBinding? = null
    private val binding get() = _binding!!
    private var selectedFeeling = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyzeBinding.inflate(inflater, container, false)

        val max = arguments?.getInt("maxPressure") ?: 0
        val duration = arguments?.getInt("durationMs") ?: 0
        val score = arguments?.getInt("score") ?: 0
        val avg = arguments?.getInt("average") ?: 0

        binding.bestText.text = """
            最大感測值：$max
            持續時間：${duration / 1000} 秒 ${duration % 1000} 毫秒
            得分：$score
            平均壓力值：$avg
        """.trimIndent()

        setupFeelingSelection()

        binding.btnSaveRecord.setOnClickListener {
            if (selectedFeeling == -1) {
                Toast.makeText(context, "請先選擇一個感受表情", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val editText = EditText(requireContext())
            editText.hint = "請輸入訓練紀錄名稱"

            AlertDialog.Builder(requireContext())
                .setTitle("儲存訓練紀錄")
                .setView(editText)
                .setPositiveButton("儲存") { _, _ ->
                    val title = editText.text.toString()
                    val record = JSONObject().apply {
                        put("timestamp", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                        put("maxPressure", max)
                        put("durationMs", duration)
                        put("score", score)
                        put("average", avg)
                        put("feelingId", selectedFeeling)
                        put("title", title)
                    }
                    val success = AnalyzeRecordManager.saveRecord(requireContext(), title, record)
                    if (success) {
                        Toast.makeText(context, "已儲存", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "儲存失敗", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("取消", null)
                .show()
        }

        return binding.root
    }

    private fun setupFeelingSelection() {
        val feelingViews = listOf(
            binding.feel1, binding.feel2, binding.feel3,
            binding.feel4, binding.feel5, binding.feel6
        )

        feelingViews.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                selectedFeeling = index + 1
                feelingViews.forEach { it.alpha = 0.4f }
                imageView.alpha = 1.0f
            }
        }

        feelingViews.forEach { it.alpha = 0.4f }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}