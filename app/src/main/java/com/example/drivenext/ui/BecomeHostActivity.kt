package com.example.drivenext.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityBecomeHostBinding

class BecomeHostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBecomeHostBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBecomeHostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, AddCarStep1Activity::class.java))
        }
    }
}