package com.example.drivenext.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.drivenext.R
import com.example.drivenext.databinding.ActivityAddCarPhotosBinding
import com.example.drivenext.model.CarItem
import com.example.drivenext.utils.CarRepository
import java.io.File
import java.util.UUID

class AddCarPhotosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCarPhotosBinding
    private lateinit var imageSlots: List<ImageView>

    private val selectedPhotos = mutableListOf<Uri>()
    private val preparedCameraUris = ArrayDeque<Uri>()
    private var currentCameraUri: Uri? = null

    companion object {
        private const val MAX_PHOTOS = 5
        const val EXTRA_ADDRESS = "extra_address"
        const val EXTRA_YEAR = "extra_year"
        const val EXTRA_BRAND = "extra_brand"
        const val EXTRA_MODEL = "extra_model"
        const val EXTRA_TRANSMISSION = "extra_transmission"
        const val EXTRA_MILEAGE = "extra_mileage"
        const val EXTRA_DESCRIPTION = "extra_description"
    }

    private val pickMultipleFromGallery = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val remaining = MAX_PHOTOS - selectedPhotos.size
            if (remaining <= 0) {
                Toast.makeText(this, "Уже добавлено максимум $MAX_PHOTOS фотографий", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            val toAdd = uris.take(remaining)
            selectedPhotos.addAll(toAdd)
            if (uris.size > remaining) {
                Toast.makeText(this, "Добавлено $remaining фото (лимит — $MAX_PHOTOS)", Toast.LENGTH_SHORT).show()
            }
            renderPhotos()
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val capturedUri = currentCameraUri
        currentCameraUri = null

        if (success && capturedUri != null) {
            if (selectedPhotos.size < MAX_PHOTOS) {
                selectedPhotos.add(capturedUri)
                renderPhotos()
            }
            if (selectedPhotos.size < MAX_PHOTOS && preparedCameraUris.isNotEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Снимок сохранён (${selectedPhotos.size}/$MAX_PHOTOS)")
                    .setMessage("Сделать ещё одну фотографию автомобиля?")
                    .setPositiveButton("Сделать фото") { _, _ ->
                        launchNextPreparedCameraPhoto()
                    }
                    .setNegativeButton("Готово") { _, _ ->
                        preparedCameraUris.clear()
                    }
                    .setOnCancelListener {
                        preparedCameraUris.clear()
                    }
                    .show()
            } else {
                preparedCameraUris.clear()
            }
        } else {
            preparedCameraUris.clear()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCarPhotosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imageSlots = listOf(
            binding.ivPhoto1,
            binding.ivPhoto2,
            binding.ivPhoto3,
            binding.ivPhoto4,
            binding.ivPhoto5
        )

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAddPhotos.setOnClickListener {
            showSourcePickerDialog()
        }

        imageSlots.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                if (index < selectedPhotos.size) {
                    showRemovePhotoDialog(index)
                } else {
                    showSourcePickerDialog()
                }
            }
        }

        binding.btnNext.setOnClickListener {
            saveCarAndProceed()
        }

        renderPhotos()
    }

    private fun showSourcePickerDialog() {
        if (selectedPhotos.size >= MAX_PHOTOS) {
            Toast.makeText(
                this,
                "Достигнут лимит в $MAX_PHOTOS фото. Нажмите на фото, чтобы удалить его.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val options = arrayOf(
            "Выбрать из галереи (до ${MAX_PHOTOS - selectedPhotos.size} фото)",
            "Сделать фото с камеры"
        )
        AlertDialog.Builder(this)
            .setTitle("Добавление фотографий")
            .setItems(options) { _, which ->
                if (which == 0) {
                    pickMultipleFromGallery.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    startCameraPhotoSeries()
                }
            }
            .show()
    }

    private fun startCameraPhotoSeries() {
        val remaining = MAX_PHOTOS - selectedPhotos.size
        if (remaining <= 0) return

        preparedCameraUris.clear()
        val timestamp = System.currentTimeMillis()
        for (i in 0 until remaining) {
            val photoFile = File(cacheDir, "car_photo_${timestamp}_$i.jpg")
            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                photoFile
            )
            preparedCameraUris.addLast(uri)
        }
        launchNextPreparedCameraPhoto()
    }

    private fun launchNextPreparedCameraPhoto() {
        val nextUri = preparedCameraUris.removeFirstOrNull() ?: return
        currentCameraUri = nextUri
        takePictureLauncher.launch(nextUri)
    }

    private fun showRemovePhotoDialog(index: Int) {
        AlertDialog.Builder(this)
            .setTitle("Фотография ${index + 1}")
            .setMessage("Удалить эту фотографию?")
            .setPositiveButton("Удалить") { _, _ ->
                if (index in selectedPhotos.indices) {
                    selectedPhotos.removeAt(index)
                    renderPhotos()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun renderPhotos() {
        imageSlots.forEachIndexed { index, imageView ->
            if (index < selectedPhotos.size) {
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setImageURI(selectedPhotos[index])
            } else {
                imageView.scaleType = ImageView.ScaleType.CENTER
                imageView.setImageResource(R.drawable.ic_add_photo_placeholder)
            }
        }

        binding.tvPhotosCounter.text = "Добавлено фотографий: ${selectedPhotos.size} из $MAX_PHOTOS"
        binding.btnNext.isEnabled = selectedPhotos.isNotEmpty()
    }

    private fun saveCarAndProceed() {
        val address = intent.getStringExtra(EXTRA_ADDRESS).orEmpty()
        val year = intent.getIntExtra(EXTRA_YEAR, 2024)
        val brand = intent.getStringExtra(EXTRA_BRAND).orEmpty()
        val model = intent.getStringExtra(EXTRA_MODEL).orEmpty()
        val transmission = intent.getStringExtra(EXTRA_TRANSMISSION).orEmpty()
        val mileage = intent.getStringExtra(EXTRA_MILEAGE).orEmpty()
        val description = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty()

        val fullDescription = if (mileage.isNotEmpty()) {
            "Пробег: $mileage км.\n$description"
        } else {
            description
        }

        val newCar = CarItem(
            id = "user_car_${UUID.randomUUID()}",
            brand = brand,
            model = model,
            pricePerDay = 2500,
            transmission = transmission,
            fuelType = "Бензин",
            imageResId = R.drawable.ic_car_placeholder,
            address = address,
            year = year,
            description = fullDescription,
            imageUri = selectedPhotos.firstOrNull()?.toString()
        )
        CarRepository.addCar(newCar)

        val nextIntent = Intent(this, AddCarSuccessActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(nextIntent)
        finish()
    }
}