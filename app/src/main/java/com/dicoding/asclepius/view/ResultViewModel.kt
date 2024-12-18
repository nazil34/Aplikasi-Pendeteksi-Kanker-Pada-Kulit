package com.dicoding.asclepius.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicoding.asclepius.ResultUtils
import com.dicoding.asclepius.remote.response.ArticlesItem
import com.dicoding.asclepius.remote.retrofit.ApiConfig
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ResultViewModel:ViewModel() {
    private val _articles = MutableLiveData<ResultUtils<List<ArticlesItem>>>()
    val articles = _articles

    init {
        getArticles()
    }

    private fun getArticles() {
        viewModelScope.launch{
            try {
                _articles.value = ResultUtils.Loading
                val response = ApiConfig.getApiService().getArticles()
                if (response.status == "ok") {
                    _articles.value = ResultUtils.Success(response.articles)
                }
            } catch (e: HttpException){
                _articles.value = ResultUtils.Error(e.message())
            }
        }
    }

}