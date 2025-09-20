package com.example.vastplayer

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import okhttp3.ResponseBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

interface VastApiService {
    @GET
    suspend fun getVastXml(@Url url: String): Response<ResponseBody>
}

class VastService {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://example.com/") // Base URL is required but we use full URLs
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    private val apiService = retrofit.create(VastApiService::class.java)
    
    suspend fun fetchVastXml(vastUrl: String): Result<String> {
        return try {
            val response = apiService.getVastXml(vastUrl)
            if (response.isSuccessful) {
                val xmlContent = response.body()?.string() ?: ""
                Result.success(xmlContent)
            } else {
                Result.failure(Exception("HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun validateVastXml(xmlContent: String): Boolean {
        // Basic VAST XML validation
        return xmlContent.contains("<VAST") && 
               xmlContent.contains("</VAST>") &&
               (xmlContent.contains("<Linear") || xmlContent.contains("<NonLinear"))
    }
}