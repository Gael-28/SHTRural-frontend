package com.example.sht_rural

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ApiClient {
    private const val BASE_URL = "https://shtrural-backend-production.up.railway.app"

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    suspend fun enviarExpediente(expediente: Expediente): Boolean {
        return try {
            val response = client.post("$BASE_URL/api/expedientes") {
                contentType(ContentType.Application.Json)
                setBody(expediente)
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun obtenerExpedientesNube(): List<Expediente> {
        return try {
            client.get("$BASE_URL/api/expedientes").body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}