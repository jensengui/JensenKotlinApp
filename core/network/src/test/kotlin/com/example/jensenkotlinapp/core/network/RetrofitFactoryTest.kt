package com.example.jensenkotlinapp.core.network

import okhttp3.OkHttpClient
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit

class RetrofitFactoryTest {

    @Test
    fun `create Retrofit with default config`() {
        val retrofit = RetrofitFactory.create()
        assertNotNull(retrofit)
    }

    @Test
    fun `create Retrofit with custom OkHttpClient`() {
        val client = OkHttpClientFactory.create()
        val retrofit = RetrofitFactory.create(okHttpClient = client)
        assertNotNull(retrofit)
    }

    @Test
    fun `create Retrofit can create service`() {
        val retrofit = RetrofitFactory.create()
        val service = retrofit.create(RetrofitFactoryTestService::class.java)
        assertNotNull(service)
    }

    @Test
    fun `OkHttpClientFactory creates non-null client`() {
        val client = OkHttpClientFactory.create()
        assertNotNull(client)
        assertTrue(client.connectTimeoutMillis > 0)
    }
}

internal interface RetrofitFactoryTestService {
    @retrofit2.http.GET("ping")
    suspend fun ping(): String
}
