package com.toki.weather.data.remote

import kotlin.math.roundToInt

/** totalCount까지 모든 페이지를 읽는다. 중간 실패 시 불완전한 예보를 반환하지 않는다. */
suspend fun fetchAllKmaItems(fetchPage: suspend (Int) -> KmaResponse): List<KmaResponse.Item> {
    val items = mutableListOf<KmaResponse.Item>()
    val seen = HashSet<KmaResponse.Item>()
    var pageNumber = 1
    var totalCount: Int? = null
    do {
        val response = fetchPage(pageNumber)
        val pageItems = requireKmaItems(response)
        val pageTotal = response.response?.body?.totalCount
            ?: throw IllegalStateException("KMA response has no body")
        if (totalCount == null) totalCount = pageTotal
        check(pageTotal == totalCount && pageItems.isNotEmpty()) { "KMA forecast page is incomplete" }
        check(pageItems.none { it in seen }) { "KMA forecast page is repeated" }
        seen.addAll(pageItems)
        items.addAll(pageItems)
        check(items.size <= totalCount) { "KMA forecast item count is inconsistent" }
        pageNumber++
    } while (items.size < totalCount)
    return items
}

class KmaNoDataException : IllegalStateException("KMA data unavailable")

fun requireKmaItems(response: KmaResponse): List<KmaResponse.Item> {
    val envelope = response.response ?: throw IllegalStateException("KMA response has no envelope")
    val header = envelope.header ?: throw IllegalStateException("KMA response has no header")
    val resultCode = header.resultCode ?: throw IllegalStateException("KMA response has no resultCode")
    if (resultCode == "03") throw KmaNoDataException()
    check(resultCode == "00") { "KMA request failed" }
    return envelope.body?.items?.item
        ?: throw IllegalStateException("KMA response has no items")
}

fun requireCurrentTemperature(items: List<KmaResponse.Item>): Int =
    items.firstOrNull { it.category == "T1H" }
        ?.value?.toDoubleOrNull()?.takeIf { it.isFinite() }?.roundToInt()
        ?: throw IllegalStateException("KMA response has no valid current temperature")

fun currentHumidity(items: List<KmaResponse.Item>): Int? =
    items.firstOrNull { it.category == "REH" }
        ?.value?.toDoubleOrNull()?.takeIf { it.isFinite() }?.roundToInt()?.takeIf { it in 0..100 }

fun forecastTemperature(items: List<KmaResponse.Item>, date: String, category: String): Int? =
    items.firstOrNull { it.category == category && it.fcstDate == date }
        ?.fcstValue?.toDoubleOrNull()?.takeIf { it.isFinite() }?.roundToInt()
