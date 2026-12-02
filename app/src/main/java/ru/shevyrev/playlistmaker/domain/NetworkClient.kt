package ru.shevyrev.playlistmaker.domain

import ru.shevyrev.playlistmaker.data.dto.BaseResponse

interface NetworkClient {
    suspend fun doRequest(dto: Any): BaseResponse
}
