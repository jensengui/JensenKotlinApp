package com.example.jensenkotlinapp.core.network.mock

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class TestResponse(
    val id: String,
    val name: String,
)

interface TestApiService {
    @GET("test")
    suspend fun getTest(): TestResponse

    @POST("test")
    suspend fun postTest(
        @Body body: TestResponse,
    ): TestResponse
}
