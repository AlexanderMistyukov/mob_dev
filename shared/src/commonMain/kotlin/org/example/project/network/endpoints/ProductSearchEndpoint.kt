package org.example.project.network.endpoints

import io.ktor.resources.Resource
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import org.example.project.network.APIEndpoint
import org.example.project.network.CalledWith
import org.example.project.network.Method

// Путь берётся из демо-API: https://dummyjson.com/products/search?q=...&limit=...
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

// Товар каталога: для варианта 9 нужны название и рейтинг (число от 0 до 5),
// категория показывается подписью над названием
@Serializable
@JsonIgnoreUnknownKeys
@OptIn(ExperimentalSerializationApi::class)
data class Product(
    val id: Int,
    val title: String,
    val rating: Double,
    val category: String = "",
)
