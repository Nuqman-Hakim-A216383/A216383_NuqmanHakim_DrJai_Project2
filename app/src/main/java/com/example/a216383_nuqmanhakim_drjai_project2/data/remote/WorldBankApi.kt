package com.example.a216383_nuqmanhakim_drjai_project2.data.remote

import com.google.gson.JsonArray
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ================================================================
// PROJECT 2 - REST API (Retrofit)
// World Bank Open Data, free and no API key.
// Full URL example:
// https://api.worldbank.org/v2/country/MY/indicator/GOV_WGI_CC_EST?format=json
//
// "Control of Corruption" estimate: about -2.5 (weak) to +2.5 (strong)
// ================================================================

// The indicator code. If the API returns nothing, try "CC.EST" here.
const val CORRUPTION_INDICATOR = "GOV_WGI_CC_EST"

interface WorldBankApi {
    // Retrofit builds the URL from these annotations
    @GET("v2/country/{country}/indicator/{indicator}")
    suspend fun getIndicator(
        @Path("country") country: String,
        @Path("indicator") indicator: String = CORRUPTION_INDICATOR,
        @Query("format") format: String = "json",
        @Query("per_page") perPage: Int = 30
    ): JsonArray   // World Bank sends [ {page info}, [ data... ] ]
}

// One year of data, after we read the JSON
data class IndicatorPoint(
    val year: String,
    val value: Double
)

// ONE Retrofit object for the whole app (singleton)
object RetrofitClient {
    private const val BASE_URL = "https://api.worldbank.org/"

    val api: WorldBankApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())  // JSON -> Kotlin
            .build()
            .create(WorldBankApi::class.java)
    }
}
