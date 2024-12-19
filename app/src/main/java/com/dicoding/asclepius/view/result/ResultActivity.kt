package com.dicoding.asclepius.view.result

import android.graphics.Typeface
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.asclepius.R
import com.dicoding.asclepius.utils.ResultUtils
import com.dicoding.asclepius.databinding.ActivityResultBinding
import com.dicoding.asclepius.remote.response.ArticlesItem
import com.dicoding.asclepius.utils.ArticleAdapter

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding
    private val resultViewModel: ResultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setActionBar()

        val image = Uri.parse(intent.getStringExtra("image"))
        val result = intent.getStringExtra("result")
        
        image?.let {
            binding.resultImage.setImageURI(it)
        }
        result?.let{
            binding.resultText.text = it
        }
        val layoutManager = LinearLayoutManager(this)
        binding.rvArticles.layoutManager = layoutManager

        resultViewModel.articles.observe(this){
            articles->
            when(articles){
                is ResultUtils.Error -> Log.e("ResultActivity", "Error: $articles")
                is ResultUtils.Loading -> binding.shimmerLayout.startShimmer()
                is ResultUtils.Success -> {
                    showRecyclerView()
                    setArticlesData(articles.data)
                }
            }
        }

        resultViewModel.isLoading.observe(this){
            isLoading ->
            if (isLoading){
                binding.shimerResult.visibility = View.VISIBLE
                binding.resultText.visibility = View.GONE
                binding.rvArticles.visibility = View.GONE
            }else{
                binding.shimerResult.visibility = View.GONE
                binding.resultText.visibility = View.VISIBLE
                binding.rvArticles.visibility = View.VISIBLE
            }
        }
    }

    private fun setArticlesData(article:List<ArticlesItem>)  {
        val adapter = ArticleAdapter()
        adapter.submitList(article)
        binding.rvArticles.adapter = adapter
    }

    private fun showRecyclerView() {
        binding.shimmerLayout.apply {
            stopShimmer()
            visibility = View.GONE
        }
        binding.rvArticles.visibility = View.VISIBLE
    }

    private fun setActionBar() {
        supportActionBar?.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.white_bg_action_bar))
        supportActionBar?.elevation = 0f
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayShowCustomEnabled(true)
        supportActionBar?.apply {
            val textView = TextView(this@ResultActivity).apply {
                text = context.getString(R.string.kembali)
                textSize = 16f
                setTypeface(typeface, Typeface.NORMAL)
                setTextColor(ContextCompat.getColor(context, R.color.black))
                setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                gravity = Gravity.START
            }
            setCustomView(
                textView,
                ActionBar.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT,
                    ActionBar.LayoutParams.WRAP_CONTENT,
                    Gravity.START
                )

            )
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}