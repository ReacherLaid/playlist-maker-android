package ru.shevyrev.playlistmaker.data.network

import ru.shevyrev.playlistmaker.data.dto.BaseResponse
import ru.shevyrev.playlistmaker.data.dto.TracksSearchRequest
import ru.shevyrev.playlistmaker.domain.NetworkClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class RetrofitNetworkClient : NetworkClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesService = retrofit.create(ITunesApiService::class.java)

    override suspend fun doRequest(dto: Any): BaseResponse {
        return try {
            when (dto) {
                is TracksSearchRequest -> {
                    val response = iTunesService.searchTracks(dto.expression)
                    response.resultCode = 200
                    response
                }

                else -> BaseResponse().apply { resultCode = 400 }
            }
        } catch (_: IOException) {
            BaseResponse().apply {
                resultCode = -1
            }
        } catch (_: Exception) {
            BaseResponse().apply {
                resultCode = -2
            }
        }
    }
}
