package com.example.myapplication.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.myapplication.Score.ScoreManager
import com.example.myapplication.databinding.FragmentPetBinding

class PetFragment : Fragment() {

    private var _binding: FragmentPetBinding? = null
    private val binding get() = _binding!!

    private var petExp = 0
    private var petLevel = 1
    private var petName = "尚未命名"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val prefs = requireContext().getSharedPreferences("pet_data", Context.MODE_PRIVATE)
        petExp = prefs.getInt("pet_exp", 0)
        petName = prefs.getString("pet_name", "尚未命名") ?: "尚未命名"
        updateLevel()
        updateUI()

        val feedButtons = listOf(binding.feedBtn1, binding.feedBtn2, binding.feedBtn3)
        val feedConfigs = listOf(
            Pair(100, 50), // btn1 扣100點、加50 EXP
            Pair(50, 10),  // btn2 扣50點、加10 EXP
            Pair(10, 5)    // btn3 扣10點、加5 EXP
        )

        feedButtons.forEachIndexed { index, button ->
            val (cost, gain) = feedConfigs[index]
            button.setOnClickListener {
                val success = ScoreManager.spendScore(requireContext(), cost)
                if (success) {
                    petExp += gain
                    updateLevel()
                    prefs.edit().putInt("pet_exp", petExp).apply()
                    Toast.makeText(context, "成功餵食！", Toast.LENGTH_SHORT).show()
                    updateUI()
                } else {
                    Toast.makeText(context, "點數不足", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnRenamePet.setOnClickListener {
            val input = EditText(requireContext())
            AlertDialog.Builder(requireContext())
                .setTitle("請輸入寵物名字")
                .setView(input)
                .setPositiveButton("確定") { _, _ ->
                    petName = input.text.toString()
                    prefs.edit().putString("pet_name", petName).apply()
                    updateUI()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun updateLevel() {
        petLevel = petExp / 100 + 1
    }

    private fun updateUI() {
        val score = ScoreManager.getScore(requireContext())
        binding.txtPoints.text = "目前點數：$score"
        binding.txtLevel.text = "Lv.$petLevel $petName"
        binding.progressBar.progress = petExp % 100
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}