package com.example.myapplication

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import androidx.activity.OnBackPressedCallback
import com.example.myapplication.databinding.ActivityMainBinding
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts

import com.example.myapplication.ui.fragment.HomeFragment
import com.example.myapplication.ui.fragment.PetFragment
import com.example.myapplication.ui.fragment.TrainFragment
import com.example.myapplication.ui.fragment.PlusFragment
import com.example.myapplication.ui.fragment.AccountFragment
import com.example.myapplication.Game.Analyze.AnalyzeFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val gameLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult

            val max = data.getIntExtra("maxPressure", 0)
            val duration = data.getIntExtra("durationMs", 0)
            val score = data.getIntExtra("score", 0)
            val avg = data.getIntExtra("average", 0)

            val analyzeFragment = AnalyzeFragment().apply {
                arguments = Bundle().apply {
                    putInt("maxPressure", max)
                    putInt("durationMs", duration)
                    putInt("score", score)
                    putInt("average", avg)
                }
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, analyzeFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pressureData = intent.getFloatArrayExtra("pressureData")
        if (pressureData != null) {
            val analyzeFragment = AnalyzeFragment().apply {
                arguments = Bundle().apply {
                    putFloatArray("pressureData", pressureData)
                }
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, analyzeFragment)
                .commit()
            binding.bottomNavigation.selectedItemId = R.id.navigation_home
            return  // 終止後續載入 HomeFragment
        }

        val navigateTo = intent.getStringExtra("NAVIGATE_TO")
        val targetFragment = when (navigateTo) {
            "PET" -> PetFragment()
            "TRAIN" -> TrainFragment()
            "PLUS" -> PlusFragment()
            "ACCOUNT" -> AccountFragment()
            else -> HomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, targetFragment)
            .commit()

        binding.bottomNavigation.selectedItemId = when (navigateTo) {
            "PET" -> R.id.navigation_pet
            "TRAIN" -> R.id.navigation_train
            "PLUS" -> R.id.navigation_plus
            "ACCOUNT" -> R.id.navigation_account
            else -> R.id.navigation_home
        }

        // 底部導航點擊切換 Fragment
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, HomeFragment())
                        .commit()
                    true
                }
                R.id.navigation_pet -> {
                    supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, PetFragment())
                        .commit()
                    true
                }
                R.id.navigation_train -> {
                    supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TrainFragment())
                        .commit()
                    true
                }
                R.id.navigation_plus -> {
                    supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, PlusFragment())
                        .commit()
                    true
                }
                R.id.navigation_account -> {
                    supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, AccountFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            private var doubleBackToExitPressedOnce = false
            private val exitHandler = Handler(Looper.getMainLooper())

            override fun handleOnBackPressed() {
                val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)

                when (currentFragment) {
                    is PetFragment, is TrainFragment, is PlusFragment, is AccountFragment -> {
                        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, HomeFragment())
                            .commit()
                        binding.bottomNavigation.selectedItemId = R.id.navigation_home
                    }

                    is HomeFragment -> {
                        if (doubleBackToExitPressedOnce) {
                            finish()
                        } else {
                            doubleBackToExitPressedOnce = true
                            Toast.makeText(this@MainActivity, "再按一次返回鍵離開應用程式", Toast.LENGTH_SHORT).show()
                            exitHandler.postDelayed({ doubleBackToExitPressedOnce = false }, 2000)
                        }
                    }

                    else -> {
                        // 調用預設返回（處理 back stack）
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }
}
