package com.dicoding.asclepius.utils

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dicoding.asclepius.databinding.ArticlesCardBinding
import com.dicoding.asclepius.remote.response.ArticlesItem

class ArticleAdapter: ListAdapter<ArticlesItem, ArticleAdapter.MyViewHolder>(DIFF_CALLBACK) {

    class MyViewHolder (private val binding: ArticlesCardBinding): RecyclerView.ViewHolder(binding.root){
        fun bind(articlesItem: ArticlesItem){
            binding.articleTitle.text = articlesItem.title
            binding.articleDesc.text = articlesItem.description
            if(articlesItem.urlToImage!=null){
                Glide.with(binding.articleImage.context)
                    .load(articlesItem.urlToImage)
                    .into(binding.articleImage)
            }

            binding.root.setOnClickListener{
                val intentUrl = Intent(Intent.ACTION_VIEW, Uri.parse(articlesItem.url))
                binding.root.context.startActivity(intentUrl)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ArticlesCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val articles = getItem(position)
        holder.bind(articles)
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ArticlesItem>() {
            override fun areItemsTheSame(oldItem: ArticlesItem, newItem: ArticlesItem): Boolean {
                return oldItem == newItem
            }
            override fun areContentsTheSame(oldItem: ArticlesItem, newItem: ArticlesItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}