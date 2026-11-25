package com.medget.data.api

import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.ContactMessage
import com.medget.data.GeoDivision
import com.medget.data.HomeFeed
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

/**
 * Everything the app needs from the distributor's backend. `docs/API.md` describes the matching
 * REST endpoints; [HttpMedgetApi] calls them and [FakeMedgetApi] serves demo data offline.
 */
interface MedgetApi {
    suspend fun login(phone: String, password: String): Session
    suspend fun register(registration: Registration): Session
    suspend fun requestOtp(phone: String)

    /** Returns a short-lived token that authorises [resetPassword]. */
    suspend fun verifyOtp(phone: String, code: String): String
    suspend fun resetPassword(resetToken: String, password: String)
    suspend fun changePassword(current: String, new: String)

    suspend fun profile(): Profile
    suspend fun updateProfile(profile: Profile): Profile

    suspend fun home(): HomeFeed
    suspend fun categories(): List<Category>
    suspend fun brands(): List<Brand>
    suspend fun products(query: ProductQuery): List<Product>
    suspend fun product(id: String): Product

    suspend fun placeOrder(request: PlaceOrderRequest): Order

    /** What the bag will cost: offers and delivery charge applied. */
    suspend fun quote(lines: List<PlaceOrderLine>): Quote

    /** Whether the service is in maintenance. Always answers, even during maintenance. */
    suspend fun status(): MaintenanceStatus

    /** Delivery locations the distributor serves, with their charges. Empty means "use the built-in list". */
    suspend fun locations(): List<GeoDivision>

    /** Newest first. */
    suspend fun orders(): List<Order>
    suspend fun order(id: String): Order

    /** Newest first. */
    suspend fun notifications(): List<Notice>
    suspend fun markNotificationsRead(ids: List<String>)

    suspend fun requestProduct(request: ProductRequest)
    suspend fun sendMessage(message: ContactMessage)
    suspend fun support(): SupportInfo

    /** Registers this device for push notifications (FCM / APNs token). */
    suspend fun registerDevice(token: String, platform: String)
}

/** Failures the UI knows how to explain. */
sealed class ApiException(message: String) : Exception(message) {
    /** No connection, DNS failure or timeout. */
    class Offline : ApiException("offline")

    /** The session token is missing or expired; the user must sign in again. */
    class Unauthorized : ApiException("unauthorized")

    /** The server rejected the request with a message meant for the user. */
    class Rejected(message: String) : ApiException(message)

    class Server(val code: Int) : ApiException("server error $code")

    /** The distributor has switched the app into maintenance; [message] says why and [until] when it returns. */
    class Maintenance(message: String, val until: Long? = null) : ApiException(message)
}
