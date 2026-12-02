package com.medget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.medget.ForgotRoute
import com.medget.LocalNav
import com.medget.LoginRoute
import com.medget.MainRoute
import com.medget.ResetRoute
import com.medget.SignUpRoute
import com.medget.SystemBarIcons
import com.medget.VerifyRoute
import com.medget.data.LocalStore
import com.medget.data.api.SampleData
import com.medget.design.ArtImage
import com.medget.design.BoxArt
import com.medget.design.BoxMotif
import com.medget.design.BoxPalette
import com.medget.design.ButtonTone
import com.medget.design.CapsuleArt
import com.medget.design.CircleButton
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorLine
import com.medget.design.Grad
import com.medget.design.HygieneArt
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.Icons
import com.medget.design.InputField
import com.medget.design.LogoArt
import com.medget.design.LocalScreen
import com.medget.design.LogoMark
import com.medget.design.NoFontScale
import com.medget.design.Orb
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.ScreenSurface
import com.medget.design.Shadows
import com.medget.design.SoftButton
import com.medget.design.TextLink
import com.medget.design.Txt
import com.medget.design.Wordmark
import com.medget.design.breathing
import com.medget.design.display
import com.medget.design.drifting
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.orbs
import com.medget.design.skewX
import com.medget.design.sweep
import com.medget.design.tap
import com.medget.design.errorMessage
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.back_to_log_in
import com.medget.resources.back_to_login
import com.medget.resources.reset_back_signed_in
import com.medget.resources.change
import com.medget.resources.code_sent
import com.medget.resources.confirm_password
import com.medget.resources.confirm_password_placeholder
import com.medget.resources.create_account_link
import com.medget.resources.demo_hint
import com.medget.resources.demo_otp_hint
import com.medget.resources.otp_staff_hint
import com.medget.resources.didnt_get_code
import com.medget.resources.enter_code
import com.medget.resources.error_enter_confirm
import com.medget.resources.error_password
import com.medget.resources.error_password_short
import com.medget.resources.error_passwords_mismatch
import com.medget.resources.error_phone
import com.medget.resources.forgot_password
import com.medget.resources.forgot_subtitle
import com.medget.resources.forgot_title
import com.medget.resources.log_in
import com.medget.resources.login_subtitle
import com.medget.resources.login_title
import com.medget.resources.need_help
import com.medget.resources.new_password
import com.medget.resources.new_password_placeholder
import com.medget.resources.new_to_app
import com.medget.resources.password
import com.medget.resources.password_placeholder
import com.medget.resources.password_updated
import com.medget.resources.password_updated_body
import com.medget.resources.phone_number
import com.medget.resources.phone_placeholder
import com.medget.resources.phone_placeholder_long
import com.medget.resources.resend_code
import com.medget.resources.resend_in
import com.medget.resources.reset_password
import com.medget.resources.reset_subtitle
import com.medget.resources.reset_title
import com.medget.resources.send_code
import com.medget.resources.session_expired
import com.medget.resources.verify
import com.medget.resources.verify_subtitle
import com.medget.resources.verify_title
import com.medget.resources.wrong_number
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.medget.design.enter
import com.medget.design.shadows
import org.jetbrains.compose.resources.stringResource

const val HELPLINE = "+8801952677396"

// =============================================================================================
// Splash
// =============================================================================================

private class Key(val t: Float, val v: Float, val ease: Easing = LinearEasing)

private fun track(time: Float, keys: Array<Key>): Float {
    if (time <= keys[0].t) return keys[0].v
    for (i in 0 until keys.size - 1) {
        val a = keys[i]
        val b = keys[i + 1]
        if (time <= b.t) return a.v + (b.v - a.v) * a.ease.transform((time - a.t) / (b.t - a.t))
    }
    return keys.last().v
}

private val InQuad = CubicBezierEasing(0.11f, 0f, 0.5f, 0f)
private val OutQuad = CubicBezierEasing(0.5f, 1f, 0.89f, 1f)
private val Out = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val RippleEase = CubicBezierEasing(0.1f, 0.6f, 0.3f, 1f)
private val LetterEase = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)

private val TileY = arrayOf(
    Key(0.25f, -470f, InQuad), Key(1.0f, 0f, Out), Key(1.08f, 0f, OutQuad), Key(1.4f, -64f, InQuad), Key(1.7f, 0f),
)
private val TileRot = arrayOf(Key(0.25f, -10f, InQuad), Key(1.0f, 0f), Key(1.08f, 0f, OutQuad), Key(1.4f, 4f, InQuad), Key(1.7f, 0f))
private val TileSX = arrayOf(Key(1.0f, 1f, Out), Key(1.08f, 1.16f, OutQuad), Key(1.4f, 0.95f, InQuad), Key(1.7f, 1.07f, Out), Key(1.95f, 1f))
private val TileSY = arrayOf(Key(1.0f, 1f, Out), Key(1.08f, 0.8f, OutQuad), Key(1.4f, 1.06f, InQuad), Key(1.7f, 0.93f, Out), Key(1.95f, 1f))
private val ShadowSX = arrayOf(Key(0.25f, 0.25f, InQuad), Key(1.0f, 1f, Out), Key(1.08f, 1.3f, OutQuad), Key(1.4f, 0.7f, InQuad), Key(1.7f, 1.12f, Out), Key(1.95f, 1f))
private val ShadowSY = arrayOf(Key(0.25f, 0.25f, InQuad), Key(1.0f, 1f, Out), Key(1.08f, 1.1f, OutQuad), Key(1.4f, 0.7f, InQuad), Key(1.7f, 1.05f, Out), Key(1.95f, 1f))
private val ShadowA = arrayOf(Key(0.25f, 0f, InQuad), Key(1.0f, 0.6f, Out), Key(1.08f, 0.78f, OutQuad), Key(1.4f, 0.3f, InQuad), Key(1.7f, 0.66f, Out), Key(1.95f, 0.6f))

private const val SplashSeconds = 3.5f

@Composable
fun SplashScreen() {
    SystemBarIcons(light = true)
    val nav = LocalNav.current
    val store = LocalStore.current
    val clock = remember { Animatable(0f) }
    // A saved session goes straight to the shop; otherwise to log in.
    val next = { nav.restart(if (store.session != null) MainRoute else LoginRoute) }
    LaunchedEffect(Unit) {
        clock.animateTo(SplashSeconds, tween((SplashSeconds * 1000).toInt(), easing = LinearEasing))
        next()
    }
    // The splash is artwork: its lettering keeps its size whatever the system font setting.
    NoFontScale { SplashArtwork(clock, next) }
}

@Composable
private fun SplashArtwork(clock: Animatable<Float, AnimationVector1D>, next: () -> Unit) {
    val skip = remember { MutableInteractionSource() }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Grad.Splash).clickable(skip, null) {
            if (clock.value > 0.6f) next()
        },
    ) {
        val cx = maxWidth / 2
        val y0 = maxHeight / 2
        // Drifting orbs
        SplashOrb(380.dp, Modifier.offset((-120).dp, (-110).dp).drifting(11000), 0.09f, 0.2f)
        SplashOrb(330.dp, Modifier.offset(maxWidth - 180.dp, y0 - 122.dp).drifting(13000, 4000), 0.07f, 0.16f)
        SplashOrb(340.dp, Modifier.offset((-90).dp, maxHeight - 190.dp).drifting(15000, 8000), 0.06f, 0.14f)
        // Halo behind the tile
        Box(
            Modifier.offset(cx - 200.dp, y0 - 277.dp).size(400.dp).drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        0f to Color(0x80AAC8FF), 0.42f to Color(0x29AAC8FF), 0.7f to Color(0x00AAC8FF),
                        radius = size.width / 2f,
                    ),
                )
            },
        )
        // Landing ripples
        listOf(1.0f to 0.6f, 1.2f to 0.45f, 1.7f to 0.35f).forEach { (start, a) ->
            Box(
                Modifier.offset(cx - 130.dp, y0 - 207.dp).size(260.dp)
                    .graphicsLayer {
                        val u = clock.value - start
                        if (u < 0f || u > 1.54f) {
                            alpha = 0f
                        } else if (u < 0.07f) {
                            val f = u / 0.07f
                            alpha = 0.7f * f; scaleX = 0.45f + 0.05f * f; scaleY = scaleX
                        } else {
                            val f = RippleEase.transform((u - 0.07f) / 1.47f)
                            alpha = 0.7f * (1f - f); scaleX = 0.5f + 2.7f * f; scaleY = scaleX
                        }
                    }
                    .border(2.dp, Color.White.copy(alpha = a), CircleShape),
            )
        }
        // Contact shadow
        Box(
            Modifier.offset(cx - 85.dp, y0).size(170.dp, 28.dp)
                .graphicsLayer {
                    val t = clock.value
                    scaleX = track(t, ShadowSX); scaleY = track(t, ShadowSY); alpha = track(t, ShadowA)
                }
                .drawBehind {
                    scale(1f, size.height / size.width) {
                        drawCircle(
                            Brush.radialGradient(
                                0f to Color(0xD9040E4C), 0.45f to Color(0x99040E4C), 1f to Color(0x00040E4C),
                                center = center, radius = size.width / 2f,
                            ),
                        )
                    }
                },
        )
        // Dust puffs on each landing
        listOf(1.0f to 44.dp, 1.7f to 36.dp).forEach { (start, w) ->
            listOf(-1f, 1f).forEach { dir ->
                val left = if (dir < 0) cx - (if (w == 44.dp) 83.dp else 73.dp) else cx + (if (w == 44.dp) 39.dp else 37.dp)
                Box(
                    Modifier.offset(left, y0 - 2.dp).size(w, if (w == 44.dp) 16.dp else 14.dp)
                        .graphicsLayer {
                            val u = clock.value - start
                            if (u < 0f || u > 0.98f) { alpha = 0f; return@graphicsLayer }
                            if (u < 0.14f) {
                                val f = u / 0.14f
                                translationX = dir * 4.dp.toPx() * f; scaleX = 0.4f + 0.2f * f; alpha = 0.75f * f
                            } else {
                                val f = (u - 0.14f) / 0.84f
                                translationX = dir * (4f + 60f * f) * density; scaleX = 0.6f + f; alpha = 0.75f * (1f - f)
                            }
                            scaleY = scaleX
                        }
                        .drawBehind {
                            scale(1f, size.height / size.width) {
                                drawCircle(
                                    Brush.radialGradient(
                                        0f to Color(0xB3FFFFFF), 1f to Color(0x00FFFFFF),
                                        center = center, radius = size.width / 2f,
                                    ),
                                )
                            }
                        },
                )
            }
        }
        // The logo tile
        Box(
            Modifier.offset(cx - 75.dp, y0 - 152.dp).size(150.dp)
                .graphicsLayer {
                    val t = clock.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    translationY = track(t, TileY) * density
                    rotationZ = track(t, TileRot)
                    scaleX = track(t, TileSX)
                    scaleY = track(t, TileSY)
                }
                .shadows(RoundedCornerShape(42.dp), listOf(Elevation(30.dp, 50.dp, (-18).dp, Color(0xA6040E4C))))
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFAFFFFFF), 0.6f to Color(0xF0F4F7FF), 1f to Color(0xEBE2EAFF),
                    ),
                    RoundedCornerShape(42.dp),
                )
                .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(42.dp)),
        ) {
            ArtImage(LogoArt, Modifier.offset(21.dp, 19.dp).size(108.dp, 105.dp))
        }
        // Wordmark, letter by letter
        val letters = listOf("M", "e", "d", "g", "e", "t")
        val delays = listOf(0f, 0.06f, 0.12f, 0.30f, 0.36f, 0.42f)
        Row(
            Modifier.fillMaxWidth().offset(y = y0 + 30.dp).height(56.dp).skewX(-0.14f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            letters.forEachIndexed { i, ch ->
                Txt(
                    ch,
                    display(50f, 800, if (i < 3) Color.White else Palette.Pink, lineHeight = 56f, tracking = -0.025f)
                        .copy(shadow = Shadow(Color(0x59040E4C), Offset(0f, 10f), 28f)),
                    Modifier.graphicsLayer {
                        val u = clock.value - 1.75f - delays[i]
                        when {
                            u <= 0f -> { alpha = 0f; translationY = 26f * density; scaleX = 0.8f; scaleY = 0.8f }
                            u < 0.315f -> {
                                val f = LetterEase.transform(u / 0.315f)
                                alpha = f; translationY = (26f - 32f * f) * density
                                scaleX = 0.8f + 0.25f * f; scaleY = scaleX
                            }
                            u < 0.525f -> {
                                val f = (u - 0.315f) / 0.21f
                                translationY = (-6f + 6f * f) * density; scaleX = 1.05f - 0.05f * f; scaleY = scaleX
                            }
                        }
                    },
                )
            }
        }
        Txt(
            "A Next Gen B2B Medicine Platform",
            ui(16f, 700, Color.White.copy(alpha = 0.94f), tracking = 0.01f),
            Modifier.fillMaxWidth().offset(y = y0 + 96.dp).graphicsLayer {
                val f = ((clock.value - 2.35f) / 0.5f).coerceIn(0f, 1f)
                alpha = f; translationY = 14f * (1f - Ease.Emphasized.transform(f)) * density
            },
            align = TextAlign.Center,
        )
    }
}

@Composable
private fun SplashOrb(size: Dp, modifier: Modifier, fill: Float, rim: Float) {
    Box(
        modifier.size(size).background(Color.White.copy(alpha = fill), CircleShape)
            .border(1.dp, Color.White.copy(alpha = rim), CircleShape),
    )
}

// =============================================================================================
// Log in
// =============================================================================================

@Composable
fun LoginScreen() {
    SystemBarIcons(light = true)
    val nav = LocalNav.current
    val store = LocalStore.current
    val uri = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val dy = headerTop() - 52.dp
    var phone by rememberSaveable { mutableStateOf(store.resetPhone) }
    var password by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf<StringResource?>(null) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    var busy by remember { mutableStateOf(false) }
    val submit: () -> Unit = submit@{
        if (busy) return@submit
        failure = null
        invalid = when {
            !PhonePattern.matches(phone.filter { it.isDigit() || it == '+' }) -> Res.string.error_phone
            password.isEmpty() -> Res.string.error_password
            else -> null
        }
        if (invalid != null) return@submit
        busy = true
        scope.launch {
            try {
                store.login(phone, password)
                store.resetPhone = phone
                nav.restart(MainRoute)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
            } finally {
                busy = false
            }
        }
    }

    // Short phones get a lower header and smaller art so the Log in button stays in view.
    val short = LocalScreen.current.short
    val lift = if (short) 84.dp else 0.dp
    val k = if (short) 0.82f else 1f
    ScreenSurface(glowHeight = 300.dp) {
        Box(
            Modifier.fillMaxWidth().height(330.dp - lift + dy).enter(Enter.Fade, 50)
                .background(Grad.Deep)
                .orbs(
                    Orb(300.dp, right = (-90).dp, top = (-110).dp, fill = 0.09f, rim = 0.2f),
                    Orb(300.dp, left = (-110).dp, bottom = (-150).dp, fill = 0.06f, rim = 0.14f),
                )
                .sweep(80.dp, 0.14f, 7000, 1800),
        ) {
            Row(
                Modifier.align(Alignment.TopCenter).offset(y = 56.dp + dy).enter(Enter.Zoom, 200)
                    .height(56.dp)
                    .shadows(RoundedCornerShape(18.dp), listOf(Elevation(18.dp, 36.dp, (-18).dp, Color(0xB3040E4C))))
                    .background(Color.White.copy(alpha = 0.96f), RoundedCornerShape(18.dp))
                    .border(1.dp, Color.White, RoundedCornerShape(18.dp))
                    .padding(start = 14.dp, end = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LogoMark()
                Wordmark(22f)
            }
            ArtImage(CapsuleArt, Modifier.offset(14.dp * k, 140.dp - lift * 0.55f + dy).size(105.dp * k, 118.dp * k).floating(6000))
            ArtImage(
                HygieneArt,
                Modifier.offset(150.dp, 176.dp - lift * 0.55f + dy).size(52.dp * k, 92.dp * k).alpha(0.9f).floating(5400, phaseMs = 600),
            )
        }
        Column(
            Modifier.fillMaxSize().padding(top = 300.dp - lift + dy).zIndex(1f).enter(Enter.Up, 180)
                .shadows(
                    RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    listOf(Elevation((-18).dp, 40.dp, (-24).dp, Color(0x8C06156A))),
                )
                .background(Palette.Canvas, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 22.dp + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(Modifier.enter(Enter.Rise, 300)) {
                Txt(stringResource(Res.string.login_title), display(28f, lineHeight = 34f, tracking = -0.03f))
                Txt(stringResource(Res.string.login_subtitle), ui(15f, 500, Palette.Slate, 22f), Modifier.padding(top = 6.dp))
            }
            if (store.sessionExpired) ErrorLine(stringResource(Res.string.session_expired))
            InputField(
                phone, { phone = it.filter { c -> c.isDigit() || c == '+' }.take(14); invalid = null },
                Icons.Phone, stringResource(Res.string.phone_placeholder),
                Modifier.enter(Enter.Rise, 360), label = stringResource(Res.string.phone_number), keyboardType = KeyboardType.Phone,
                error = invalid == Res.string.error_phone,
            )
            InputField(
                password, { password = it; invalid = null }, Icons.Lock, stringResource(Res.string.password_placeholder),
                Modifier.enter(Enter.Rise, 420), label = stringResource(Res.string.password), password = true,
                error = invalid == Res.string.error_password, imeAction = ImeAction.Done, onImeAction = submit,
            )
            invalid?.let { ErrorLine(stringResource(it)) }
            failure?.let { ErrorLine(errorMessage(it)) }
            Box(Modifier.fillMaxWidth().offset(y = (-6).dp).enter(Enter.Rise, 460), contentAlignment = Alignment.CenterEnd) {
                TextLink(stringResource(Res.string.forgot_password), {
                    store.resetPhone = phone
                    nav.go(ForgotRoute)
                })
            }
            PrimaryButton(
                stringResource(Res.string.log_in), submit, Modifier.fillMaxWidth().enter(Enter.Rise, 500),
                trailing = Icons.ArrowRight, loading = busy,
            )
            if (store.demo) {
                val demo = SampleData.DemoUser
                DemoHint(stringResource(Res.string.demo_hint, demo.PHONE, demo.PASSWORD), Modifier.enter(Enter.Rise, 530)) {
                    phone = demo.PHONE
                    password = demo.PASSWORD
                    invalid = null
                    failure = null
                }
            }
            Row(
                Modifier.fillMaxWidth().enter(Enter.Rise, 560),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Txt(stringResource(Res.string.new_to_app), ui(14f, 600, Palette.Slate))
                TextLink(stringResource(Res.string.create_account_link), { nav.go(SignUpRoute) })
            }
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().enter(Enter.Rise, 620), contentAlignment = Alignment.Center) {
                Row(
                    Modifier.height(46.dp).tap { uri.openUri("tel:$HELPLINE") }.glass(RoundedCornerShape(23.dp)).padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Headset, 18.dp, Palette.Blue, 2f)
                    Txt(stringResource(Res.string.need_help, HELPLINE), ui(13f, 700, Palette.Body))
                }
            }
        }
        // The carton overlaps the form sheet's top edge by about a fifth of its height.
        ArtImage(
            BoxArt("Stonil", "325mg", BoxMotif.Capsule, BoxPalette.Blue),
            Modifier.align(Alignment.TopEnd).offset((-20).dp, 300.dp - lift - 102.dp * k + dy).zIndex(2f)
                .size(115.dp * k, 128.dp * k).floating(5000, phaseMs = 300),
        )
    }
}

// =============================================================================================
// Shared layout for the hero-icon auth steps
// =============================================================================================

@Composable
private fun HeroStep(
    onBack: () -> Unit,
    icon: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    SystemBarIcons(light = false)
    val dy = headerTop() - 52.dp
    // On short phones the hero shrinks so the form and its button fit on screen.
    val short = LocalScreen.current.short
    val k = if (short) 0.72f else 1f
    ScreenSurface(glow = 0.22f) {
        Box(
            Modifier.fillMaxWidth().height(480.dp).drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        0f to Color(0x2E406EFF), 0.7f to Color(0x00406EFF),
                        center = Offset(size.width / 2f, size.height * 0.3f), radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f, center = Offset(size.width / 2f, size.height * 0.3f),
                )
            },
        )
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp + navBarBottom()),
        ) {
            Box(Modifier.fillMaxWidth().padding(top = (if (short) 64.dp else 92.dp) + dy).height(236.dp * k), contentAlignment = Alignment.Center) {
                Box(Modifier.size(212.dp * k).breathing(3600, 900).glass(CircleShape))
                Box(Modifier.size(164.dp * k).breathing(3600, 1100).glass(CircleShape))
                Box(
                    Modifier.size(112.dp * k).enter(Enter.Pop, 200, 700)
                        .shadows(CircleShape, Shadows.BlueSmall)
                        .background(Grad.Blue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Box(Modifier.graphicsLayer { scaleX = k; scaleY = k }) { icon() } }
            }
            Column(
                Modifier.fillMaxWidth().padding(top = if (short) 8.dp else 16.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(if (short) 16.dp else 22.dp),
                content = content,
            )
        }
        CircleButton(Icons.Back, onBack, Modifier.offset(16.dp, 52.dp + dy).enter(Enter.Fade, 50), iconSize = 20.dp, size = 40.dp)
    }
}

/** Why a new password can't be used yet, or null when it can. Shared with sign-up and Change Password. */
fun passwordProblem(password: String, confirm: String): StringResource? = when {
    password.isEmpty() || confirm.isEmpty() -> Res.string.error_enter_confirm
    password.length < 6 -> Res.string.error_password_short
    password != confirm -> Res.string.error_passwords_mismatch
    else -> null
}

/** Small note under a form while the app runs on demo data; [onClick] makes it tappable. */
@Composable
fun DemoHint(text: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.tap(pressedScale = 0.98f, onClick = onClick) else Modifier)
            .background(Palette.BlueTint, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Info, 16.dp, Palette.BlueDeep, 2.2f)
        Txt(text, ui(12.5f, 700, Palette.BlueDeep, 17f))
    }
}

@Composable
private fun StepTitle(title: String, subtitle: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Txt(title, display(28f, lineHeight = 34f, tracking = -0.03f), align = TextAlign.Center)
        Box(Modifier.padding(top = 8.dp).widthIn(max = 290.dp)) { subtitle() }
    }
}

// =============================================================================================
// Forgot password
// =============================================================================================

/** Bangladeshi mobile number, with or without the +88 country code. */
internal val PhonePattern = Regex("^(\\+?88)?01[3-9]\\d{8}$")

@Composable
fun ForgotScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var phone by rememberSaveable { mutableStateOf(store.resetPhone) }
    var error by rememberSaveable { mutableStateOf(false) }
    var sent by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    val turn = remember { Animatable(-220f) }
    LaunchedEffect(Unit) {
        delay(500)
        turn.animateTo(0f, tween(1300, easing = Ease.Emphasized))
    }
    val send: () -> Unit = send@{
        if (busy) return@send
        failure = null
        error = !PhonePattern.matches(phone.replace(" ", "").replace("-", ""))
        if (error) return@send
        busy = true
        scope.launch {
            try {
                store.api.requestOtp(phone)
                store.resetPhone = phone
                sent = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
            } finally {
                busy = false
            }
        }
    }
    HeroStep(onBack = nav::back, icon = {
        Box {
            Icon(Icons.ResetArrow, 54.dp, Color.White, 1.9f, Modifier.graphicsLayer { rotationZ = turn.value })
            Icon(Icons.SmallLock, 54.dp, Color.White, 1.9f)
        }
    }) {
        StepTitle(stringResource(Res.string.forgot_title), {
            Txt(stringResource(Res.string.forgot_subtitle), ui(15f, 500, Palette.Slate, 22f), align = TextAlign.Center)
        }, Modifier.enter(Enter.Rise, 450))
        Column(
            Modifier.fillMaxWidth().enter(Enter.Rise, 550).glass(RoundedCornerShape(24.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InputField(
                phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' || c == '-' }.take(16); error = false; sent = false },
                Icons.Phone, stringResource(Res.string.phone_placeholder_long), label = stringResource(Res.string.phone_number),
                keyboardType = KeyboardType.Phone, error = error, imeAction = ImeAction.Send, onImeAction = send,
            )
            if (error) ErrorLine(stringResource(Res.string.error_phone), Modifier.padding(top = 4.dp))
            failure?.let { ErrorLine(errorMessage(it), Modifier.padding(top = 4.dp)) }
            if (sent) {
                Row(
                    Modifier.padding(top = 4.dp).enter(Enter.Rise, durationMs = 400, always = true),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Check, 16.dp, Palette.BlueDeep, 2.6f)
                    Txt(stringResource(Res.string.code_sent, phone), ui(13f, 700, Palette.BlueDeep))
                }
            }
        }
        Box(Modifier.enter(Enter.Rise, 620)) {
            AnimatedContent(
                sent,
                transitionSpec = { (fadeIn(tween(250)) + scaleIn(tween(450, easing = Ease.Spring), 0.85f)) togetherWith fadeOut(tween(150)) },
                label = "send",
            ) { isSent ->
                if (isSent) {
                    PrimaryButton(stringResource(Res.string.enter_code), { nav.go(VerifyRoute) }, Modifier.fillMaxWidth(), trailing = Icons.ArrowRight)
                } else {
                    PrimaryButton(stringResource(Res.string.send_code), send, Modifier.fillMaxWidth(), leading = Icons.Send, loading = busy)
                }
            }
        }
        Box(Modifier.fillMaxWidth().offset(y = (-8).dp).enter(Enter.Rise, 680), contentAlignment = Alignment.Center) {
            // Signed in (Change Password -> "Forgot current password?"): go back to the account, not to a login page.
            TextLink(
                stringResource(if (store.session != null) Res.string.reset_back_signed_in else Res.string.back_to_login),
                nav::back, leading = Icons.ArrowLeft,
            )
        }
    }
}

// =============================================================================================
// Verify code
// =============================================================================================

@Composable
fun VerifyScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var code by rememberSaveable { mutableStateOf("") }
    var left by rememberSaveable { mutableIntStateOf(30) }
    var round by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(round) {
        while (left > 0) {
            delay(1000)
            left--
        }
    }
    LaunchedEffect(Unit) {
        delay(450)
        runCatching { focus.requestFocus() }
    }
    val verify: () -> Unit = verify@{
        if (busy || code.length != 6) return@verify
        busy = true
        failure = null
        scope.launch {
            try {
                store.resetToken = store.api.verifyOtp(store.resetPhone, code)
                nav.go(ResetRoute)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
                code = ""
            } finally {
                busy = false
            }
        }
    }
    // The last digit submits the code.
    LaunchedEffect(code) { if (code.length == 6) verify() }
    val resend: () -> Unit = {
        left = 30
        code = ""
        failure = null
        round++
        scope.launch {
            try {
                store.api.requestOtp(store.resetPhone)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
            }
        }
    }
    HeroStep(onBack = nav::back, icon = { Icon(Icons.Chat, 54.dp, Color.White, 1.9f) }) {
        StepTitle(stringResource(Res.string.verify_title), {
            val prefix = stringResource(Res.string.verify_subtitle)
            Txt(
                buildAnnotatedString {
                    append("$prefix ")
                    withStyle(SpanStyle(color = Palette.Ink, fontWeight = FontWeight.W800)) { append(store.resetPhone) }
                },
                ui(15f, 500, Palette.Slate, 22f), align = TextAlign.Center,
            )
        }, Modifier.enter(Enter.Rise, 450))
        Box(Modifier.fillMaxWidth().enter(Enter.Rise, 550)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(6) { i -> CodeBox(code.getOrNull(i), active = i == code.length, Modifier.weight(1f)) }
            }
            BasicTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(6) },
                modifier = Modifier.matchParentSize().alpha(0f).focusRequester(focus),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
            )
        }
        failure?.let { Box(Modifier.fillMaxWidth().offset(y = (-6).dp), contentAlignment = Alignment.Center) { ErrorLine(errorMessage(it)) } }
        Row(
            Modifier.fillMaxWidth().offset(y = (-6).dp).enter(Enter.Rise, 600),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Txt(stringResource(Res.string.wrong_number), ui(14f, 600, Palette.Slate))
            TextLink(stringResource(Res.string.change), nav::back)
        }
        PrimaryButton(
            stringResource(Res.string.verify), verify, Modifier.fillMaxWidth().enter(Enter.Rise, 660),
            trailing = Icons.ArrowRight, enabled = code.length == 6, loading = busy,
        )
        // Offline demo: any code works (and says so). On a live server the code comes from Medget support.
        DemoHint(stringResource(if (store.demo) Res.string.demo_otp_hint else Res.string.otp_staff_hint), Modifier.offset(y = (-8).dp))
        Box(Modifier.fillMaxWidth().height(44.dp).offset(y = (-8).dp).enter(Enter.Rise, 720), contentAlignment = Alignment.Center) {
            if (left > 0) {
                val prefix = stringResource(Res.string.resend_in)
                Txt(
                    buildAnnotatedString {
                        append("$prefix ")
                        withStyle(SpanStyle(color = Palette.Ink, fontWeight = FontWeight.W800)) {
                            append("0:" + left.toString().padStart(2, '0'))
                        }
                    },
                    ui(14f, 600, Palette.Slate),
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(stringResource(Res.string.didnt_get_code), ui(14f, 600, Palette.Slate))
                    TextLink(stringResource(Res.string.resend_code), resend)
                }
            }
        }
    }
}

@Composable
private fun CodeBox(digit: Char?, active: Boolean, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val ring by animateFloatAsState(if (active) 1f else 0f, tween(200), label = "ring")
    val base = when {
        digit != null -> Modifier.shadows(shape, Shadows.Field).background(Color.White, shape).border(1.5.dp, Color.White, shape)
        active -> Modifier.shadows(shape, Shadows.Field).background(Color.White, shape).border(1.5.dp, Palette.Blue, shape)
        else -> Modifier.background(Color.White.copy(alpha = 0.6f), shape).border(1.5.dp, Color(0x140A1033), shape)
    }
    Box(
        modifier.height(60.dp)
            .drawBehind {
                if (ring > 0f) {
                    val g = 4.dp.toPx() * ring
                    drawRoundRect(
                        Color(0x241F4FE0).copy(alpha = 0.14f * ring), Offset(-g, -g),
                        Size(size.width + 2 * g, size.height + 2 * g),
                        androidx.compose.ui.geometry.CornerRadius(16.dp.toPx() + g),
                    )
                }
            }
            .then(base),
        contentAlignment = Alignment.Center,
    ) {
        if (digit != null) {
            Txt(digit.toString(), display(24f), Modifier.enter(Enter.Pop, durationMs = 320, always = true))
        } else if (active) {
            Box(Modifier.size(2.dp, 28.dp).blinkCaret().background(Palette.Blue, RoundedCornerShape(1.dp)))
        }
    }
}

@Composable
private fun Modifier.blinkCaret(): Modifier {
    var on by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            on = !on
        }
    }
    return graphicsLayer { alpha = if (on) 1f else 0f }
}

// =============================================================================================
// Set new password
// =============================================================================================

@Composable
fun ResetScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var pw by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf<StringResource?>(null) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    var busy by remember { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf(false) }
    val submit: () -> Unit = submit@{
        if (busy) return@submit
        failure = null
        invalid = passwordProblem(pw, confirm)
        if (invalid != null) return@submit
        busy = true
        scope.launch {
            try {
                store.api.resetPassword(store.resetToken, pw)
                store.resetToken = ""
                done = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
            } finally {
                busy = false
            }
        }
    }
    HeroStep(onBack = nav::back, icon = {
        AnimatedContent(done, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) }, label = "icon") { isDone ->
            if (isDone) DrawnCheck(58.dp) else Icon(Icons.ShieldLock, 54.dp, Color.White, 1.9f)
        }
    }) {
        AnimatedContent(
            done,
            transitionSpec = { (fadeIn(tween(400)) + scaleIn(tween(500, easing = Ease.Emphasized), 0.96f)) togetherWith fadeOut(tween(200)) },
            label = "reset",
        ) { isDone ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (isDone) {
                    StepTitle(stringResource(Res.string.password_updated), {
                        Txt(stringResource(Res.string.password_updated_body), ui(15f, 500, Palette.Slate, 22f), align = TextAlign.Center)
                    })
                    Spacer(Modifier.height(8.dp))
                    val signedIn = store.session != null
                    PrimaryButton(
                        stringResource(if (signedIn) Res.string.reset_back_signed_in else Res.string.back_to_log_in),
                        { nav.restart(if (signedIn) MainRoute else LoginRoute) }, Modifier.fillMaxWidth(),
                        trailing = Icons.ArrowRight,
                    )
                } else {
                    StepTitle(stringResource(Res.string.reset_title), {
                        Txt(stringResource(Res.string.reset_subtitle), ui(15f, 500, Palette.Slate, 22f), align = TextAlign.Center)
                    }, Modifier.enter(Enter.Rise, 450).padding(bottom = 8.dp))
                    InputField(
                        pw, { pw = it; invalid = null }, Icons.Lock, stringResource(Res.string.new_password_placeholder),
                        Modifier.enter(Enter.Rise, 550),
                        label = stringResource(Res.string.new_password), required = true, password = true,
                    )
                    InputField(
                        confirm, { confirm = it; invalid = null }, Icons.Lock, stringResource(Res.string.confirm_password_placeholder),
                        Modifier.enter(Enter.Rise, 600),
                        label = stringResource(Res.string.confirm_password), required = true, password = true,
                        imeAction = ImeAction.Done, onImeAction = submit,
                    )
                    invalid?.let { ErrorLine(stringResource(it)) }
                    failure?.let { ErrorLine(errorMessage(it)) }
                    PrimaryButton(
                        stringResource(Res.string.reset_password), submit, Modifier.fillMaxWidth().enter(Enter.Rise, 660),
                        leading = Icons.Check, loading = busy,
                    )
                }
            }
        }
    }
}

/** White check mark that draws itself in (os-draw / em-draw). */
@Composable
fun DrawnCheck(size: Dp, delayMs: Int = 100, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        progress.animateTo(1f, tween(600, easing = Ease.Emphasized))
    }
    val path = remember { com.medget.design.parsePath("M5 12.5 9.5 17 19 7.5") }
    val measure = remember { PathMeasure() }
    val segment = remember { Path() }
    Box(
        modifier.size(size).drawBehind {
            val k = this.size.minDimension / 24f
            measure.setPath(path, false)
            segment.reset()
            measure.getSegment(0f, measure.length * progress.value, segment, true)
            scale(k, pivot = Offset.Zero) {
                drawPath(segment, Color.White, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        },
    )
}
