package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.model.UserAccount
import com.google.gson.Gson
import java.io.File
import com.google.gson.reflect.TypeToken

class PlusFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_plus, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = readUserFromJson()
        val username = user?.username ?: "使用者"

        val tvName = view.findViewById<TextView>(R.id.tvAccountName)
        tvName.text = username
    }

    private fun readUserFromJson(): UserAccount? {
        return try {
            val file = File(requireContext().filesDir, "users.json")
            if (file.exists()) {
                val json = file.readText()
                val listType = object : TypeToken<List<UserAccount>>() {}.type
                val userList: List<UserAccount> = Gson().fromJson(json, listType)
                userList.firstOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}