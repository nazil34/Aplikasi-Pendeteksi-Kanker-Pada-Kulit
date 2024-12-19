package com.dicoding.asclepius.view

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.asclepius.R
import com.dicoding.asclepius.databinding.ActivityMainBinding
import com.yalantis.ucrop.UCrop
import com.dicoding.asclepius.helper.ImageClassifierHelper
import com.dicoding.asclepius.local.HistoryEntity
import com.dicoding.asclepius.utils.HistoryAdapter
import com.dicoding.asclepius.utils.ViewModelFactory
import com.dicoding.asclepius.view.history.HistoryActivity
import com.dicoding.asclepius.view.history.HistoryViewModel
import com.dicoding.asclepius.view.result.ResultActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.tensorflow.lite.task.vision.classifier.Classifications
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val mainViewModel: MainViewModel by viewModels()

    private var currentImageUri: Uri? = null
    private val historyViewModel: HistoryViewModel by viewModels {
        ViewModelFactory.getInstance(application)
    }

    companion object{
        private val REQUIRED_PERMISSION = Manifest.permission.READ_EXTERNAL_STORAGE
    }

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                Log.d("PERMISSION","Permission request granted")
            } else {
                Log.d("PERMISSION","Permission request denied")
            }
        }

    private fun allPermissionsGranted() =
        ContextCompat.checkSelfPermission(this, REQUIRED_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        mainViewModel.imageUri.observe(this){ uri->
            if(uri != null){
                currentImageUri = uri
                showImage()
            }
        }

        mainViewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.progressBar.visibility = android.view.View.VISIBLE
                binding.analyzeButton.isEnabled = false
                binding.previewImageView.visibility = android.view.View.INVISIBLE
            } else {
                binding.progressBar.visibility = android.view.View.GONE
                binding.analyzeButton.isEnabled = true
                binding.previewImageView.visibility = android.view.View.VISIBLE
            }
        }


        if (!allPermissionsGranted()) {
            requestPermissionLauncher.launch(REQUIRED_PERMISSION)
        }

        binding.apply {
            galleryButton.setOnClickListener { startGallery() }
            previewImageView.setOnClickListener { showImage() }
            analyzeButton.setOnClickListener {
                currentImageUri?.let{
                    analyzeImage(it)
                }?: showToast(getString(R.string.no_image_selected))
            }

        }

        binding.seeAll.setOnClickListener{
            val historyIntent = Intent(this, HistoryActivity::class.java)
            startActivity(historyIntent)
        }

        val historyAdapter = HistoryAdapter()
        binding.rvHistory.adapter = historyAdapter

        historyViewModel.historyListLimit_3.observe(this){
            historyAdapter.submitList(it)
        }
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.rvHistory.layoutManager = layoutManager

        historyViewModel.historyListLimit_3.observe(this) { historyList ->
            if (historyList.isNullOrEmpty()) {
                binding.iconHistoryEmpty.visibility = android.view.View.VISIBLE
                binding.textHistoryEmpty.visibility = android.view.View.VISIBLE
                binding.rvHistory.visibility = android.view.View.GONE
                binding.seeAll.visibility = android.view.View.GONE
            } else {
                binding.iconHistoryEmpty.visibility = android.view.View.GONE
                binding.textHistoryEmpty.visibility = android.view.View.GONE
                binding.rvHistory.visibility = android.view.View.VISIBLE
                binding.seeAll.visibility = android.view.View.VISIBLE
                historyAdapter.submitList(historyList)
            }
        }

    }

    private fun startGallery() {
        launchGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private val launchGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->

        if (uri != null) {
            UCrop.of(uri, Uri.fromFile(cacheDir.resolve("${System.currentTimeMillis()}.jpg")))
                .withAspectRatio(16f, 9f)
                .withMaxResultSize(2000, 2000)
                .start(this)
        }
    }

    @Deprecated("This method has been deprecated in favor of using the Activity Result API\n      which brings increased type safety via an {@link ActivityResultContract} and the prebuilt\n      contracts for common intents available in\n      {@link androidx.activity.result.contract.ActivityResultContracts}, provides hooks for\n      testing, and allow receiving results in separate, testable classes independent from your\n      activity. Use\n      {@link #registerForActivityResult(ActivityResultContract, ActivityResultCallback)}\n      with the appropriate {@link ActivityResultContract} and handling the result in the\n      {@link ActivityResultCallback#onActivityResult(Object) callback}.")
    @SuppressLint("MissingSuperCall", "NewApi")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if(resultCode == RESULT_OK && requestCode == UCrop.REQUEST_CROP){
            val resultUri = UCrop.getOutput(data!!)
            if (resultUri != null) {
                mainViewModel.setImageUri(resultUri)
            }
        } else if(resultCode == UCrop.RESULT_ERROR) {
            val cropError = UCrop.getError(data!!)
            showToast(cropError.toString())
        }
    }

    private fun showImage() {
        currentImageUri?.let {
            binding.previewImageView.setImageURI(it)
            binding.analyzeButton.visibility = android.view.View.VISIBLE
            binding.galleryButton.apply {
                text = getString(R.string.change_image)
            }
        }
    }

    private fun analyzeImage(image: Uri) {
        val imageClassifier = ImageClassifierHelper(
            context = this,
            classifierListener = object : ImageClassifierHelper.ClassifierListener {
                override fun onError(error: String) {
                    showToast(error)
                }

                override fun onResults(results: List<Classifications>?) {
                    val result = results?.joinToString {
                        val threshold = (it.categories[0].score * 100).toInt()
                        "${it.categories?.firstOrNull()?.label} $threshold%"
                    }
                    if (result != null) {
                        val data = HistoryEntity(date = convertMillisToDateString(System.currentTimeMillis()), uri = image.toString(), result = result)

                        lifecycleScope.launch(Dispatchers.IO) {
                            this@MainActivity.runOnUiThread{
                                moveToResult(image, result)
                                historyViewModel.addHistory(data)
                            }
                        }
                    }
                }
            }
        )
        imageClassifier.classifyStaticImage(image)
    }

    private fun moveToResult(image: Uri, result: String) {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("image", image.toString())
        intent.putExtra("result", result)
        startActivity(intent)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun convertMillisToDateString(millis: Long): String {
        val simpleDataFormat = SimpleDateFormat("yyyy-MM-dd | HH:mm", Locale.getDefault())
        val calendar = Calendar.getInstance()
        return simpleDataFormat.format(calendar.time)
    }

}