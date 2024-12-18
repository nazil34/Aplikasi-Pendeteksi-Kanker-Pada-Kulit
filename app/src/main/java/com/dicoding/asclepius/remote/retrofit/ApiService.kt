package com.dicoding.asclepius.remote.retrofit

import com.dicoding.asclepius.BuildConfig
import com.dicoding.asclepius.remote.response.Articles
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("everything")
    suspend fun getArticles(
        @Query("q") query: String = "cancer",
        @Query("sortBy") sortBy: String = "publishAt",
        @Query("apiKey") apiKey: String = BuildConfig.API_KEY
    ): Articles
}