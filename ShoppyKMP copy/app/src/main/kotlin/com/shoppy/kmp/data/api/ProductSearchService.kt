package com.shoppy.kmp.data.api

import com.shoppy.kmp.BuildConfig
import com.shoppy.kmp.data.model.Product
import com.shoppy.kmp.data.model.ShoppingSearchResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ProductSearchService {

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun search(query: String): List<Product> {
        return try {
            val response: ShoppingSearchResponse = client.post(SERPER_API_URL) {
                header("X-API-KEY", BuildConfig.SERPER_API_KEY)
                contentType(ContentType.Application.Json)
                setBody(mapOf("q" to query))
            }.body()

            response.shopping.map { it.toProduct() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun close() {
        client.close()
    }

    companion object {
        private const val SERPER_API_URL = "https://google.serper.dev/shopping"
    }
}
