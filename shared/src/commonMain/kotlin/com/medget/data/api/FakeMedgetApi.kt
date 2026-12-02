package com.medget.data.api

import com.medget.Connectivity
import com.medget.KeyValueStore
import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.Collection
import com.medget.data.ChatMessage
import com.medget.data.ContactMessage
import com.medget.data.Conversation
import com.medget.data.GeoDivision
import com.medget.data.Rewards
import com.medget.data.WheelPrize
import com.medget.data.HomeFeed
import com.medget.data.LiveState
import com.medget.data.MaintenanceStatus
import com.medget.data.Notice
import com.medget.data.NoticeKind
import com.medget.data.Order
import com.medget.data.OrderLine
import com.medget.data.OrderStatus
import com.medget.data.PlaceOrderLine
import com.medget.data.PlaceOrderRequest
import com.medget.data.Quote
import com.medget.data.Product
import com.medget.data.ProductQuery
import com.medget.data.ProductRequest
import com.medget.data.Profile
import com.medget.data.Rail
import com.medget.data.Registration
import com.medget.data.Session
import com.medget.data.SortOrder
import com.medget.data.SupportInfo
import com.medget.data.nowMillis
import com.medget.design.taka
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlin.random.Random

/**
 * An offline stand-in for the distributor's backend, used until the app is given a real API URL.
 * It behaves like the real service (accounts, catalogue, orders that move through their statuses,
 * notifications) and keeps its state on the device, so demos survive restarts.
 *
 * Demo rules: the demo pharmacy signs in with 01700000000 / demo1234 ([SampleData.DemoUser]); the
 * older seeded account 01919795774 accepts any password of 4+ characters; any 6-digit code passes
 * OTP verification.
 */
class FakeMedgetApi(
    private val store: KeyValueStore,
    private val token: () -> String?,
    private val simulateLatency: Boolean = true,
    private val clock: () -> Long = ::nowMillis,
) : MedgetApi {

    @Serializable
    private data class Account(val password: String, val profile: Profile)

    @Serializable
    private data class Db(
        val accounts: Map<String, Account> = emptyMap(),
        val orders: Map<String, List<Order>> = emptyMap(),
        val notices: Map<String, List<Notice>> = emptyMap(),
        /** Seeded orders that keep their status. */
        val frozen: Set<String> = emptySet(),
        val seq: Int = 24018,
    )

    private val products: List<Product> = SampleData.products(clock())
    private var db: Db = load()

    /** Demo passwords are never kept as typed: a salted hash per phone number. Not real security, but nothing readable. */
    private fun hashed(phone: String, password: String): String {
        var h = 0xcbf29ce484222325UL
        for (c in "medget-demo|$phone|$password") { h = (h xor c.code.toULong()) * 0x100000001b3UL }
        return "h:" + h.toString(16)
    }

    private fun load(): Db {
        val saved = store.get(KEY)?.let { runCatching { ApiJson.decodeFromString(Db.serializer(), it) }.getOrNull() }
        // Devices that ran an earlier build also get the demo pharmacy, and lose any password stored as typed.
        val base = (saved ?: seed()).let { d ->
            d.copy(accounts = d.accounts.mapValues { (phone, a) -> if (a.password.isNotEmpty() && !a.password.startsWith("h:")) a.copy(password = hashed(phone, a.password)) else a })
        }
        val db = withDemoUser(base)
        if (db != saved) save(db)
        return db
    }

    private fun seed(): Db {
        val now = clock()
        val phone = SampleData.demoProfile.phone
        val seeded = SampleData.seedOrders(now)
        return Db(
            accounts = mapOf(phone to Account("", SampleData.demoProfile)),
            orders = mapOf(phone to seeded),
            notices = mapOf(phone to SampleData.seedNotices(now)),
            frozen = seeded.map { it.id }.toSet(),
        )
    }

    /** Adds [SampleData.DemoUser] with its order history; its seeded orders keep their status. */
    private fun withDemoUser(db: Db): Db {
        val user = SampleData.DemoUser
        if (user.PHONE in db.accounts) return db
        val now = clock()
        val orders = SampleData.demoUserOrders(now)
        return db.copy(
            accounts = db.accounts + (user.PHONE to Account(hashed(user.PHONE, user.PASSWORD), user.profile)),
            orders = db.orders + (user.PHONE to orders),
            notices = db.notices + (user.PHONE to SampleData.demoUserNotices(now)),
            frozen = db.frozen + orders.map { it.id },
        )
    }

    private fun save(value: Db = db) {
        db = value
        store.put(KEY, ApiJson.encodeToString(Db.serializer(), value))
    }

    private suspend fun network() {
        if (!Connectivity.online.value) throw ApiException.Offline()
        if (simulateLatency) delay(Random.nextLong(220, 520))
    }

    private fun normalize(phone: String) = phone.filter { it.isDigit() }.takeLast(11)

    private fun currentPhone(): String {
        val t = token() ?: throw ApiException.Unauthorized()
        val phone = t.removePrefix("demo.")
        if (!t.startsWith("demo.") || phone !in db.accounts) throw ApiException.Unauthorized()
        return phone
    }

    private fun account(): Account = db.accounts.getValue(currentPhone())

    // -------------------------------------------------------------------------------- auth

    override suspend fun login(phone: String, password: String): Session {
        network()
        val key = normalize(phone)
        val account = db.accounts[key] ?: throw ApiException.Rejected("No account found for this number. Create an account first.")
        val ok = if (account.password.isEmpty()) password.length >= 4 else account.password == hashed(key, password)
        if (!ok) throw ApiException.Rejected("Incorrect password. Try again or reset it.")
        return Session("demo.$key", account.profile)
    }

    override suspend fun register(registration: Registration): Session {
        network()
        val key = normalize(registration.phone)
        if (key in db.accounts) throw ApiException.Rejected("An account with this number already exists. Log in instead.")
        val profile = Profile(
            registration.shop, key, registration.email, registration.division,
            registration.district, registration.area, registration.address,
        )
        val welcome = Notice(
            "w-$key", NoticeKind.Announcement, "Welcome to Medget",
            "Your pharmacy account is ready. Start ordering from the catalogue.", clock(),
        )
        save(
            db.copy(
                accounts = db.accounts + (key to Account(hashed(key, registration.password), profile)),
                orders = db.orders + (key to emptyList()),
                notices = db.notices + (key to listOf(welcome)),
            ),
        )
        return Session("demo.$key", profile)
    }

    override suspend fun requestOtp(phone: String) {
        network()
        if (normalize(phone) !in db.accounts) throw ApiException.Rejected("No account found for this number.")
    }

    override suspend fun verifyOtp(phone: String, code: String): String {
        network()
        if (code.length != 6 || !code.all { it.isDigit() }) throw ApiException.Rejected("That code didn’t work. Check it and try again.")
        return "reset.${normalize(phone)}"
    }

    override suspend fun resetPassword(resetToken: String, password: String) {
        network()
        val key = resetToken.removePrefix("reset.")
        val account = db.accounts[key] ?: throw ApiException.Rejected("This reset link has expired. Request a new code.")
        save(db.copy(accounts = db.accounts + (key to account.copy(password = hashed(key, password)))))
    }

    override suspend fun changePassword(current: String, new: String) {
        network()
        val key = currentPhone()
        val account = db.accounts.getValue(key)
        if (account.password.isNotEmpty() && account.password != hashed(key, current)) {
            throw ApiException.Rejected("Your current password is incorrect.")
        }
        save(db.copy(accounts = db.accounts + (key to account.copy(password = hashed(key, new)))))
    }

    // ------------------------------------------------------------------------------ profile

    override suspend fun profile(): Profile {
        network()
        return account().profile
    }

    override suspend fun updateProfile(profile: Profile): Profile {
        network()
        val key = currentPhone()
        val account = db.accounts.getValue(key)
        val updated = profile.copy(phone = account.profile.phone)
        save(db.copy(accounts = db.accounts + (key to account.copy(profile = updated))))
        return updated
    }

    // ---------------------------------------------------------------------------- catalogue

    override suspend fun home(): HomeFeed {
        network()
        val rails = listOf("medicine", "injectables", "hygiene").map { id ->
            val name = SampleData.categories.first { it.id == id }.name
            Rail(id, name, products.filter { it.categoryId == id }.take(8))
        }
        return HomeFeed(SampleData.banners, SampleData.brandsOf(products).take(8), rails, SampleData.ANNOUNCEMENT)
    }

    override suspend fun categories(): List<Category> {
        network()
        return SampleData.categories
    }

    override suspend fun brands(): List<Brand> {
        network()
        return SampleData.brandsOf(products)
    }

    override suspend fun products(query: ProductQuery): List<Product> {
        network()
        return filter(products, query, clock())
    }

    override suspend fun product(id: String): Product {
        network()
        return products.firstOrNull { it.id == id } ?: throw ApiException.Rejected("This product is no longer available.")
    }

    // ------------------------------------------------------------------------------- orders

    override suspend fun placeOrder(request: PlaceOrderRequest): Order {
        network()
        val key = currentPhone()
        if (request.lines.isEmpty()) throw ApiException.Rejected("Your bag is empty.")
        val lines = request.lines.map { line ->
            val p = products.firstOrNull { it.id == line.productId } ?: throw ApiException.Rejected("A product in your bag is no longer available.")
            if (!p.inStock) throw ApiException.Rejected("${p.name} is out of stock. Remove it to continue.")
            OrderLine(p.id, p.name, p.company, line.qty.coerceAtMost(p.maxOrder), p.price, p.mrp, p.imageUrl)
        }
        val seq = db.seq
        val express = request.delivery == "express"
        val order = Order(
            "o-$seq", "MG-$seq", clock(), OrderStatus.Pending, lines, request.deliverTo, request.payment,
            deliveryCharge = if (express) EXPRESS_CHARGE else STANDARD_CHARGE, delivery = if (express) "express" else "standard",
        )
        val notice = Notice(
            "p-$seq", NoticeKind.Order, "Order placed",
            "We received order ${order.number} for ${lines.size} ${if (lines.size == 1) "item" else "items"} (${taka(order.total)}).", clock(), orderId = order.id,
        )
        save(
            db.copy(
                orders = db.orders + (key to listOf(order) + db.orders[key].orEmpty()),
                notices = db.notices + (key to listOf(notice) + db.notices[key].orEmpty()),
                seq = seq + 1,
            ),
        )
        return order
    }

    override suspend fun quote(lines: List<PlaceOrderLine>, express: Boolean): Quote {
        val sum = lines.sumOf { line -> (products.firstOrNull { it.id == line.productId }?.price ?: 0) * line.qty }
        // The demo has one standard and one express charge; a connected build uses the pharmacy's own area.
        val delivery = if (express) EXPRESS_CHARGE else STANDARD_CHARGE
        return Quote(subtotal = sum, delivery = delivery, total = sum + delivery)
    }

    // The offline demo has no distributor behind it: cancellations are applied at once, there is no wheel,
    // and support conversations live in memory for the session.
    override suspend fun requestCancel(orderId: String, reason: String): Order {
        network()
        val key = currentPhone()
        val order = db.orders[key].orEmpty().firstOrNull { it.id == orderId } ?: throw ApiException.Rejected("Order not found.")
        val updated = order.copy(status = OrderStatus.Cancelled, cancelRequest = "approved", canCancel = false)
        save(db.copy(orders = db.orders + (key to db.orders[key].orEmpty().map { if (it.id == orderId) updated else it })))
        return updated
    }

    override suspend fun rewards(): Rewards = Rewards()

    override suspend fun spin(orderId: String): WheelPrize = throw ApiException.Rejected("There is no prize wheel in the offline demo.")

    // Support chat: kept per pharmacy on the device, so it survives a reload. The demo "team" answers a few seconds later.
    private val chatsSerializer = MapSerializer(String.serializer(), ListSerializer(Conversation.serializer()))
    private var chatsByPhone: Map<String, List<Conversation>> =
        store.get(CHATS_KEY)?.let { runCatching { ApiJson.decodeFromString(chatsSerializer, it) }.getOrNull() }.orEmpty()

    private fun chatsOf(key: String): List<Conversation> = chatsByPhone[key].orEmpty()

    private fun saveChats(key: String, list: List<Conversation>) {
        chatsByPhone = chatsByPhone + (key to list)
        store.put(CHATS_KEY, ApiJson.encodeToString(chatsSerializer, chatsByPhone))
    }

    /** Messages that are due: the demo reply is stamped a few seconds ahead and only shows once its time comes. */
    private fun visible(list: List<Conversation>): List<Conversation> {
        val now = clock()
        return list.map { c -> c.copy(messages = c.messages.filter { it.at <= now }) }.sortedByDescending { it.lastAt }
    }

    private fun withMessage(c: Conversation, text: String): Conversation {
        val now = clock()
        return c.copy(messages = c.messages + ChatMessage(false, text, now) + ChatMessage(true, DEMO_REPLY, now + 4_000))
    }

    override suspend fun conversations(): List<Conversation> {
        network()
        return visible(chatsOf(currentPhone()))
    }

    override suspend fun replyConversation(id: String, message: String): Conversation {
        network()
        val key = currentPhone()
        val list = chatsOf(key)
        val i = list.indexOfFirst { it.id == id }
        if (i < 0) throw ApiException.Rejected("Conversation not found.")
        val updated = list.toMutableList().also { it[i] = withMessage(it[i], message) }
        saveChats(key, updated)
        return visible(updated).first { it.id == id }
    }

    override suspend fun chat(message: String): List<Conversation> {
        network()
        val key = currentPhone()
        val list = chatsOf(key)
        val i = list.indexOfFirst { it.status != "completed" }
        val updated = if (i >= 0) list.toMutableList().also { it[i] = withMessage(it[i], message) }
        else list + withMessage(Conversation(id = "c${list.size + 1}", code = "TCK-${3000 + list.size + 1}", subject = "Live chat", createdAt = clock()), message)
        saveChats(key, updated)
        return visible(updated)
    }

    override suspend fun status(): MaintenanceStatus = MaintenanceStatus()

    /** The demo backend has nothing to push; this just parks the caller. */
    override suspend fun live(key: String): LiveState {
        delay(30_000)
        return LiveState(key.ifEmpty { "demo" })
    }

    override suspend fun locations(): List<GeoDivision> = emptyList()

    override suspend fun orders(): List<Order> {
        network()
        val key = currentPhone()
        advanceOrders(key)
        return db.orders[key].orEmpty().sortedByDescending { it.placedAt }
    }

    override suspend fun order(id: String): Order {
        network()
        val key = currentPhone()
        advanceOrders(key)
        return db.orders[key].orEmpty().firstOrNull { it.id == id } ?: throw ApiException.Rejected("Order not found.")
    }

    /** Moves demo orders along Pending → Confirmed → Packed → Shipped → Delivered over time. */
    private fun advanceOrders(key: String) {
        val now = clock()
        var notices = db.notices[key].orEmpty()
        var changed = false
        val orders = db.orders[key].orEmpty().map { o ->
            if (o.id in db.frozen || !o.status.isActive) return@map o
            val age = now - o.placedAt
            val due = when {
                age < 20_000 -> OrderStatus.Pending
                age < 2 * 60_000 -> OrderStatus.Confirmed
                age < 10 * 60_000 -> OrderStatus.Packed
                age < 60 * 60_000 -> OrderStatus.Shipped
                else -> OrderStatus.Delivered
            }
            if (due.ordinal <= o.status.ordinal) return@map o
            changed = true
            val (title, kind) = when (due) {
                OrderStatus.Confirmed -> "Order confirmed" to NoticeKind.Order
                OrderStatus.Packed -> "Order packed" to NoticeKind.Order
                OrderStatus.Shipped -> "Order on the way" to NoticeKind.Order
                else -> "Order delivered" to NoticeKind.Delivered
            }
            notices = listOf(
                Notice(
                    "s-${o.id}-${due.name}", kind, title,
                    "Order ${o.number} is now ${due.name.lowercase()}.", now, orderId = o.id,
                ),
            ) + notices
            o.copy(status = due)
        }
        if (changed) save(db.copy(orders = db.orders + (key to orders), notices = db.notices + (key to notices)))
    }

    // ------------------------------------------------------------------------ notifications

    override suspend fun notifications(): List<Notice> {
        network()
        val key = currentPhone()
        advanceOrders(key)
        return db.notices[key].orEmpty().sortedByDescending { it.at }
    }

    override suspend fun markNotificationsRead(ids: List<String>) {
        network()
        val key = currentPhone()
        val updated = db.notices[key].orEmpty().map { if (it.id in ids) it.copy(read = true) else it }
        save(db.copy(notices = db.notices + (key to updated)))
    }

    // ------------------------------------------------------------------------------ support

    override suspend fun requestProduct(request: ProductRequest) {
        network()
        if (request.productName.isBlank()) throw ApiException.Rejected("Enter the product name.")
        // Kept on the device like the rest of the demo, so the request is really stored.
        val saved = store.get(REQUESTS_KEY)?.let { runCatching { ApiJson.decodeFromString(ListSerializer(ProductRequest.serializer()), it) }.getOrNull() }.orEmpty()
        store.put(REQUESTS_KEY, ApiJson.encodeToString(ListSerializer(ProductRequest.serializer()), saved + request))
    }

    override suspend fun sendMessage(message: ContactMessage) {
        network()
        val key = currentPhone()
        val list = chatsOf(key)
        val c = Conversation("c${list.size + 1}", "TCK-${3000 + list.size + 1}", message.topic, "new", clock())
        saveChats(key, list + withMessage(c, message.message))
    }

    override suspend fun support(): SupportInfo {
        network()
        return SampleData.support
    }

    override suspend fun registerDevice(token: String, platform: String) = Unit

    companion object {
        private const val KEY = "demo_backend_v1"
        private const val CHATS_KEY = "demo_chats_v1"
        private const val REQUESTS_KEY = "demo_requests_v1"
        const val STANDARD_CHARGE = 60
        const val EXPRESS_CHARGE = 120
        private const val DEMO_REPLY = "Thanks for reaching out! This is the demo chat, so this reply is automatic. In the live app our team answers right here."

        /** Catalogue filtering and sorting, shared with tests. */
        fun filter(all: List<Product>, query: ProductQuery, now: Long): List<Product> {
            val q = query.search.trim()
            var list = all.asSequence()
            if (q.isNotEmpty()) {
                list = list.filter { p ->
                    val category = SampleData.categories.firstOrNull { it.id == p.categoryId }?.name.orEmpty()
                    p.name.contains(q, true) || p.company.contains(q, true) ||
                        p.genericName.contains(q, true) || category.contains(q, true)
                }
            }
            if (query.categories.isNotEmpty()) list = list.filter { it.categoryId in query.categories }
            if (query.brands.isNotEmpty()) list = list.filter { p -> query.brands.any { it.equals(p.company, true) } }
            query.minPrice?.let { min -> list = list.filter { it.price >= min } }
            query.maxPrice?.let { max -> list = list.filter { it.price <= max } }
            when (query.collection) {
                Collection.GoodDiscount -> list = list.filter { it.discount >= 50 }
                Collection.NewArrivals -> list = list.filter { now - it.addedAt <= 30L * 24 * 60 * 60 * 1000 }
                null -> Unit
            }
            val sort = if (query.sort == SortOrder.Relevance && query.collection == Collection.NewArrivals) SortOrder.Newest else query.sort
            val sorted = when (sort) {
                SortOrder.Relevance -> list.toList()
                SortOrder.PriceLowHigh -> list.sortedBy { it.price }.toList()
                SortOrder.PriceHighLow -> list.sortedByDescending { it.price }.toList()
                SortOrder.Discount -> list.sortedByDescending { it.discount }.toList()
                SortOrder.Newest -> list.sortedByDescending { it.addedAt }.toList()
            }
            // Out-of-stock items sink to the bottom of every list.
            return sorted.sortedBy { !it.inStock }
        }
    }
}
