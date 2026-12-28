package com.toki.weather.data.remote

import com.google.gson.annotations.SerializedName

/**
 * 기상청 API 응답 모델
 */
data class KmaResponse(
    val response: Response? = null
) {
    data class Response(
        val header: Header? = null,
        val body: Body? = null
    )

    data class Header(
        val resultCode: String? = null,
        val resultMsg: String? = null
    )

    data class Body(
        val items: Items? = null,
        val totalCount: Int = 0
    )

    data class Items(
        val item: List<Item>? = null
    )

    data class Item(
        val baseDate: String,
        val baseTime: String,
        val category: String,
        val fcstDate: String?,
        val fcstTime: String?,
        val fcstValue: String?,
        @SerializedName("obsrValue") val obsrValue: String?,
        val nx: Int,
        val ny: Int
    ) {
        /**
         * 실황 데이터(obsrValue)와 예보 데이터(fcstValue) 통합 접근
         */
        val value: String
            get() = obsrValue ?: fcstValue ?: ""
    }
}
