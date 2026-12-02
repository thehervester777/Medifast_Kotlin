package com.medget.data

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StoreTest {

    @Test
    fun bagAddsCapsAndTotals() = runTest {
        val backend = TestBackend()
        val store = AppStore(backend.store, backgroundScope, backend.api)
        val stonil = backend.api.product("stonil")
        val betamesal = backend.api.product("betamesal")

        store.add(stonil)
        store.add(stonil)
        store.setQty(betamesal, 10) // only 4 on hand
        assertEquals(2, store.qty("stonil"))
        assertEquals(4, store.qty("betamesal"))
        assertEquals(2 * 1625 + 4 * 132, store.cartTotal)
        assertEquals(2 * 1800 + 4 * 150, store.cartMrp)

        store.setQty(stonil, 0)
        assertEquals(0, store.qty("stonil"))
        store.remove("betamesal")
        assertTrue(store.cart.isEmpty())
    }

    @Test
    fun bagAndSessionSurviveARestart() = runTest {
        val backend = TestBackend()
        val first = AppStore(backend.store, backgroundScope, backend.api)
        first.adoptSession(backend.api.login(DEMO_PHONE, "abcd"))
        first.add(backend.api.product("moov"), 3)

        val second = AppStore(backend.store, backgroundScope, backend.api)
        assertEquals("none pharma", second.profile.shop)
        assertEquals(3, second.qty("moov"))
    }

    @Test
    fun placingAnOrderEmptiesTheBag() = runTest {
        val backend = TestBackend()
        val store = AppStore(backend.store, backgroundScope, backend.api)
        backend.token = backend.api.login(DEMO_PHONE, "abcd").token
        store.adoptSession(backend.api.login(DEMO_PHONE, "abcd"))
        store.add(backend.api.product("hpc"), 2)

        val order = store.placeOrder(PaymentMethod.CashOnDelivery)
        assertEquals(1304 + 60, order.total)
        assertEquals("kodomtoli", order.deliverTo)
        assertTrue(store.cart.isEmpty())
    }

    @Test
    fun reorderSkipsItemsThatAreOutOfStock() = runTest {
        val backend = TestBackend()
        val store = AppStore(backend.store, backgroundScope, backend.api)
        val past = Order(
            "o-1", "MG-1", NOW, OrderStatus.Delivered,
            listOf(OrderLine("stonil", "Stonil", "Gk", 2, 1600, 1800), OrderLine("metryl", "Metryl", "Opsonin", 1, 30, 35)),
            "x",
        )
        assertEquals(1, store.reorder(past))
        assertEquals(2, store.qty("stonil"))
        assertEquals(0, store.qty("metryl"))
    }

    @Test
    fun recentSearchesAreDistinctNewestFirstAndCapped() = runTest {
        val backend = TestBackend()
        val store = AppStore(backend.store, backgroundScope, backend.api)
        store.rememberSearch("a") // too short
        (1..10).forEach { store.rememberSearch("term $it") }
        store.rememberSearch("TERM 9")
        assertEquals(8, store.recentSearches.size)
        assertEquals("TERM 9", store.recentSearches.first())
        assertEquals(1, store.recentSearches.count { it.equals("term 9", ignoreCase = true) })
        store.clearSearches()
        assertTrue(store.recentSearches.isEmpty())
    }

    @Test
    fun signingOutForgetsTheAccount() = runTest {
        val backend = TestBackend()
        val store = AppStore(backend.store, backgroundScope, backend.api)
        store.adoptSession(backend.api.login(DEMO_PHONE, "abcd"))
        store.add(backend.api.product("moov"))
        store.signOut()
        assertNull(store.session)
        assertTrue(store.cart.isEmpty())
        assertNull(AppStore(backend.store, backgroundScope, backend.api).session)
    }
}
