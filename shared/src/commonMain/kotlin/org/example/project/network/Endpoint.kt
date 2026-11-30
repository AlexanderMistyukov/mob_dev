// Лаб. работа 5
// Вариант 9
package org.example.project.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.plugins.resources.request
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialInfo
import kotlinx.serialization.serializer

// Общий контракт метода API: тип запроса и тип ответа связаны с классом ресурса
interface APIEndpoint<REQUEST, RESPONSE>

// Аннотация-метаданные: каким HTTP-методом выполняется запрос
@SerialInfo
@OptIn(ExperimentalSerializationApi::class)
annotation class CalledWith(val method: Method)

// Аннотации не могут хранить произвольные классы, поэтому метод перенесён в перечисление
enum class Method(val method: HttpMethod) {
    HEAD(HttpMethod.Head),
    GET(HttpMethod.Get),
    POST(HttpMethod.Post),
    PUT(HttpMethod.Put),
    PATCH(HttpMethod.Patch),
    DELETE(HttpMethod.Delete),
    OPTIONS(HttpMethod.Options),
}

@OptIn(ExperimentalSerializationApi::class)
suspend inline fun <
    reified Endpoint : APIEndpoint<Request, Response>,
    reified Request,
    reified Response,
    > HttpClient.requestEndpoint(
    endpoint: Endpoint,
    body: Request,
    builder: HttpRequestBuilder.() -> Unit = {},
): Result<Response> = runCatching<Response> {
    val response = request(endpoint) {
        val annotations = serializer<Endpoint>().descriptor.annotations
        val calledWith = annotations.filterIsInstance<CalledWith>()
            .firstOrNull() ?: error("APIEndpoint requires @CalledWith annotation")
        method = calledWith.method.method
        if (body != Unit) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        expectSuccess = true
        builder()
    }
    response.body()
}.onFailure {
    // отменённую корутину нельзя «проглотить»
    if (it is CancellationException) throw it
    it.printStackTrace()
}

// вызов метода API без тела запроса
suspend inline fun <
    reified Endpoint : APIEndpoint<Unit, Response>,
    reified Response,
    > HttpClient.requestEndpoint(
    endpoint: Endpoint,
    builder: HttpRequestBuilder.() -> Unit = {},
): Result<Response> = requestEndpoint(endpoint, Unit, builder)
