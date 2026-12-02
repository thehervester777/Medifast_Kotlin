package com.medget.data.api

import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.ContactMessage
import com.medget.data.Conversation
import com.medget.data.Rewards
import com.medget.data.WheelPrize
import com.medget.data.GeoDivision
import com.medget.data.HomeFeed
import com.medget.data.LiveState
import com.medget.data.MaintenanceStatus
import com.medget.data.Notice
import com.medget.data.Order
import com.medget.data.PlaceOrderLine
import com.medget.data.PlaceOrderRequest
import com.medget.data.Quote
import com.medget.data.Product
import com.medget.data.ProductQuery
import com.medget.data.ProductRequest
import com.medget.data.Profile
import com.medget.data.Registration
import com.medget.data.Session
import com.medget.data.SupportInfo
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.timeout
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.http.contentType

val ApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
}

/**
 * REST client for the endpoints in `docs/API.md`.
 *
 * - Sends the session token as `Authorization: Bearer …` on every request.
 * - Retries GET requests (never orders or other writes) on connection failures and 5xx responses.
 * - Turns failures into [ApiException]s; a 401 also calls [onUnauthorized] so the app signs out.
 */
class HttpMedgetApi(
    private val baseUrl: String,
    private val token: () -> String?,
    private val onUnauthorized: () -> Unit,
    engine: HttpClientEngine? = null,
    private val onMaintenance: (ApiException.Maintenance) -> Unit = {},
) : MedgetApi {

    private val client: HttpClient = if (engine != null) HttpClient(engine) { configure() } else HttpClient { configure() }

    private fun HttpClientConfig<*>.configure() {
        expectSuccess = false
        install(ContentNegotiation) { json(ApiJson) }
        install(HttpTimeout) { requestTimeoutMillis = 20_000 }
        install(HttpRequestRetry) {
            maxRetries = 2
            retryIf { request, response -> request.method == HttpMethod.Get && response.status.value >= 500 }
            retryOnExceptionIf { request, cause -> request.method == HttpMethod.Get && cause !is CancellationException }
            exponentialDelay()
        }
        defaultRequest {
            url(baseUrl.trimEnd('/') + "/")
            contentType(ContentType.Application.Json)
            token()?.let { bearerAuth(it) }
        }
    }

    @Serializable
    private class ErrorBody(val message: String? = null, val until: Long? = null)

    @Serializable
    private class QuoteBody(val lines: List<PlaceOrderLine>, val delivery: String = "standard")

    @Serializable
    private class ReasonBody(val reason: String = "")

    @Serializable
    private class ReplyBody(val message: String)

    @Serializable
    private class LoginBody(val phone: String, val password: String)

    @Serializable
    private class PhoneBody(val phone: String)

    @Serializable
    private class VerifyBody(val phone: String, val code: String)

    @Serializable
    private class VerifyResult(val resetToken: String)

    @Serializable
    private class ResetBody(val resetToken: String, val password: String)

    @Serializable
    private class ChangePasswordBody(val current: String, val new: String)

    @Serializable
    private class ReadBody(val ids: List<String>)

    @Serializable
    private class DeviceBody(val token: String, val platform: String)

    private suspend fun send(block: suspend HttpClient.() -> HttpResponse): HttpResponse {
        val response = try {
            client.block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            throw ApiException.Offline()
        }
        when {
            response.status.isSuccess() -> return response
            response.status == HttpStatusCode.Unauthorized -> {
                onUnauthorized()
                throw ApiException.Unauthorized()
            }
            response.status == HttpStatusCode.ServiceUnavailable -> {
                // 503 with a message means "maintenance"; a bare 503 is just a server problem.
                val body = runCatching { ApiJson.decodeFromString(ErrorBody.serializer(), response.bodyAsText()) }.getOrNull()
                if (body?.message == null) throw ApiException.Server(503)
                val e = ApiException.Maintenance(body.message, body.until)
                onMaintenance(e)
                throw e
            }
            response.status.value in 400..499 -> {
                val message = runCatching { ApiJson.decodeFromString(ErrorBody.serializer(), response.bodyAsText()).message }.getOrNull()
                throw ApiException.Rejected(message ?: "Request was rejected (${response.status.value})")
            }
            else -> throw ApiException.Server(response.status.value)
        }
    }

    override suspend fun login(phone: String, password: String): Session =
        send { post("auth/login") { setBody(LoginBody(phone, password)) } }.body()

    override suspend fun register(registration: Registration): Session =
        send { post("auth/register") { setBody(registration) } }.body()

    override suspend fun requestOtp(phone: String) {
        send { post("auth/otp") { setBody(PhoneBody(phone)) } }
    }

    override suspend fun verifyOtp(phone: String, code: String): String =
        send { post("auth/otp/verify") { setBody(VerifyBody(phone, code)) } }.body<VerifyResult>().resetToken

    override suspend fun resetPassword(resetToken: String, password: String) {
        send { post("auth/password/reset") { setBody(ResetBody(resetToken, password)) } }
    }

    override suspend fun changePassword(current: String, new: String) {
        send { post("me/password") { setBody(ChangePasswordBody(current, new)) } }
    }

    override suspend fun profile(): Profile = send { get("me") }.body()

    override suspend fun updateProfile(profile: Profile): Profile = send { put("me") { setBody(profile) } }.body()

    override suspend fun home(): HomeFeed = send { get("home") }.body()

    override suspend fun categories(): List<Category> = send { get("categories") }.body()

    override suspend fun brands(): List<Brand> = send { get("brands") }.body()

    override suspend fun products(query: ProductQuery): List<Product> = send {
        get("products") {
            if (query.search.isNotBlank()) parameter("q", query.search.trim())
            query.categories.forEach { parameter("category", it) }
            query.brands.forEach { parameter("brand", it) }
            query.collection?.let { parameter("collection", it.name) }
            parameter("sort", query.sort.name)
            query.minPrice?.let { parameter("minPrice", it) }
            query.maxPrice?.let { parameter("maxPrice", it) }
        }
    }.body()

    override suspend fun product(id: String): Product = send { get("products/$id") }.body()

    override suspend fun placeOrder(request: PlaceOrderRequest): Order = send { post("orders") { setBody(request) } }.body()

    override suspend fun quote(lines: List<PlaceOrderLine>, express: Boolean): Quote =
        send { post("orders/quote") { setBody(QuoteBody(lines, if (express) "express" else "standard")) } }.body()

    override suspend fun requestCancel(orderId: String, reason: String): Order =
        send { post("orders/$orderId/cancel-request") { setBody(ReasonBody(reason)) } }.body()

    override suspend fun rewards(): Rewards = send { get("rewards") }.body()

    override suspend fun spin(orderId: String): WheelPrize = send { post("orders/$orderId/spin") }.body()

    override suspend fun conversations(): List<Conversation> = send { get("support/tickets") }.body()

    override suspend fun replyConversation(id: String, message: String): Conversation =
        send { post("support/tickets/$id/reply") { setBody(ReplyBody(message)) } }.body()

    override suspend fun chat(message: String): List<Conversation> =
        send { post("support/chat") { setBody(ReplyBody(message)) } }.body()

    override suspend fun status(): MaintenanceStatus = send { get("status") }.body()

    override suspend fun live(key: String): LiveState = send {
        get("live") {
            parameter("key", key)
            // The server holds the request for up to ~22 s, longer than the usual 20 s limit.
            timeout { requestTimeoutMillis = 40_000 }
        }
    }.body()

    override suspend fun locations(): List<GeoDivision> = send { get("locations") }.body()

    override suspend fun orders(): List<Order> = send { get("orders") }.body()

    override suspend fun order(id: String): Order = send { get("orders/$id") }.body()

    override suspend fun notifications(): List<Notice> = send { get("notifications") }.body()

    override suspend fun markNotificationsRead(ids: List<String>) {
        send { post("notifications/read") { setBody(ReadBody(ids)) } }
    }

    override suspend fun requestProduct(request: ProductRequest) {
        send { post("product-requests") { setBody(request) } }
    }

    override suspend fun sendMessage(message: ContactMessage) {
        send { post("support/messages") { setBody(message) } }
    }

    override suspend fun support(): SupportInfo = send { get("support") }.body()

    override suspend fun registerDevice(token: String, platform: String) {
        send { post("devices") { setBody(DeviceBody(token, platform)) } }
    }
}
