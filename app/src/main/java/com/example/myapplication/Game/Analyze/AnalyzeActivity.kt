package com.example.myapplication.Game.Analyze

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.myapplication.Game.Analyze.AnalyzeFragment
import com.example.myapplication.MainActivity

class AnalyzeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analyze)

        // 加入 Fragment
        if (savedInstanceState == null) {
            val fragment = AnalyzeFragment().apply {
                arguments = intent.extras
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }

        // 設定 BottomNavigation 點擊邏輯
        val nav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_pet -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("NAVIGATE_TO_HOME", true)
                    intent.putExtra("NAVIGATE_TO", "PET")
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.navigation_train -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("NAVIGATE_TO_HOME", true)
                    intent.putExtra("NAVIGATE_TO", "TRAIN")
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.navigation_plus -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("NAVIGATE_TO_HOME", true)
                    intent.putExtra("NAVIGATE_TO", "PLUS")
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.navigation_account -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("NAVIGATE_TO_HOME", true)
                    intent.putExtra("NAVIGATE_TO", "ACCOUNT")
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
