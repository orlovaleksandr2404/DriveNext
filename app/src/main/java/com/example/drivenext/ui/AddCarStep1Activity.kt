package com.example.drivenext.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityAddCarStep1Binding

class AddCarStep1Activity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCarStep1Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCarStep1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.etAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                binding.btnNext.isEnabled = !s.isNullOrBlank()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnNext.setOnClickListener {
            val address = binding.etAddress.text?.toString()?.trim().orEmpty()
            if (address.isNotEmpty()) {
                val intent = Intent(this, AddCarStep2Activity::class.java).apply {
                    putExtra(AddCarStep2Activity.EXTRA_ADDRESS, address)
                }
                startActivity(intent)
            }
        }
    }
}