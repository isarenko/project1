package com.aaa.perevozki

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.builtins.ListSerializer
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.builtins.serializer



@Serializable
data class Driver(
    @SerialName("phone") val phoneNumber: String
)



object SupabaseApi {
    private const val SUPABASE_URL = "https://eburzjuebepswziqqipz.supabase.co/rest/v1"

    private const val SUPABASE_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVidXJ6anVlYmVwc3d6aXFxaXB6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTA0Mjg5NDYsImV4cCI6MjA2NjAwNDk0Nn0.W-hEtRxid1qT-GNEwE9b-sNFPWh-0pUI24RRy2nMaCw"

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun checkPhoneExistsInDrivers(phone: String): Boolean {
        val response: HttpResponse = client.get("$SUPABASE_URL/drivers") {
            headers {
                append("apikey", SUPABASE_KEY)
                append("MainActivity", "Bearer $SUPABASE_KEY")
            }
            parameter("select", "phone")
            parameter("phone", "eq.$phone")
        }

        val responseText = response.bodyAsText()
        println("Response from server (drivers): $responseText")

        val drivers: List<Driver> = if (responseText.trim().startsWith("[")) {
            Json.decodeFromString(ListSerializer(Driver.serializer()), responseText)
        } else {
            emptyList()
        }

        return drivers.isNotEmpty()
    }
}
