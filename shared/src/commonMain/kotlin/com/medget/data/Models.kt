package com.medget.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Immutable
@Serializable
data class Product(
    val id: String,
    val name: String,
    val company: String,
    val price: Int,
    val mrp: Int,
    val categoryId: String,
    val inStock: Boolean = true,
    /** Units on hand when the distributor publishes it; null when unknown. */
    val units: Int? = null,
    val packSize: String = "",
    val genericName: String = "",
    val description: String = "",
    /** Photo from the catalogue API. Without one the app draws the product's illustration. */
    val imageUrl: String? = null,
    /** When the product was added to the catalogue (epoch millis). */
    val addedAt: Long = 0,
) {
    /** Whole percent off, rounded down so a badge never promises more than the real saving (9.7% shows as 9%). */
    val discount: Int get() = if (mrp <= 0 || price >= mrp) 0 else ((mrp - price) * 100) / mrp
    val maxOrder: Int get() = units ?: 99

    /** The description says it is a prescription medicine; checkout asks the pharmacy to confirm it will show the prescription. */
    val requiresPrescription: Boolean get() = description.contains("prescription", ignoreCase = true)
}

@Immutable
@Serializable
data class Category(val id: String, val name: String, val art: String, val tint: Long)

@Immutable
@Serializable
data class Brand(val id: String, val name: String, val initial: String, val tint: Long, val ink: Long)

@Serializable
enum class Collection { GoodDiscount, NewArrivals }

@Serializable
enum class SortOrder { Relevance, PriceLowHigh, PriceHighLow, Discount, Newest }

/** What a product list shows. Every field is optional; an empty query lists the whole catalogue. */
@Immutable
@Serializable
data class ProductQuery(
    val search: String = "",
    val categories: List<String> = emptyList(),
    /** Manufacturer / brand names. */
    val brands: List<String> = emptyList(),
    val collection: Collection? = null,
    val sort: SortOrder = SortOrder.Relevance,
    val minPrice: Int? = null,
    val maxPrice: Int? = null,
) {
    /** Number of narrowing filters applied (sort excluded). */
    val filterCount: Int
        get() = categories.size + brands.size + (if (minPrice != null || maxPrice != null) 1 else 0)
}

/** A promotional banner on the home screen. It opens a product, a category or a collection. */
@Immutable
@Serializable
data class Banner(
    val id: String,
    val badge: String,
    val percent: Int,
    val art: String,
    val productId: String? = null,
    val categoryId: String? = null,
    val collection: Collection? = null,
)

@Immutable
@Serializable
data class Rail(val categoryId: String, val title: String, val products: List<Product>)

@Immutable
@Serializable
data class HomeFeed(
    val banners: List<Banner>,
    val brands: List<Brand>,
    val rails: List<Rail>,
    val announcement: String? = null,
)

@Immutable
@Serializable
data class Profile(
    val shop: String,
    val phone: String,
    val email: String = "",
    val division: String = "",
    val district: String = "",
    val area: String = "",
    val address: String = "",
) {
    companion object {
        val Empty = Profile("", "")
    }
}

@Serializable
data class Session(val token: String, val profile: Profile)

@Serializable
data class Registration(
    val shop: String,
    val email: String,
    val phone: String,
    val division: String,
    val district: String,
    val area: String,
    val address: String,
    val password: String,
    /** Optional code from a referrer; gives a welcome discount on the first order. */
    val referralCode: String = "",
)

@Serializable
enum class OrderStatus {
    Pending, Confirmed, Packed, Shipped, Delivered, Cancelled;

    /** Position on the five-step tracker (Placed, Confirmed, Packed, Shipped, Delivered). */
    val step: Int
        get() = when (this) {
            Pending -> 0
            Confirmed -> 1
            Packed -> 2
            Shipped -> 3
            Delivered -> 4
            Cancelled -> 0
        }

    val isActive: Boolean get() = this != Delivered && this != Cancelled
}

@Serializable
enum class PaymentMethod { CashOnDelivery, Credit }

@Immutable
@Serializable
data class CartLine(val product: Product, val qty: Int)

/** An order line keeps the product as it was when ordered, so history never changes with the catalogue. */
@Immutable
@Serializable
data class OrderLine(
    val productId: String,
    val name: String,
    val company: String,
    val qty: Int,
    val price: Int,
    val mrp: Int,
    val imageUrl: String? = null,
) {
    val total: Int get() = price * qty
}

@Immutable
@Serializable
data class Order(
    val id: String,
    val number: String,
    val placedAt: Long,
    val status: OrderStatus,
    val lines: List<OrderLine>,
    val deliverTo: String,
    val payment: PaymentMethod = PaymentMethod.CashOnDelivery,
    /** Extra discount on the whole order (cart-value and tier offers), in Taka. */
    val discount: Int = 0,
    val deliveryCharge: Int = 0,
    /** "standard" or "express". */
    val delivery: String = "standard",
    /** "none", "requested", "approved" or "refused": the pharmacy's request to cancel the order. */
    val cancelRequest: String = "none",
    /** The prize won on the spin-and-win wheel, if the order earned one and it was played. */
    val prize: String? = null,
    /** The order earned a spin that has not been played yet. */
    val canSpin: Boolean = false,
    /** The order has not shipped and no cancellation was requested yet. */
    val canCancel: Boolean = false,
) {
    val express: Boolean get() = delivery == "express"

    /** Sum of the lines, before the order discount and delivery charge. */
    val linesTotal: Int get() = lines.sumOf { it.total }
    val total: Int get() = linesTotal - discount + deliveryCharge
    val mrpTotal: Int get() = lines.sumOf { it.mrp * it.qty }
    val saved: Int get() = mrpTotal - linesTotal + discount
}

/** What the server says about the service itself: set while the distributor has switched the app into maintenance. */
@Serializable
data class MaintenanceStatus(val maintenance: Boolean = false, val message: String = "", val until: Long? = null)

/** Answer to the live long poll: a fingerprint of what the app shows, plus the maintenance state. */
@Serializable
data class LiveState(val key: String, val maintenance: MaintenanceStatus = MaintenanceStatus())

/** The price of the bag as the server will charge it: offers and the delivery charge for the pharmacy's area. */
@Immutable
@Serializable
data class Quote(
    val subtotal: Int,
    val discount: Int = 0,
    val discountTitle: String? = null,
    val delivery: Int = 0,
    val total: Int,
    val nextOffer: NextOffer? = null,
)

@Immutable
@Serializable
data class NextOffer(val needed: Int, val percent: Double, val title: String = "")

@Serializable
data class GeoArea(val name: String, val standard: Int = 0, val express: Int = 0)

@Serializable
data class GeoDistrict(val name: String, val areas: List<GeoArea> = emptyList())

@Serializable
data class GeoDivision(val name: String, val districts: List<GeoDistrict> = emptyList())

@Serializable
data class PlaceOrderRequest(
    val lines: List<PlaceOrderLine>,
    val deliverTo: String,
    val payment: PaymentMethod,
    /** "standard" or "express". */
    val delivery: String = "standard",
)

@Serializable
data class PlaceOrderLine(val productId: String, val qty: Int)

@Serializable
enum class NoticeKind { Order, Offer, Announcement, Delivered, Cancelled }

@Immutable
@Serializable
data class Notice(
    val id: String,
    val kind: NoticeKind,
    val title: String,
    val body: String,
    val at: Long,
    val read: Boolean = false,
    val orderId: String? = null,
)

@Serializable
data class ProductRequest(
    val customerName: String,
    val phone: String,
    val productName: String,
    val company: String,
    val quantity: Int,
    val note: String,
)

@Serializable
data class ContactMessage(val topic: String, val message: String)

/** One slice of the spin-and-win wheel. [color] is "#rrggbb". */
@Immutable
@Serializable
data class WheelPrize(val id: String, val title: String, val color: String = "#3864F8", val category: String = "")

/** What the wheel offers: the order size that earns a spin, and the prizes still in stock. */
@Immutable
@Serializable
data class Rewards(val spinMinOrder: Int = 0, val prizes: List<WheelPrize> = emptyList())

@Immutable
@Serializable
data class ChatMessage(val fromSupport: Boolean, val text: String, val at: Long)

/** A conversation with MediFast support; staff replies arrive live. */
@Immutable
@Serializable
data class Conversation(
    val id: String,
    val code: String,
    val subject: String,
    val status: String = "new",
    val createdAt: Long = 0,
    val messages: List<ChatMessage> = emptyList(),
) {
    val lastAt: Long get() = messages.lastOrNull()?.at ?: createdAt
    val awaitingReply: Boolean get() = messages.lastOrNull()?.fromSupport == false
}

/** How to reach the distributor; shown on Contact Us and the profile. */
@Immutable
@Serializable
data class SupportInfo(
    val helpline: String,
    val phone: String,
    val email: String,
    val office: String,
    val mapUrl: String,
    val social: List<SocialLink>,
)

@Immutable
@Serializable
data class SocialLink(val network: String, val label: String, val url: String)

/**
 * What the main shell shows. The first four are the glass tab bar's tabs, in order; [Cart] is the
 * bag, opened from the round button beside the bar.
 */
enum class Tab { Home, Categories, Orders, Account, Cart }

/** The tabs in the bar, in order. */
val BarTabs = listOf(Tab.Home, Tab.Categories, Tab.Orders, Tab.Account)
