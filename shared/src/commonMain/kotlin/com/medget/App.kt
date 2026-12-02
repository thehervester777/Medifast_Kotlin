@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.medget

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.medget.data.AppStore
import com.medget.data.LocalStore
import androidx.compose.foundation.layout.padding
import com.medget.design.AdaptiveScreen
import com.medget.design.Toast
import com.medget.design.navBarBottom
import com.medget.design.AngleGradient
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.IntroScope
import com.medget.design.LocalArtMeasurer
import com.medget.design.LocalFonts
import com.medget.design.LocalNavAnimScope
import com.medget.design.LocalMotionGate
import com.medget.design.LocalSharedScope
import com.medget.design.LocalShellOnTop
import com.medget.design.MotionGate
import com.medget.design.OfflineBanner
import com.medget.design.Palette
import com.medget.design.rememberFonts
import com.medget.design.shadows
import com.medget.ui.ChangePasswordScreen
import com.medget.ui.ChatScreen
import com.medget.ui.ContactScreen
import com.medget.ui.ForgotScreen
import com.medget.ui.LoginScreen
import com.medget.ui.MainShell
import com.medget.ui.MaintenanceOverlay
import com.medget.ui.NotificationsScreen
import com.medget.ui.OrderDetailsScreen
import com.medget.ui.OrderSuccessScreen
import com.medget.ui.OrdersScreen
import com.medget.ui.ProductListScreen
import com.medget.ui.ProductScreen
import com.medget.ui.ProfileScreen
import com.medget.ui.RequestScreen
import com.medget.ui.ResetScreen
import com.medget.ui.SearchScreen
import com.medget.ui.SignUpScreen
import com.medget.ui.SplashScreen
import com.medget.ui.UpdateProfileScreen
import com.medget.ui.VerifyScreen

// Opening a screen: it fades in over the current one while gliding the last ~28dp into place from
// the right; the screen underneath stays exactly where it is until it's covered.
// Going back (button or swipe): the screen underneath is there at once, fully drawn, and the one
// you leave fades out while drifting a little to the right on top of it. Nothing ever passes
// through an empty frame, so a picture flying back to its card always lands on a visible screen.
// During an Android back swipe the leave animation follows the finger.
private const val FadeInMs = 240
private const val GlideMs = 420
private const val LeaveFadeMs = 220
private const val LeaveSlideMs = 300

private val push: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(FadeInMs, easing = Ease.Css)) + slideInHorizontally(tween(GlideMs, easing = Ease.Smooth)) { it / 14 }
}
private val pushAway: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    ExitTransition.KeepUntilTransitionsFinished
}
private val popIn: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    EnterTransition.None
}
private val popAway: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(LeaveFadeMs, easing = Ease.Css)) + slideOutHorizontally(tween(LeaveSlideMs, easing = Ease.Smooth)) { it / 10 }
}

/** Jumps between whole flows (splash → log in → shop, order placed): a slower fade with a small rise. */
private val reveal: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(400, easing = Ease.Css)) + slideInVertically(tween(560, easing = Ease.Smooth)) { it / 52 }
}
private val conceal: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(300, easing = Ease.Css))
}

private inline fun <reified T : Any> NavGraphBuilder.screen(
    noinline enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = push,
    noinline exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = pushAway,
    noinline popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = popIn,
    noinline popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = popAway,
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T>(
        enterTransition = enter,
        exitTransition = exit,
        popEnterTransition = popEnter,
        popExitTransition = popExit,
    ) { entry ->
        CompositionLocalProvider(LocalNavAnimScope provides this) {
            IntroScope { content(entry) }
        }
    }
}

/**
 * The whole app. [startDestination] and [configure] exist for tooling (screenshots of a given
 * screen); the Android, iOS and web hosts use the defaults.
 */
@Composable
fun MedgetApp(startDestination: Any? = null, configure: (AppStore) -> Unit = {}) {
    val fonts = rememberFonts()
    val measurer = rememberTextMeasurer(cacheSize = 24)
    val scope = rememberCoroutineScope()
    val store = remember { AppStore(platformKeyValueStore(), scope).also(configure) }
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context).components { add(KtorNetworkFetcherFactory()) }.crossfade(true).build()
    }
    LaunchedEffect(store) { store.startSync() }

    CompositionLocalProvider(
        LocalFonts provides fonts,
        LocalArtMeasurer provides measurer,
        LocalStore provides store,
    ) {
        PhoneFrame {
            SharedTransitionLayout(Modifier.fillMaxSize().background(Palette.Canvas)) {
                val controller = rememberNavController()
                val nav = remember(controller) { Nav(controller, store) }

                // A server-side sign-out (expired token) returns to log in.
                LaunchedEffect(store.sessionExpired) { if (store.sessionExpired) nav.restart(LoginRoute) }
                // Opening the app from an order notification shows that order.
                LaunchedEffect(Unit) {
                    DeepLinks.orderId.collect { id ->
                        if (id != null && store.session != null && controller.currentBackStackEntry?.destination?.hasRoute<SplashRoute>() != true) {
                            DeepLinks.orderId.value = null
                            nav.go(OrderRoute(id))
                        }
                    }
                }

                val shell = remember { ShellState() }
                CompositionLocalProvider(LocalSharedScope provides this, LocalNav provides nav) {
                    PersistentShell(controller, shell)
                    NavHost(
                        navController = controller,
                        startDestination = startDestination ?: SplashRoute,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = push,
                        exitTransition = pushAway,
                        popEnterTransition = popIn,
                        popExitTransition = popAway,
                    ) {
                        screen<SplashRoute>(exit = conceal) { SplashScreen() }
                        // Log in and sign up fade away to uncover the main tabs, which sit underneath.
                        screen<LoginRoute>(
                            enter = {
                                if (initialState.destination.hasRoute<SplashRoute>() ||
                                    initialState.destination.hasRoute<MainRoute>()
                                ) reveal(this) else push(this)
                            },
                            exit = { if (targetState.destination.hasRoute<MainRoute>()) conceal(this) else pushAway(this) },
                        ) { LoginScreen() }
                        screen<ForgotRoute> { ForgotScreen() }
                        screen<VerifyRoute> { VerifyScreen() }
                        screen<ResetRoute> { ResetScreen() }
                        screen<SignUpRoute>(
                            exit = { if (targetState.destination.hasRoute<MainRoute>()) conceal(this) else pushAway(this) },
                        ) { SignUpScreen() }
                        screen<MainRoute>(
                            enter = {
                                if (initialState.destination.hasRoute<LoginRoute>() ||
                                    initialState.destination.hasRoute<SignUpRoute>() ||
                                    initialState.destination.hasRoute<SplashRoute>() ||
                                    initialState.destination.hasRoute<OrderSuccessRoute>()
                                ) reveal(this) else push(this)
                            },
                            exit = {
                                if (targetState.destination.hasRoute<LoginRoute>() ||
                                    targetState.destination.hasRoute<OrderSuccessRoute>()
                                ) conceal(this) else pushAway(this)
                            },
                        ) { ShellPlaceholder(shell) }
                        screen<NotificationsRoute> { NotificationsScreen() }
                        screen<SearchRoute> { SearchScreen(it.toRoute()) }
                        screen<ProductListRoute> { ProductListScreen(it.toRoute<ProductListRoute>()) }
                        screen<ProductRoute> { ProductScreen(it.toRoute()) }
                        screen<OrderSuccessRoute>(enter = reveal, exit = conceal, popExit = conceal) {
                            OrderSuccessScreen(it.toRoute<OrderSuccessRoute>().orderId)
                        }
                        screen<OrdersRoute> { OrdersScreen() }
                        screen<OrderRoute> { OrderDetailsScreen(it.toRoute<OrderRoute>().orderId) }
                        screen<ProfileRoute> { ProfileScreen() }
                        screen<UpdateProfileRoute> { UpdateProfileScreen() }
                        screen<ChangePasswordRoute> { ChangePasswordScreen() }
                        screen<ContactRoute> { ContactScreen() }
                        screen<RequestRoute> { RequestScreen() }
                        screen<ChatRoute> { ChatScreen() }
                    }
                }
            }
            MaintenanceOverlay()
            Toast(store.message, { store.message = null }, Modifier.align(Alignment.BottomCenter).padding(bottom = 104.dp + navBarBottom()))
            OfflineBanner(Modifier.align(Alignment.TopCenter))
        }
    }
}

/** What the navigation host tells the persistent main tabs, and how they're animating. */
@Stable
private class ShellState {
    /** Stand-ins currently composed: the tabs are on screen or on their way in or out. */
    var shown by mutableIntStateOf(0)

    val alpha = Animatable(0f)

    /** Horizontal shift as a fraction of the width, while gliding back in. */
    val shiftX = Animatable(0f)

    /** Vertical shift as a fraction of the height, while rising in after log in. */
    val riseY = Animatable(0f)

    /** Whether the tabs have appeared since they were last created (log in shows them fresh). */
    var appeared = false
}

/**
 * Home, Categories, Orders, Account and the bag stay composed underneath pushed screens instead of
 * being rebuilt on every return. They animate like any other screen: they fade out quickly when a
 * screen opens over them, and fade back in gliding from the left when it closes. While hidden they
 * draw nothing, take no touches and pause their looping animations.
 */
@Composable
private fun PersistentShell(controller: NavHostController, shell: ShellState) {
    val stack by controller.currentBackStack.collectAsState()
    // Kept until its stand-in has finished leaving (e.g. while log in fades in after logout).
    if (stack.none { it.destination.hasRoute<MainRoute>() } && shell.shown == 0) {
        shell.appeared = false
        return
    }
    val onTop = stack.lastOrNull()?.destination?.hasRoute<MainRoute>() == true
    LaunchedEffect(onTop) {
        if (onTop) {
            if (!shell.appeared) {
                // First appearance (after splash, log in or sign up): a slower fade with a small rise.
                shell.appeared = true
                shell.shiftX.snapTo(0f)
                shell.riseY.snapTo(1f / 52)
                launch { shell.riseY.animateTo(0f, tween(560, easing = Ease.Smooth)) }
                shell.alpha.animateTo(1f, tween(400, easing = Ease.Css))
            } else {
                // Back from a screen over the tabs: they're simply there, as they were, while the
                // screen on top fades away.
                shell.riseY.snapTo(0f)
                shell.shiftX.snapTo(0f)
                shell.alpha.snapTo(1f)
            }
        } else {
            // A screen is opening over the tabs: stay in place underneath until it has covered
            // them, then stop drawing.
            delay(GlideMs.toLong() + 40)
            shell.alpha.snapTo(0f)
        }
    }
    val gate = remember(shell) { MotionGate { shell.alpha.value > 0f } }
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer {
                alpha = shell.alpha.value
                translationX = shell.shiftX.value * size.width
                translationY = shell.riseY.value * size.height
            }
            .drawWithContent { if (shell.alpha.value > 0f) drawContent() }
            .then(if (onTop) Modifier else Modifier.blockTouches().clearAndSetSemantics {}),
    ) {
        CompositionLocalProvider(LocalMotionGate provides gate, LocalShellOnTop provides onTop) {
            IntroScope { MainShell(active = onTop) }
        }
    }
}

/** MainRoute's destination: transparent, keeping [PersistentShell] alive while it is composed. */
@Composable
private fun ShellPlaceholder(shell: ShellState) {
    DisposableEffect(shell) {
        shell.shown++
        onDispose { shell.shown-- }
    }
    Spacer(Modifier.fillMaxSize())
}

/** Swallows every touch so a covered layer can't be tapped through the screen above it. */
private fun Modifier.blockTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}

private val DesktopBackdrop = AngleGradient(
    160f,
    listOf(0f to Color(0xFFE9EEFB), 0.5f to Color(0xFFF3F5FA), 1f to Color(0xFFE6ECFA)),
)

/**
 * On phones the app fills the screen, scaled to fit narrow ones. In a wide window (desktop browser,
 * tablet) it is shown as a centred phone-sized column so layouts keep their proportions.
 */
@Composable
private fun PhoneFrame(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    // ui.md 1.1: on the web and desktop the app sits in a 390 x min(844, window - 48) frame, corner 44, on #E4E9F4.
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFFE4E9F4))) {
        if (maxWidth <= 600.dp) {
            AdaptiveScreen(Modifier.fillMaxSize(), content = content)
        } else {
            val shape = RoundedCornerShape(44.dp)
            AdaptiveScreen(
                Modifier.align(Alignment.Center)
                    .width(390.dp)
                    .height(min(maxHeight - 48.dp, 844.dp))
                    .shadows(shape, listOf(Elevation(40.dp, 80.dp, (-30).dp, Color(0x73102060))))
                    .clip(shape),
                content = content,
            )
        }
    }
}
