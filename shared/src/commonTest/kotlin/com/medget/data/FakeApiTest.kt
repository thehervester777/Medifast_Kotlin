package com.medget.data

import com.medget.data.api.ApiException
import com.medget.data.api.ApiJson
import com.medget.data.api.SampleData
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FakeApiTest {

    @Test
    fun seededPharmacyLogsInWithAnyFourCharacterPassword() = runTest {
        val backend = TestBackend()
        val session = backend.api.login(DEMO_PHONE, "abcd")
        assertEquals("demo.$DEMO_PHONE", session.token)
        assertEquals("none pharma", session.profile.shop)
    }

    @Test
    fun demoPharmacySignsInWithItsOwnPasswordAndHasHistory() = runTest {
        val backend = TestBackend()
        val api = backend.api
        val demo = SampleData.DemoUser
        assertFailsWith<ApiException.Rejected> { api.login(demo.PHONE, "wrong-pass") }
        val session = api.login(demo.PHONE, demo.PASSWORD)
        assertEquals("Shifa Pharmacy", session.profile.shop)

        backend.token = session.token
        val orders = api.orders()
        assertEquals(listOf("MG-24016", "MG-23954", "MG-23810"), orders.map { it.number })
        // Seeded orders keep their status, so the tracker always has something to show.
        backend.now = NOW + 24 * 60 * 60_000
        assertEquals(OrderStatus.Shipped, api.order("d-24016").status)
        assertEquals(2, api.notifications().count { !it.read })
    }

    @Test
    fun demoPharmacyIsAddedToDataFromEarlierBuilds() = runTest {
        val store = MemoryStore()
        TestBackend(store)
        // Simulate data saved before the demo pharmacy existed.
        val key = "demo_backend_v1"
        val saved = ApiJson.parseToJsonElement(store.values.getValue(key)).jsonObject
        val old = JsonObject(
            saved + listOf("accounts", "orders", "notices").associateWith { name ->
                JsonObject(saved.getValue(name).jsonObject - SampleData.DemoUser.PHONE)
            },
        )
        store.values[key] = old.toString()

        val api = TestBackend(store).api
        assertEquals("Shifa Pharmacy", api.login(SampleData.DemoUser.PHONE, SampleData.DemoUser.PASSWORD).profile.shop)
        api.login(DEMO_PHONE, "abcd")
    }

    @Test
    fun loginRejectsShortPasswordsAndUnknownNumbers() = runTest {
        val api = TestBackend().api
        assertFailsWith<ApiException.Rejected> { api.login(DEMO_PHONE, "abc") }
        assertFailsWith<ApiException.Rejected> { api.login(UNKNOWN_PHONE, "secret") }
    }

    @Test
    fun registeredAccountKeepsItsPasswordAndCannotRegisterTwice() = runTest {
        val api = TestBackend().api
        val registration = Registration("Shifa Pharmacy", "", "01711111111", "Dhaka", "Dhaka", "Mirpur", "Road 1", "secret")
        api.register(registration)
        assertFailsWith<ApiException.Rejected> { api.register(registration) }
        assertFailsWith<ApiException.Rejected> { api.login("01711111111", "wrong") }
        assertEquals("Shifa Pharmacy", api.login("01711111111", "secret").profile.shop)
    }

    @Test
    fun accountDataNeedsASession() = runTest {
        val api = TestBackend().api
        assertFailsWith<ApiException.Unauthorized> { api.orders() }
        assertFailsWith<ApiException.Unauthorized> { api.notifications() }
    }

    @Test
    fun otpAcceptsSixDigitsAndAuthorisesAReset() = runTest {
        val backend = TestBackend()
        val api = backend.api
        api.requestOtp(DEMO_PHONE)
        assertFailsWith<ApiException.Rejected> { api.requestOtp(UNKNOWN_PHONE) }
        assertFailsWith<ApiException.Rejected> { api.verifyOtp(DEMO_PHONE, "12ab56") }
        val reset = api.verifyOtp(DEMO_PHONE, "123456")
        api.resetPassword(reset, "fresh-pass")
        assertFailsWith<ApiException.Rejected> { api.login(DEMO_PHONE, "abcd") }
        api.login(DEMO_PHONE, "fresh-pass")
    }

    @Test
    fun changePasswordChecksTheCurrentOne() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.register(Registration("A", "", "01722222222", "D", "D", "A", "x", "first")).token
        assertFailsWith<ApiException.Rejected> { api.changePassword("nope", "second") }
        api.changePassword("first", "second")
        api.login("01722222222", "second")
    }

    @Test
    fun placedOrderGetsTheNextNumberAndMovesThroughItsStatuses() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token

        val order = api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("stonil", 2)), "kodomtoli", PaymentMethod.Credit))
        assertEquals("MG-24018", order.number)
        assertEquals(OrderStatus.Pending, order.status)
        // The demo charges standard delivery like the real service: the total is the items plus 60.
        assertEquals(60, order.deliveryCharge)
        assertEquals("standard", order.delivery)
        assertEquals(3250 + 60, order.total)
        assertEquals(PaymentMethod.Credit, order.payment)

        backend.now = NOW + 60_000
        assertEquals(OrderStatus.Confirmed, api.order(order.id).status)
        backend.now = NOW + 5 * 60_000
        assertEquals(OrderStatus.Packed, api.order(order.id).status)
        backend.now = NOW + 30 * 60_000
        assertEquals(OrderStatus.Shipped, api.order(order.id).status)
        backend.now = NOW + 2 * 60 * 60_000
        assertEquals(OrderStatus.Delivered, api.order(order.id).status)

        // Every step raised a notification for the order.
        val notices = api.notifications().filter { it.orderId == order.id }
        assertEquals(5, notices.size)
    }

    @Test
    fun expressDeliveryIsKeptAndChargedAtTheExpressRate() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token

        val quote = api.quote(listOf(PlaceOrderLine("stonil", 1)), express = true)
        assertEquals(120, quote.delivery)
        assertEquals(1625 + 120, quote.total)

        val order = api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("stonil", 1)), "kodomtoli", PaymentMethod.CashOnDelivery, "express"))
        assertEquals("express", order.delivery)
        assertEquals(120, order.deliveryCharge)
        assertEquals(1625 + 120, order.total)
        assertEquals("express", api.order(order.id).delivery)
    }

    @Test
    fun everyCompanyInTheCatalogueCanBeBrowsedAndFiltered() = runTest {
        val backend = TestBackend()
        val api = backend.api
        val names = api.brands().map { it.name }
        // Not just four: every company that has products.
        assertTrue(names.size > 8, names.toString())
        assertTrue(names.any { it.startsWith("Square") })
        assertTrue(names.any { it.startsWith("ACI") })
        assertTrue(api.products(ProductQuery(brands = listOf("ACI Limited"))).isNotEmpty())
    }

    @Test
    fun theBannerProductExists() = runTest {
        val backend = TestBackend()
        val api = backend.api
        val banner = api.home().banners.first { it.art == "fexo" }
        val product = api.product(banner.productId!!)
        assertEquals(banner.percent, product.discount)
        assertTrue(api.products(ProductQuery(search = "fexo")).isNotEmpty())
    }

    @Test
    fun chatIsKeptAndTheDemoTeamAnswers() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token

        val sent = api.chat("Hello")
        assertEquals(1, sent.size)
        assertEquals(1, sent[0].messages.size)          // the reply is not due yet
        backend.now = NOW + 5_000
        val later = api.conversations()
        assertEquals(2, later[0].messages.size)
        assertTrue(later[0].messages.last().fromSupport)
    }

    @Test
    fun requestedProductsAreStored() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token
        api.requestProduct(ProductRequest("Shifa", "01700000000", "Napa Extra", "Beximco", 5, ""))
        assertTrue(backend.store.get("demo_requests_v1").orEmpty().contains("Napa Extra"))
    }

    @Test
    fun passwordsAreNotKeptAsTyped() = runTest {
        val backend = TestBackend()
        val api = backend.api
        api.register(Registration("Plain Test", "", "01811112222", "Dhaka", "Dhaka", "Dhanmondi", "Road 1", "secret1"))
        val raw = backend.store.get("demo_backend_v1").orEmpty()
        assertTrue("secret1" !in raw)
        assertEquals("01811112222", api.login("01811112222", "secret1").profile.phone)
    }

    @Test
    fun ordersAreNewestFirst() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token
        backend.now = NOW + 1000
        val placed = api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("moov", 1)), "kodomtoli", PaymentMethod.CashOnDelivery))
        val orders = api.orders()
        assertEquals(placed.id, orders.first().id)
        assertEquals(orders.sortedByDescending { it.placedAt }, orders)
    }

    @Test
    fun outOfStockProductsCannotBeOrdered() = runTest {
        val backend = TestBackend()
        backend.token = backend.api.login(DEMO_PHONE, "abcd").token
        assertFailsWith<ApiException.Rejected> {
            backend.api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("metryl", 1)), "x", PaymentMethod.CashOnDelivery))
        }
    }

    @Test
    fun orderQuantityIsCappedByStockOnHand() = runTest {
        val backend = TestBackend()
        backend.token = backend.api.login(DEMO_PHONE, "abcd").token
        val order = backend.api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("betamesal", 50)), "x", PaymentMethod.CashOnDelivery))
        assertEquals(4, order.lines.single().qty)
    }

    @Test
    fun markingNotificationsReadClearsThem() = runTest {
        val backend = TestBackend()
        val api = backend.api
        backend.token = api.login(DEMO_PHONE, "abcd").token
        val unread = api.notifications().filter { !it.read }.map { it.id }
        assertTrue(unread.isNotEmpty())
        api.markNotificationsRead(unread)
        assertTrue(api.notifications().all { it.read })
    }

    @Test
    fun stateSurvivesARestart() = runTest {
        val store = MemoryStore()
        val first = TestBackend(store)
        first.token = first.api.login(DEMO_PHONE, "abcd").token
        val order = first.api.placeOrder(PlaceOrderRequest(listOf(PlaceOrderLine("hpc", 1)), "x", PaymentMethod.CashOnDelivery))

        val second = TestBackend(store)
        second.token = first.token
        assertEquals(order.id, second.api.order(order.id).id)
    }
}
