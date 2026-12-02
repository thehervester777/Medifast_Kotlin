package com.medget.data

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.medget.Connectivity
import com.medget.KeyValueStore
import com.medget.Notifier
import com.medget.NotifyChannel
import com.medget.PushTokens
import com.medget.data.api.ApiJson
import com.medget.data.api.FakeMedgetApi
import com.medget.data.api.HttpMedgetApi
import com.medget.data.api.MedgetApi
import com.medget.platformName
import com.medget.resources.Res
import com.medget.resources.notif_order_cancelled
import com.medget.resources.notif_order_confirmed
import com.medget.resources.notif_order_delivered
import com.medget.resources.notif_order_packed
import com.medget.resources.notif_order_pending
import com.medget.resources.notif_order_shipped
import com.medget.resources.notif_order_title
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import org.jetbrains.compose.resources.getString

/**
 * App-wide state: the signed-in session, the bag, recent searches and UI flags. Everything that
 * must survive a restart is saved to [kv]; server data is fetched per screen through [api].
 */
@Stable
class AppStore(private val kv: KeyValueStore, private val scope: CoroutineScope, api: MedgetApi? = null) {

    /** True while running on the built-in demo backend. */
    val demo: Boolean = api == null && AppConfig.API_BASE_URL.isBlank()

    var session by mutableStateOf(read(KEY_SESSION) { ApiJson.decodeFromString(Session.serializer(), it) })
        private set

    /** Set while the distributor has the app in maintenance: the app shows a full-screen notice instead of the shop. */
    var maintenance by mutableStateOf<MaintenanceStatus?>(null)
        private set

    /** Offers and delivery charge for the current bag, as the server will apply them. */
    var quote by mutableStateOf<Quote?>(null)
        private set

    /** Set when the server rejects the session token; the app returns to log in. */
    var sessionExpired by mutableStateOf(false)

    val api: MedgetApi = api ?: if (demo) {
        FakeMedgetApi(kv, { session?.token })
    } else {
        HttpMedgetApi(
            AppConfig.API_BASE_URL, { session?.token }, onUnauthorized = { scope.launch { expire() } },
            onMaintenance = { maintenance = MaintenanceStatus(true, it.message.orEmpty(), it.until) },
        )
    }

    val profile: Profile get() = session?.profile ?: Profile.Empty

    val cart = mutableStateListOf<CartLine>().apply {
        read(KEY_CART) { ApiJson.decodeFromString(ListSerializer(CartLine.serializer()), it) }?.let { addAll(it) }
    }

    val recentSearches = mutableStateListOf<String>().apply {
        read(KEY_RECENT) { ApiJson.decodeFromString(ListSerializer(String.serializer()), it) }?.let { addAll(it) }
    }

    var unread by mutableIntStateOf(0)
        private set

    /** Asks every open screen to refresh quietly (after a spin, a cancel request or a chat reply). */
    fun refreshData() {
        dataVersion++
    }

    /** Bumped whenever orders or notifications change, so open screens refresh quietly. */
    var dataVersion by mutableIntStateOf(0)
        private set

    /** The announcement text the pharmacy dismissed; the ticker stays hidden until the announcement changes. */
    var dismissedAnnouncement by mutableStateOf(kv.get(KEY_TICKER))
        private set

    fun dismissAnnouncement(text: String) {
        dismissedAnnouncement = text
        write(KEY_TICKER, text)
    }

    /** A short message shown over the whole app (limits, confirmations); the app's toast clears it. */
    var message by mutableStateOf<String?>(null)

    fun say(text: String) {
        message = text
    }
    var tab by mutableStateOf(Tab.Home)
        private set

    /** The tab the bag was opened from; back from the bag returns there. */
    var cartFrom by mutableStateOf(Tab.Home)
        private set
    var checkoutOpen by mutableStateOf(false)

    /** The "Log out of Medget?" sheet is open. */
    var logoutAsk by mutableStateOf(false)

    /** Shows [t]. Opening the bag remembers where it was opened from. */
    fun showTab(t: Tab) {
        if (t == Tab.Cart && tab != Tab.Cart) cartFrom = tab
        tab = t
    }

    /** Phone number and token for the password-reset flow. */
    var resetPhone by mutableStateOf(profile.phone)
    var resetToken by mutableStateOf("")

    /** Last result of each cached screen query, shown instantly while fresh data loads. */
    internal val cache = mutableMapOf<String, Cached>()

    private val knownStatuses: MutableMap<String, OrderStatus> =
        (read(KEY_STATUSES) { ApiJson.decodeFromString(MapSerializer(String.serializer(), OrderStatus.serializer()), it) } ?: emptyMap())
            .toMutableMap()

    // ------------------------------------------------------------------------------ session

    suspend fun login(phone: String, password: String) = start(api.login(phone, password))

    suspend fun register(registration: Registration) = start(api.register(registration))

    /** Signs in with an existing session without a network round trip (tooling and tests). */
    fun adoptSession(s: Session) = start(s)

    private fun start(s: Session) {
        session = s
        sessionExpired = false
        write(KEY_SESSION, ApiJson.encodeToString(Session.serializer(), s))
        cache.clear()
        Notifier.requestPermission()
        scope.launch { syncOrders(notify = false) }
    }

    fun signOut() {
        session = null
        kv.remove(KEY_SESSION)
        kv.remove(KEY_STATUSES)
        knownStatuses.clear()
        cart.clear()
        saveCart()
        express = false
        orderAddress = null
        prescriptionOk = false
        recentSearches.clear()
        kv.remove(KEY_RECENT)
        cache.clear()
        unread = 0
        tab = Tab.Home
        cartFrom = Tab.Home
        checkoutOpen = false
        logoutAsk = false
    }

    private fun expire() {
        if (session == null) return
        signOut()
        sessionExpired = true
    }

    suspend fun updateProfile(profile: Profile) {
        val updated = api.updateProfile(profile)
        val s = session ?: return
        session = s.copy(profile = updated)
        write(KEY_SESSION, ApiJson.encodeToString(Session.serializer(), session!!))
    }

    // --------------------------------------------------------------------------------- bag

    fun qty(id: String): Int = cart.firstOrNull { it.product.id == id }?.qty ?: 0

    fun setQty(product: Product, qty: Int) {
        val i = cart.indexOfFirst { it.product.id == product.id }
        val q = qty.coerceAtMost(product.maxOrder)
        when {
            q <= 0 && i >= 0 -> cart.removeAt(i)
            q <= 0 -> Unit
            i >= 0 -> cart[i] = CartLine(product, q)
            else -> cart.add(CartLine(product, q))
        }
        saveCart()
    }

    fun add(product: Product, n: Int = 1) = setQty(product, qty(product.id) + n)

    fun remove(id: String) {
        cart.removeAll { it.product.id == id }
        saveCart()
    }

    val cartMrp: Int get() = cart.sumOf { it.product.mrp * it.qty }
    val cartTotal: Int get() = cart.sumOf { it.product.price * it.qty }

    /** The server quote, but only while it matches the bag on screen (it is refreshed after every change). */
    private val liveQuote: Quote? get() = quote?.takeIf { it.subtotal == cartTotal }

    /** Order discount and delivery charge from the server; null until known. */
    val orderDiscount: Int get() = liveQuote?.discount ?: 0
    val deliveryCharge: Int? get() = liveQuote?.delivery

    /** What the pharmacy will pay: the bag plus the server delivery charge, less its order discount. */
    val payable: Int get() = liveQuote?.total ?: cartTotal
    val nextOffer: NextOffer? get() = liveQuote?.nextOffer

    /** Express delivery chosen at checkout (priced from the area's express charge). */
    var express by mutableStateOf(false)

    /** A one-off delivery address for the order being placed, so the saved profile address stays as it is. */
    var orderAddress by mutableStateOf<String?>(null)

    /** Where this order goes: the one-off address when one was typed, else the profile address. */
    val deliverTo: String get() = orderAddress?.trim().takeUnless { it.isNullOrEmpty() } ?: profile.address

    /** The pharmacy confirmed it will show a prescription for the prescription medicines in the bag. */
    var prescriptionOk by mutableStateOf(false)

    val needsPrescription: Boolean get() = cart.any { it.product.requiresPrescription }

    /** What each delivery speed costs for the bag on screen (null until the server has priced it). */
    var standardCharge by mutableStateOf<Int?>(null)
        private set
    var expressCharge by mutableStateOf<Int?>(null)
        private set

    suspend fun refreshQuote() {
        if (cart.isEmpty() || session == null) {
            quote = null
            standardCharge = null
            expressCharge = null
            return
        }
        val lines = cart.map { PlaceOrderLine(it.product.id, it.qty) }
        val standard = runCatching { api.quote(lines, false) }.getOrNull()
        val fast = runCatching { api.quote(lines, true) }.getOrNull()
        standardCharge = standard?.delivery
        expressCharge = fast?.delivery
        quote = if (express) fast else standard
    }

    private fun saveCart() = write(KEY_CART, ApiJson.encodeToString(ListSerializer(CartLine.serializer()), cart.toList()))

    // ------------------------------------------------------------------------------- orders

    suspend fun placeOrder(payment: PaymentMethod): Order {
        val order = api.placeOrder(
            PlaceOrderRequest(cart.map { PlaceOrderLine(it.product.id, it.qty) }, deliverTo, payment, if (express) "express" else "standard"),
        )
        express = false
        orderAddress = null
        prescriptionOk = false
        cart.clear()
        saveCart()
        knownStatuses[order.id] = order.status
        saveStatuses()
        cache[orderCacheKey(order.id)] = Cached(order)
        dataVersion++
        scope.launch { refreshUnread() }
        return order
    }

    /** Puts an earlier order's in-stock items back in the bag at today's prices. Returns how many were added. */
    suspend fun reorder(order: Order): Int {
        var added = 0
        for (line in order.lines) {
            val product = runCatching { api.product(line.productId) }.getOrNull() ?: continue
            if (!product.inStock) continue
            add(product, line.qty)
            added++
        }
        return added
    }

    fun orderCacheKey(id: String) = "order:$id"

    fun productCacheKey(id: String) = "product:$id"

    /**
     * Lets a product's page open instantly with what the tapped card already knows, so the page
     * never shows a loading placeholder while it slides in. Marked stale, so it still refreshes.
     */
    fun primeProduct(product: Product) {
        cache.getOrPut(productCacheKey(product.id)) { Cached(product, at = 0) }
    }

    // ------------------------------------------------------------------------ notifications

    suspend fun refreshUnread() {
        if (session == null) return
        unread = runCatching { api.notifications().count { !it.read } }.getOrDefault(unread)
    }

    /** Marks notices read from a screen that is about to close: it must finish even after that screen is gone. */
    fun markReadSoon(ids: List<String>) {
        scope.launch { markRead(ids) }
    }

    suspend fun markRead(ids: List<String>) {
        if (ids.isEmpty()) return
        runCatching { api.markNotificationsRead(ids) }
        dataVersion++
        refreshUnread()
    }

    /** Asks whether the distributor has switched the app into maintenance, and leaves the notice when it ends. */
    suspend fun refreshStatus() {
        if (demo) return
        val s = runCatching { api.status() }.getOrNull() ?: return
        val was = maintenance != null
        maintenance = if (s.maintenance) s else null
        if (was && !s.maintenance) dataVersion++
    }

    /** Delivery locations come from the distributor, so addresses match the areas it delivers to. */
    private suspend fun refreshLocations() {
        if (demo) return
        runCatching { api.locations() }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { Locations.serve(it) }
    }

    /** Checks orders for status changes and raises a notification for each one. */
    suspend fun syncOrders(notify: Boolean = true) {
        if (session == null) return
        val orders = runCatching { api.orders() }.getOrNull() ?: return
        val changed = orders.filter { o -> knownStatuses[o.id]?.let { it != o.status } == true }
        orders.forEach { knownStatuses[it.id] = it.status }
        saveStatuses()
        if (notify) {
            for (o in changed) {
                Notifier.show(
                    o.id.hashCode(), getString(Res.string.notif_order_title, o.number), statusMessage(o.status),
                    NotifyChannel.Orders, o.id,
                )
            }
        }
        if (changed.isNotEmpty()) dataVersion++
        refreshUnread()
    }

    private suspend fun statusMessage(status: OrderStatus): String = getString(
        when (status) {
            OrderStatus.Pending -> Res.string.notif_order_pending
            OrderStatus.Confirmed -> Res.string.notif_order_confirmed
            OrderStatus.Packed -> Res.string.notif_order_packed
            OrderStatus.Shipped -> Res.string.notif_order_shipped
            OrderStatus.Delivered -> Res.string.notif_order_delivered
            OrderStatus.Cancelled -> Res.string.notif_order_cancelled
        },
    )

    /**
     * Real-time updates: a long poll the server answers the moment something this pharmacy sees changes
     * (maintenance switched on or off, an order moving to the next status, a reply from support, a new
     * price or stock level). The app then refreshes quietly and raises a notification for order changes.
     */
    private suspend fun liveLoop() {
        if (demo) return
        var key = ""
        var token: String? = null
        while (true) {
            if (!Connectivity.online.value) {
                delay(3_000)
                continue
            }
            val now = session?.token
            if (now != token) {
                token = now
                key = ""
            }
            val live = runCatching { api.live(key) }.getOrNull()
            if (live == null) {
                delay(4_000)
                continue
            }
            val was = maintenance != null
            maintenance = if (live.maintenance.maintenance) live.maintenance else null
            if (was && maintenance == null) dataVersion++
            if (key.isNotEmpty() && live.key != key) {
                if (session != null) syncOrders()
                dataVersion++
            }
            key = live.key
            delay(300)
        }
    }

    /** Background work while the app is open: order-status polling and push-token registration. */
    fun startSync() {
        scope.launch {
            val period = if (demo) AppConfig.ORDER_SYNC_SECONDS_DEMO else AppConfig.ORDER_SYNC_SECONDS_LIVE
            while (true) {
                delay(period * 1000)
                if (session != null && Connectivity.online.value) syncOrders()
            }
        }
        scope.launch {
            PushTokens.messages.collect {
                syncOrders(notify = false)
                dataVersion++
            }
        }
        scope.launch {
            combine(PushTokens.token.filterNotNull(), Connectivity.online) { token, online -> token to online }
                .collectLatest { (token, online) ->
                    if (online && session != null) runCatching { api.registerDevice(token, platformName) }
                }
        }
        scope.launch { refreshUnread() }
        scope.launch { refreshLocations() }
        scope.launch {
            while (true) {
                if (Connectivity.online.value) refreshStatus()
                delay(if (maintenance != null) 8_000 else 20_000)
            }
        }
        scope.launch { liveLoop() }
    }

    // ---------------------------------------------------------------------------- searches

    fun rememberSearch(query: String) {
        val q = query.trim()
        if (q.length < 2) return
        recentSearches.removeAll { it.equals(q, ignoreCase = true) }
        recentSearches.add(0, q)
        while (recentSearches.size > 8) recentSearches.removeAt(recentSearches.lastIndex)
        write(KEY_RECENT, ApiJson.encodeToString(ListSerializer(String.serializer()), recentSearches.toList()))
    }

    fun clearSearches() {
        recentSearches.clear()
        kv.remove(KEY_RECENT)
    }

    // ------------------------------------------------------------------------- persistence

    private fun saveStatuses() =
        write(KEY_STATUSES, ApiJson.encodeToString(MapSerializer(String.serializer(), OrderStatus.serializer()), knownStatuses.toMap()))

    private fun write(key: String, value: String) = runCatching { kv.put(key, value) }

    private inline fun <T> read(key: String, decode: (String) -> T): T? =
        kv.get(key)?.let { runCatching { decode(it) }.getOrNull() }

    private companion object {
        const val KEY_SESSION = "session"
        const val KEY_CART = "cart"
        const val KEY_RECENT = "recent_searches"
        const val KEY_STATUSES = "order_statuses"
        const val KEY_TICKER = "dismissed_announcement"
    }
}

val LocalStore = staticCompositionLocalOf<AppStore> { error("Store not provided") }
