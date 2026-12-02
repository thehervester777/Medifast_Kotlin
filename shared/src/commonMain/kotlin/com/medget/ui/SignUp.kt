package com.medget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.medget.data.Registration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.medget.LocalNav
import com.medget.MainRoute
import com.medget.SystemBarIcons
import com.medget.data.LocalStore
import com.medget.data.Profile
import com.medget.design.ActionBar
import com.medget.design.ButtonTone
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorLine
import com.medget.design.FrostTile
import com.medget.design.Grad
import com.medget.design.Icon
import com.medget.design.Icons
import com.medget.design.InputField
import com.medget.design.LocalScreen
import com.medget.design.Orb
import com.medget.design.Palette
import com.medget.design.PickerField
import com.medget.design.PrimaryButton
import com.medget.design.ScreenSurface
import com.medget.design.SoftButton
import com.medget.design.Txt
import com.medget.design.display
import com.medget.design.headerTop
import com.medget.design.orbs
import com.medget.design.overline
import com.medget.design.shadows
import com.medget.design.sweep
import com.medget.design.errorMessage
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.referral_code
import com.medget.resources.referral_placeholder
import com.medget.resources.address
import com.medget.resources.address_placeholder
import com.medget.resources.and
import com.medget.resources.area
import com.medget.resources.confirm_password
import com.medget.resources.create_account
import com.medget.resources.district
import com.medget.resources.division
import com.medget.resources.email
import com.medget.resources.email_placeholder
import com.medget.resources.error_signup_basic
import com.medget.resources.error_signup_location
import com.medget.resources.next
import com.medget.resources.password
import com.medget.resources.password_placeholder
import com.medget.resources.phone_number
import com.medget.resources.phone_placeholder_long
import com.medget.resources.previous
import com.medget.resources.privacy_policy
import com.medget.resources.register
import com.medget.resources.select_area
import com.medget.resources.select_district
import com.medget.resources.select_division
import com.medget.resources.shop_name
import com.medget.resources.shop_name_placeholder
import com.medget.resources.signup_confirm_placeholder
import com.medget.resources.step1_sub
import com.medget.resources.step1_title
import com.medget.resources.step2_sub
import com.medget.resources.step2_title
import com.medget.resources.step3_sub
import com.medget.resources.step3_title
import com.medget.resources.step_of
import com.medget.resources.terms_of_service
import com.medget.resources.terms_prefix
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.StringResource
import com.medget.design.enter
import org.jetbrains.compose.resources.stringResource

private data class StepInfo(val title: StringResource, val subtitle: StringResource, val icon: com.medget.design.IconSpec)

private val Steps = listOf(
    StepInfo(Res.string.step1_title, Res.string.step1_sub, Icons.User),
    StepInfo(Res.string.step2_title, Res.string.step2_sub, Icons.Pin),
    StepInfo(Res.string.step3_title, Res.string.step3_sub, Icons.Lock),
)

@Composable
fun SignUpScreen() {
    SystemBarIcons(light = true)
    val nav = LocalNav.current
    val store = LocalStore.current
    val dy = headerTop() - 52.dp

    var step by rememberSaveable { mutableIntStateOf(0) }
    var shop by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var pw by rememberSaveable { mutableStateOf("") }
    var pw2 by rememberSaveable { mutableStateOf("") }
    var referral by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<StringResource?>(null) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    val location = remember { LocationDraft("", "", "") }
    val scope = rememberCoroutineScope()
    var submitting by remember { mutableStateOf(false) }

    val back: () -> Unit = { if (step > 0) { step--; error = null; failure = null } else nav.back() }
    BackPress(step > 0 && location.picking == null) { back() }

    val next: () -> Unit = {
        failure = null
        error = when (step) {
            0 -> if (shop.isBlank() || !PhonePattern.matches(phone)) Res.string.error_signup_basic else null
            1 -> if (!location.complete || address.isBlank()) Res.string.error_signup_location else null
            else -> passwordProblem(pw, pw2)
        }
        if (error == null) {
            if (step < 2) {
                step++
            } else if (!submitting) {
                submitting = true
                scope.launch {
                    try {
                        store.register(
                            Registration(
                                shop = shop.trim(),
                                email = email.trim(),
                                phone = phone.trim(),
                                division = location.division,
                                district = location.district,
                                area = location.area,
                                address = address.trim(),
                                password = pw,
                                referralCode = referral.trim(),
                            ),
                        )
                        store.resetPhone = phone.trim()
                        nav.restart(MainRoute)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Throwable) {
                        failure = e
                    } finally {
                        submitting = false
                    }
                }
            }
        }
    }

    // Short phones get a tighter header so more of the form is visible.
    val lift = if (LocalScreen.current.short) 32.dp else 0.dp
    ScreenSurface(glowHeight = 300.dp, modifier = Modifier.imePadding()) {
        // Blue header
        Box(
            Modifier.fillMaxWidth().height(276.dp - lift + dy).enter(Enter.Fade, 50)
                .background(Grad.Deep)
                .orbs(
                    Orb(300.dp, right = (-150).dp, top = (-170).dp, fill = 0.09f, rim = 0.2f),
                    Orb(300.dp, right = (-120).dp, bottom = (-210).dp, fill = 0.06f, rim = 0.14f),
                )
                .sweep(80.dp, 0.14f, 7000, 1800),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).offset(y = 52.dp + dy).enter(Enter.Fade, 100),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(44.dp).tap(onClick = back)
                        .background(Color.White.copy(alpha = 0.16f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Back, 22.dp, Color.White, 2f) }
                Txt(
                    stringResource(Res.string.create_account), display(18f, color = Color.White, lineHeight = 24f), Modifier.weight(1f),
                    align = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(Modifier.size(44.dp))
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = 112.dp - lift / 4 + dy).enter(Enter.Rise, 180)) {
                AnimatedContent(step, label = "stepLabel") { s ->
                    Txt(stringResource(Res.string.step_of, s + 1), overline(Color.White))
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        val fill by animateFloatAsState(
                            if (i <= step) 1f else 0f, tween(900, 150, Ease.Emphasized), label = "seg$i",
                        )
                        Box(
                            Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.26f)),
                        ) {
                            Box(
                                Modifier.fillMaxSize()
                                    .graphicsLayer { scaleX = fill; transformOrigin = TransformOrigin(0f, 0.5f) }
                                    .background(Color.White, RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }
            }
            AnimatedContent(
                step,
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = 156.dp - lift / 2 + dy).enter(Enter.Rise, 260),
                transitionSpec = {
                    val fwd = targetState > initialState
                    (slideInHorizontally(tween(420, easing = Ease.Emphasized)) { if (fwd) it / 3 else -it / 3 } + fadeIn(tween(300)))
                        .togetherWith(slideOutHorizontally(tween(420, easing = Ease.Emphasized)) { if (fwd) -it / 3 else it / 3 } + fadeOut(tween(200)))
                },
                label = "stepHead",
            ) { s ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    FrostTile(Steps[s].icon, Modifier.enter(Enter.Pop, 120, always = true), size = 48.dp, radius = 16.dp, iconSize = 24.dp)
                    Column {
                        Txt(stringResource(Steps[s].title), display(21f, color = Color.White, lineHeight = 26f), maxLines = 1, fit = true)
                        Txt(stringResource(Steps[s].subtitle), ui(14f, 600, Color.White, 20f), Modifier.padding(top = 2.dp), maxLines = 2)
                    }
                }
            }
        }
        // Form sheet
        val sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        Box(
            Modifier.fillMaxSize().padding(top = 246.dp - lift + dy).zIndex(1f).enter(Enter.Up, 180)
                .shadows(sheet, listOf(Elevation((-18).dp, 40.dp, (-24).dp, Color(0x8C06156A))))
                .background(Palette.Canvas, sheet),
        ) {
            AnimatedContent(
                step,
                Modifier.fillMaxSize(),
                transitionSpec = {
                    val fwd = targetState > initialState
                    (slideInHorizontally(tween(460, easing = Ease.Emphasized)) { if (fwd) it else -it } + fadeIn(tween(300)))
                        .togetherWith(slideOutHorizontally(tween(460, easing = Ease.Emphasized)) { if (fwd) -it / 3 else it / 3 } + fadeOut(tween(220)))
                },
                label = "stepForm",
            ) { s ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (s) {
                        0 -> {
                            InputField(
                                shop, { shop = it; error = null }, Icons.Store, stringResource(Res.string.shop_name_placeholder),
                                Modifier.enter(Enter.Rise, 300), label = stringResource(Res.string.shop_name), required = true,
                            )
                            InputField(
                                email, { email = it }, Icons.Mail, stringResource(Res.string.email_placeholder),
                                Modifier.enter(Enter.Rise, 360), label = stringResource(Res.string.email), optional = true,
                                keyboardType = KeyboardType.Email,
                            )
                            InputField(
                                phone, { phone = it.filter { c -> c.isDigit() || c == '+' }.take(14); error = null }, Icons.Phone,
                                stringResource(Res.string.phone_placeholder_long), Modifier.enter(Enter.Rise, 420),
                                label = stringResource(Res.string.phone_number),
                                required = true, keyboardType = KeyboardType.Phone, onImeAction = next,
                            )
                        }
                        1 -> {
                            PickerField(
                                stringResource(Res.string.division), location.division, stringResource(Res.string.select_division), Icons.Map, true,
                                { location.picking = LocField.Division }, Modifier.enter(Enter.Rise, 100, always = true),
                            )
                            PickerField(
                                stringResource(Res.string.district), location.district, stringResource(Res.string.select_district), Icons.Building,
                                location.division.isNotEmpty(),
                                { location.picking = LocField.District }, Modifier.enter(Enter.Rise, 160, always = true),
                            )
                            PickerField(
                                stringResource(Res.string.area), location.area, stringResource(Res.string.select_area), Icons.Pin,
                                location.district.isNotEmpty(),
                                { location.picking = LocField.Area }, Modifier.enter(Enter.Rise, 220, always = true),
                            )
                            InputField(
                                address, { address = it; error = null }, Icons.Home, stringResource(Res.string.address_placeholder),
                                Modifier.enter(Enter.Rise, 280, always = true), label = stringResource(Res.string.address), required = true,
                                multilineHeight = 104.dp,
                            )
                            InputField(
                                referral, { referral = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }.take(20); error = null },
                                Icons.Tag, stringResource(Res.string.referral_placeholder),
                                Modifier.enter(Enter.Rise, 340, always = true), label = stringResource(Res.string.referral_code), optional = true,
                            )
                        }
                        else -> {
                            InputField(
                                pw, { pw = it; error = null }, Icons.Lock, stringResource(Res.string.password_placeholder),
                                Modifier.enter(Enter.Rise, 100, always = true), label = stringResource(Res.string.password),
                                required = true, password = true,
                            )
                            InputField(
                                pw2, { pw2 = it; error = null }, Icons.Lock, stringResource(Res.string.signup_confirm_placeholder),
                                Modifier.enter(Enter.Rise, 160, always = true), label = stringResource(Res.string.confirm_password),
                                required = true, password = true, imeAction = ImeAction.Done, onImeAction = next,
                            )
                            Row(
                                Modifier.padding(top = 4.dp).enter(Enter.Rise, 260, always = true)
                                    .background(Palette.BlueTint, RoundedCornerShape(18.dp))
                                    .border(1.dp, Color(0xFFD5E0FD), RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Info, 20.dp, Palette.Blue, 2f)
                                val prefix = stringResource(Res.string.terms_prefix)
                                val terms = stringResource(Res.string.terms_of_service)
                                val and = stringResource(Res.string.and)
                                val privacy = stringResource(Res.string.privacy_policy)
                                Txt(
                                    buildAnnotatedString {
                                        append("$prefix ")
                                        withStyle(SpanStyle(fontWeight = FontWeight.W800, color = Palette.Ink)) { append(terms) }
                                        append(" $and ")
                                        withStyle(SpanStyle(fontWeight = FontWeight.W800, color = Palette.Ink)) { append(privacy) }
                                        append(".")
                                    },
                                    ui(13f, 600, Palette.Body, 20f),
                                )
                            }
                        }
                    }
                    error?.let { ErrorLine(stringResource(it)) }
                    failure?.let { ErrorLine(errorMessage(it)) }
                }
            }
        }
        ActionBar(Modifier.align(Alignment.BottomCenter).zIndex(4f)) {
            if (step > 0) {
                SoftButton(
                    stringResource(Res.string.previous), back, Modifier.weight(1f), tone = ButtonTone.Outline,
                    leading = Icons.ArrowLeft, height = 56.dp, fontSize = 16f,
                )
            }
            PrimaryButton(
                stringResource(if (step == 2) Res.string.register else Res.string.next), next, Modifier.weight(1f),
                trailing = Icons.ArrowRight, loading = submitting,
            )
        }
        Box(Modifier.matchParentSize().zIndex(10f)) { LocationSheet(location) }
    }
}
