package com.example.myapplication.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.myapplication.data.dto.BaseResponse
import com.example.myapplication.data.dto.TracksSearchRequest
import com.example.myapplication.domain.NetworkClient
import com.example.myapplication.domain.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class RetrofitNetworkClient(private val context: Context) : NetworkClient {

    private val iTunesBaseUrl = "https://itunes.apple.com/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(iTunesBaseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesService = retrofit.create(ITunesApi::class.java)

    override suspend fun doRequest(dto: Any): Response {
        if (!isConnected()) {
            return BaseResponse().apply { resultCode = -1 }
        }

        if (dto !is TracksSearchRequest) {
            return BaseResponse().apply { resultCode = 400 }
        }

        return try {
            val response = iTunesService.search(dto.expression).execute()
            val body = response.body()
            if (body != null) {
                body.apply { resultCode = response.code() }
            } else {
                BaseResponse().apply { resultCode = response.code() }
            }
        } catch (e: IOException) {
            BaseResponse().apply { resultCode = -1 }
        } catch (e: Exception) {
            BaseResponse().apply { resultCode = 500 }
        }
    }

    private fun isConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        return capabilities?.let {
            it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } ?: false
    }
}