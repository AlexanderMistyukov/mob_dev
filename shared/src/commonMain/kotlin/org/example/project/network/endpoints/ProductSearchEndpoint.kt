package org.example.project.network.endpoints

import io.ktor.resources.Resource
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import org.example.project.network.APIEndpoint
import org.example.project.network.CalledWith
import org.example.project.network.Method

// Путь демо-API: https://dummyjson.com/products/search?q=...&limit=...
@Resource("/products/search")
@CalledWith(Method.GET)
data class ProductSearchEndpoint(
    @SerialName("q") val query: String,
    @SerialName("limit") val limit: Int = 10,
) : APIEndpoint<Unit, ProductSearchEndpoint.Response> {
    @Serializable
    @JsonIgnoreUnknownKeys
    @OptIn(ExperimentalSerializationApi::class)
    data class Response(
        val products: List<Product>,
        val total: Int,
    )
}

// Для варианта 9 нужны название, рейтинг и необязательная ссылка на миниатюру.
@Serializable
@JsonIgnoreUnknownKeys
@OptIn(ExperimentalSerializationApi::class)
data class Product(
    val id: Int,
    val title: String,
    val rating: Double,
    val category: String = "",
    val thumbnail: String? = null,
)
