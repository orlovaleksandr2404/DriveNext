package com.example.drivenext.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.R
import com.example.drivenext.databinding.ActivityAddCarStep2Binding

class AddCarStep2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCarStep2Binding
    private var carAddress: String = ""
    private var selectedTransmission: String = ""

    private val transmissionOptions = listOf("Трансмиссия", "A/T", "M/T")

    companion object {
        const val EXTRA_ADDRESS = "extra_address"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCarStep2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        carAddress = intent.getStringExtra(EXTRA_ADDRESS).orEmpty()

        binding.btnBack.setOnClickListener {
            finish()
        }

        setupTransmissionSpinner()
        setupTextWatchers()

        binding.btnSubmit.setOnClickListener {
            validateAndProceed()
        }
    }

    private fun setupTransmissionSpinner() {
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            transmissionOptions
        ) {
            override fun isEnabled(position: Int): Boolean = position != 0

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                val colorRes = if (position == 0) R.color.brand_gray else R.color.black
                view.setTextColor(ContextCompat.getColor(context, colorRes))
                view.textSize = 15f
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                val colorRes = if (position == 0) R.color.brand_gray else R.color.black
                view.setTextColor(ContextCompat.getColor(context, colorRes))
                return view
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTransmission.adapter = adapter

        binding.spinnerTransmission.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTransmission = if (position > 0) transmissionOptions[position] else ""
                checkFormFilled()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedTransmission = ""
                checkFormFilled()
            }
        }
    }

    private fun setupTextWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                binding.tilYear.error = null
                checkFormFilled()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etYear.addTextChangedListener(watcher)
        binding.etBrand.addTextChangedListener(watcher)
        binding.etModel.addTextChangedListener(watcher)
        binding.etMileage.addTextChangedListener(watcher)
        binding.etDescription.addTextChangedListener(watcher)
    }

    private fun checkFormFilled() {
        val year = binding.etYear.text?.toString()?.trim().orEmpty()
        val brand = binding.etBrand.text?.toString()?.trim().orEmpty()
        val model = binding.etModel.text?.toString()?.trim().orEmpty()
        val mileage = binding.etMileage.text?.toString()?.trim().orEmpty()
        val description = binding.etDescription.text?.toString()?.trim().orEmpty()

        binding.btnSubmit.isEnabled = year.isNotEmpty() &&
                brand.isNotEmpty() &&
                model.isNotEmpty() &&
                selectedTransmission.isNotEmpty() &&
                mileage.isNotEmpty() &&
                description.isNotEmpty()
    }

    private fun validateAndProceed() {
        val yearInt = binding.etYear.text?.toString()?.trim()?.toIntOrNull()
        if (yearInt == null || yearInt < 1950 || yearInt > 2026) {
            binding.tilYear.error = "Введите корректный год выпуска (1950–2026)"
            return
        }

        val intent = Intent(this, AddCarPhotosActivity::class.java).apply {
            putExtra(AddCarPhotosActivity.EXTRA_ADDRESS, carAddress)
            putExtra(AddCarPhotosActivity.EXTRA_YEAR, yearInt)
            putExtra(AddCarPhotosActivity.EXTRA_BRAND, binding.etBrand.text?.toString()?.trim().orEmpty())
            putExtra(AddCarPhotosActivity.EXTRA_MODEL, binding.etModel.text?.toString()?.trim().orEmpty())
            putExtra(AddCarPhotosActivity.EXTRA_TRANSMISSION, selectedTransmission)
            putExtra(AddCarPhotosActivity.EXTRA_MILEAGE, binding.etMileage.text?.toString()?.trim().orEmpty())
            putExtra(AddCarPhotosActivity.EXTRA_DESCRIPTION, binding.etDescription.text?.toString()?.trim().orEmpty())
        }
        startActivity(intent)
    }
}