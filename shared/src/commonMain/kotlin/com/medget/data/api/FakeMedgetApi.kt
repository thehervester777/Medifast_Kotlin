package com.medget.data.api

import com.medget.Connectivity
import com.medget.KeyValueStore
import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.Collection
import com.medget.data.ContactMessage
import com.medget.data.GeoDivision
import com.medget.data.HomeFeed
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
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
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

    private fun load(): Db {
        val saved = store.get(KEY)?.let { runCatching { ApiJson.decodeFromString(Db.serializer(), it) }.getOrNull() }
        // Devices that ran an earlier build also get the demo pharmacy.
        val db = withDemoUser(saved ?: seed())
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
            accounts = db.accounts + (user.PHONE to Account(user.PASSWORD, user.profile)),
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
        val ok = if (account.password.isEmpty()) password.length >= 4 else account.password == password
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
                accounts = db.accounts + (key to Account(registration.password, profile)),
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
        save(db.copy(accounts = db.accounts + (key to account.copy(password = password))))
    }

    override suspend fun changePassword(current: String, new: String) {
        network()
        val key = currentPhone()
        val account = db.accounts.getValue(key)
        if (account.password.isNotEmpty() && account.password != current) {
            throw ApiException.Rejected("Your current password is incorrect.")
        }
        save(db.copy(accounts = db.accounts + (key to account.copy(password = new))))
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
        return HomeFeed(SampleData.banners, SampleData.brands, rails, SampleData.ANNOUNCEMENT)
    }

    override suspend fun categories(): List<Category> {
        network()
        return SampleData.categories
    }

    override suspend fun brands(): List<Brand> {
        network()
        return SampleData.brands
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
        val order = Order("o-$seq", "MG-$seq", clock(), OrderStatus.Pending, lines, request.deliverTo, request.payment)
        val notice = Notice(
            "p-$seq", NoticeKind.Order, "Order placed",
            "We received order ${order.number} for ${lines.size} item(s) (৳${order.total}).", clock(), orderId = order.id,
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

    override suspend fun quote(lines: List<PlaceOrderLine>): Quote {
        val sum = lines.sumOf { line -> (products.firstOrNull { it.id == line.productId }?.price ?: 0) * line.qty }
        return Quote(subtotal = sum, total = sum)
    }

    override suspend fun status(): MaintenanceStatus = MaintenanceStatus()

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
    }

    override suspend fun sendMessage(message: ContactMessage) {
        network()
    }

    override suspend fun support(): SupportInfo {
        network()
        return SampleData.support
    }

    override suspend fun registerDevice(token: String, platform: String) = Unit

    companion object {
        private const val KEY = "demo_backend_v1"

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
