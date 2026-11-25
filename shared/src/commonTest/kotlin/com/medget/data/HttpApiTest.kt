package com.medget.data

import com.medget.data.api.ApiException
import com.medget.data.api.HttpMedgetApi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HttpApiTest {
    private val requests = mutableListOf<HttpRequestData>()
    private var signedOut = false

    private fun api(token: String? = "tok", reply: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): HttpMedgetApi {
        val engine = MockEngine { request ->
            requests += request
            reply(request)
        }
        return HttpMedgetApi("https://api.example.com/v1", { token }, { signedOut = true }, engine)
    }

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    @Test
    fun loginPostsCredentialsAndReadsTheSession() = runTest {
        val session = api(token = null) { json("""{"token":"t1","profile":{"shop":"Shifa","phone":"01711111111","extra":"ignored"}}""") }
            .login("01711111111", "secret")
        assertEquals("t1", session.token)
        assertEquals("Shifa", session.profile.shop)

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("https://api.example.com/v1/auth/login", request.url.toString())
        val body = (request.body as TextContent).text
        assertTrue("\"phone\":\"01711111111\"" in body && "\"password\":\"secret\"" in body, body)
    }

    @Test
    fun productQueriesSendTokenAndFilters() = runTest {
        api { json("[]") }.products(
            ProductQuery(
                search = " para ", categories = listOf("medicine"), brands = listOf("Ambee", "Sun Pharma"),
                collection = Collection.GoodDiscount, sort = SortOrder.PriceLowHigh, minPrice = 10, maxPrice = 500,
            ),
        )
        val request = requests.single()
        assertEquals("Bearer tok", request.headers[HttpHeaders.Authorization])
        val params = request.url.parameters
        assertEquals("para", params["q"])
        assertEquals(listOf("medicine"), params.getAll("category"))
        assertEquals(listOf("Ambee", "Sun Pharma"), params.getAll("brand"))
        assertEquals("GoodDiscount", params["collection"])
        assertEquals("PriceLowHigh", params["sort"])
        assertEquals("10", params["minPrice"])
        assertEquals("500", params["maxPrice"])
    }

    @Test
    fun placeOrderSendsLinesAddressAndPayment() = runTest {
        val order = api {
            json("""{"id":"o-9","number":"MG-9","placedAt":1,"status":"Pending","lines":[],"deliverTo":"Road 1","payment":"Credit"}""")
        }.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("stonil", 2)), "Road 1", PaymentMethod.Credit))
        assertEquals("MG-9", order.number)
        val body = (requests.single().body as TextContent).text
        assertTrue("\"productId\":\"stonil\"" in body && "\"qty\":2" in body && "\"payment\":\"Credit\"" in body, body)
    }

    @Test
    fun expiredTokenSignsTheUserOut() = runTest {
        assertFailsWith<ApiException.Unauthorized> { api { json("{}", HttpStatusCode.Unauthorized) }.orders() }
        assertTrue(signedOut)
    }

    @Test
    fun rejectionsCarryTheServersMessage() = runTest {
        val error = assertFailsWith<ApiException.Rejected> {
            api { json("""{"message":"Stonil is out of stock"}""", HttpStatusCode.UnprocessableEntity) }
                .placeOrder(PlaceOrderRequest(emptyList(), "", PaymentMethod.CashOnDelivery))
        }
        assertEquals("Stonil is out of stock", error.message)
    }

    @Test
    fun serverErrorsOnWritesAreNotRetried() = runTest {
        val error = assertFailsWith<ApiException.Server> {
            api { json("{}", HttpStatusCode.InternalServerError) }.sendMessage(ContactMessage("Order", "Hello"))
        }
        assertEquals(500, error.code)
        assertEquals(1, requests.size)
    }

    @Test
    fun connectionFailuresReadAsOffline() = runTest {
        assertFailsWith<ApiException.Offline> { api { error("no route to host") }.login("017", "x") }
    }
}
