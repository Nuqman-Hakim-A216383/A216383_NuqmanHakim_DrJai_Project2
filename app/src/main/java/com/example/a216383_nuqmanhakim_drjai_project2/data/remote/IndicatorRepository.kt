package com.example.a216383_nuqmanhakim_drjai_project2.data.remote

import com.google.gson.JsonArray

// ================================================================
// Repository for the API: calls Retrofit, then turns the raw JSON
// into a clean List<IndicatorPoint> for the ViewModel.
// ================================================================
class IndicatorRepository(private val api: WorldBankApi = RetrofitClient.api) {

    suspend fun getCorruptionScores(countryCode: String): List<IndicatorPoint> {
        val response: JsonArray = api.getIndicator(country = countryCode)
        return parse(response)
    }

    // Element [0] = page info, element [1] = list of years
    private fun parse(response: JsonArray): List<IndicatorPoint> {
        if (response.size() < 2 || !response[1].isJsonArray) {
            throw IllegalStateException("Tiada data daripada World Bank.")
        }
        return response[1].asJsonArray.mapNotNull { element ->
            val item = element.asJsonObject
            val value = item.get("value")
            if (value == null || value.isJsonNull) {
                null                                    // skip years with no value
            } else {
                IndicatorPoint(
                    year = item.get("date").asString,
                    value = value.asDouble
                )
            }
        }.sortedByDescending { it.year }               // newest first
    }
}
