package com.medget

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import com.medget.data.AppStore
import com.medget.data.Product
import com.medget.data.Tab
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Serializable object SplashRoute
@Serializable object LoginRoute
@Serializable object ForgotRoute
@Serializable object VerifyRoute
@Serializable object ResetRoute
@Serializable object SignUpRoute
@Serializable object MainRoute
@Serializable object NotificationsRoute
@Serializable data class SearchRoute(val query: String = "", val companies: Boolean = false)
/** [origin] namespaces the shared-element key so the shot flies from the card that was tapped. */
@Serializable data class ProductRoute(val id: String, val origin: String = "")
/**
 * A catalogue page: one category, one brand, Good Discount or New Products. The kind travels as
 * its name because enum route arguments need a custom NavType outside Android.
 */
@Serializable data class ProductListRoute(val kindName: String, val value: String = "", val title: String = "") {
    constructor(kind: ListKind, value: String = "", title: String = "") : this(kind.name, value, title)

    val kind: ListKind get() = ListKind.valueOf(kindName)
}

enum class ListKind { Category, Brand, GoodDiscount, NewArrivals }

@Serializable data class OrderSuccessRoute(val orderId: String)
@Serializable object OrdersRoute
@Serializable data class OrderRoute(val orderId: String)
@Serializable object ProfileRoute
@Serializable object UpdateProfileRoute
@Serializable object ChangePasswordRoute
@Serializable object ContactRoute
@Serializable object RequestRoute
@Serializable object ChatRoute

fun artKey(origin: String, productId: String) = "art/$origin/$productId"

/** Navigation actions with a short debounce so double taps never push a screen twice. */
@Stable
class Nav(private val controller: NavHostController, private val store: AppStore) {
    private var last: TimeMark? = null

    private fun ready(): Boolean {
        val l = last
        if (l != null && l.elapsedNow() < 350.milliseconds) return false
        last = TimeSource.Monotonic.markNow()
        return true
    }

    fun go(route: Any) {
        if (ready()) controller.navigate(route)
    }

    fun back() {
        if (ready() && controller.previousBackStackEntry != null) controller.popBackStack()
    }

    fun product(id: String, origin: String) = go(ProductRoute(id, origin))

    /** Opens a product from a card that already has its details, so the page appears instantly. */
    fun product(product: Product, origin: String) {
        store.primeProduct(product)
        go(ProductRoute(product.id, origin))
    }

    /** Navigates to [route], removing the current screen from history. */
    fun replace(route: Any) {
        if (!ready()) return
        val current = controller.currentBackStackEntry?.destination?.id
        controller.navigate(route) {
            if (current != null) popUpTo(current) { inclusive = true }
        }
    }

    /** Returns to the tabbed home shell on [tab]. */
    fun tab(tab: Tab) {
        store.showTab(tab)
        if (controller.currentBackStackEntry?.destination?.route?.contains("MainRoute") != true) {
            last = TimeSource.Monotonic.markNow()
            if (!controller.popBackStack(MainRoute, inclusive = false)) {
                controller.navigate(MainRoute) { popUpTo(controller.graph.id) { inclusive = true } }
            }
        }
    }

    /** Clears history and starts fresh at [route] (log in / log out). */
    fun restart(route: Any) {
        last = TimeSource.Monotonic.markNow()
        store.showTab(Tab.Home)
        controller.navigate(route) { popUpTo(controller.graph.id) { inclusive = true } }
    }
}

val LocalNav = staticCompositionLocalOf<Nav> { error("Nav not provided") }
