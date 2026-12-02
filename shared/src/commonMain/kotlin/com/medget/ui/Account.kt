package com.medget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import com.medget.resources.error_shop_name
import com.medget.resources.error_email
import com.medget.resources.error_location
import com.medget.resources.error_address
import com.medget.resources.phone_locked
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.medget.ChangePasswordRoute
import com.medget.ForgotRoute
import com.medget.ChatRoute
import com.medget.LocalNav
import com.medget.LoginRoute
import com.medget.SystemBarIcons
import com.medget.UpdateProfileRoute
import com.medget.data.ContactMessage
import com.medget.data.LocalStore
import com.medget.data.ProductRequest
import com.medget.data.Profile
import com.medget.data.SocialLink
import com.medget.data.SupportInfo
import com.medget.data.Tab
import com.medget.data.rememberResource
import com.medget.design.ActionBar
import com.medget.design.ArtImage
import com.medget.design.AvatarArt
import com.medget.design.BlueTile
import com.medget.design.Bone
import com.medget.design.BoxArt
import com.medget.design.BoxMotif
import com.medget.design.BoxPalette
import com.medget.design.ButtonTone
import com.medget.design.DeepPanel
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorLine
import com.medget.design.FieldLabel
import com.medget.design.FillOrScrollColumn
import com.medget.design.FrostTile
import com.medget.design.Grad
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.InputField
import com.medget.design.Orb
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.PickerField
import com.medget.design.PrimaryButton
import com.medget.design.ScreenSurface
import com.medget.design.SoftButton
import com.medget.design.Stepper
import com.medget.design.TextLink
import com.medget.design.Toast
import com.medget.design.TopBar
import com.medget.design.Txt
import com.medget.design.WashBrush
import com.medget.design.card
import com.medget.design.display
import com.medget.design.errorMessage
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.shadows
import com.medget.design.spinning
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.account_information
import com.medget.resources.address
import com.medget.resources.address_placeholder
import com.medget.resources.area
import com.medget.resources.back_to_home
import com.medget.resources.call
import com.medget.resources.cant_find_medicine
import com.medget.resources.change_password
import com.medget.resources.change_password_info
import com.medget.resources.company
import com.medget.resources.company_placeholder
import com.medget.resources.confirm_new_password
import com.medget.resources.confirm_password_placeholder
import com.medget.resources.connect_with_us
import com.medget.resources.contact_us
import com.medget.resources.current_password
import com.medget.resources.current_password_placeholder
import com.medget.resources.customer_name
import com.medget.resources.customer_name_placeholder
import com.medget.resources.district
import com.medget.resources.division
import com.medget.resources.email
import com.medget.resources.email_placeholder
import com.medget.resources.error_customer
import com.medget.resources.error_enter_confirm
import com.medget.resources.error_fill_three
import com.medget.resources.error_message
import com.medget.resources.error_product_name
import com.medget.resources.error_required
import com.medget.resources.forgot_current_password
import com.medget.resources.help_body
import com.medget.resources.helpline
import com.medget.resources.chat_open
import com.medget.resources.chat_start
import com.medget.resources.chat_start_body
import com.medget.resources.here_to_help
import com.medget.resources.hotline
import com.medget.resources.location
import com.medget.resources.logout
import com.medget.resources.message
import com.medget.resources.message_placeholder
import com.medget.resources.message_sent
import com.medget.resources.message_sent_body
import com.medget.resources.my_profile
import com.medget.resources.new_password
import com.medget.resources.new_password_placeholder
import com.medget.resources.note
import com.medget.resources.note_placeholder
import com.medget.resources.office
import com.medget.resources.password_changed
import com.medget.resources.phone
import com.medget.resources.phone_number
import com.medget.resources.phone_placeholder_long
import com.medget.resources.product_name
import com.medget.resources.product_name_placeholder
import com.medget.resources.profile_updated
import com.medget.resources.quantity
import com.medget.resources.request_another
import com.medget.resources.request_body
import com.medget.resources.request_product
import com.medget.resources.request_sent
import com.medget.resources.request_sent_body
import com.medget.resources.save_changes
import com.medget.resources.saving
import com.medget.resources.select_area
import com.medget.resources.select_district
import com.medget.resources.select_division
import com.medget.resources.send_another
import com.medget.resources.send_message
import com.medget.resources.send_us_message
import com.medget.resources.sending
import com.medget.resources.shop_details
import com.medget.resources.shop_name
import com.medget.resources.shop_name_placeholder
import com.medget.resources.submit_request
import com.medget.resources.topic
import com.medget.resources.topic_account
import com.medget.resources.topic_delivery
import com.medget.resources.topic_order
import com.medget.resources.topic_other
import com.medget.resources.units
import com.medget.resources.update_password
import com.medget.resources.update_profile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import androidx.compose.ui.unit.dp
import com.medget.design.enter
import org.jetbrains.compose.resources.stringResource

/** Scrolling form scaffold: title bar, content, and an optional pinned action bar. */
@Composable
internal fun FormScreen(
    title: String,
    bottomPadding: Dp = 130.dp,
    overlay: @Composable BoxScope.() -> Unit = {},
    bar: (@Composable () -> Unit)? = null,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    ScreenSurface(Modifier.imePadding()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll)
                .padding(start = 16.dp, end = 16.dp, top = headerTop(), bottom = bottomPadding + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TopBar(title, nav::back)
            content()
        }
        if (bar != null) Box(Modifier.align(Alignment.BottomCenter).zIndex(4f)) { bar() }
        overlay()
    }
}

/** Runs [block] once at a time, tracking busy state and the failure to show. */
internal class Submission(private val scope: CoroutineScope) {
    var busy by mutableStateOf(false)
        private set
    var failure by mutableStateOf<Throwable?>(null)

    fun run(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        failure = null
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                failure = e
            } finally {
                busy = false
            }
        }
    }
}

@Composable
internal fun rememberSubmission(): Submission {
    val scope = rememberCoroutineScope()
    return remember { Submission(scope) }
}

/** Opens tel:, mailto: and web links; a device without a handler simply does nothing. */
internal fun UriHandler.open(uri: String) {
    runCatching { openUri(uri) }
}

private fun dial(number: String) = "tel:" + number.filter { it.isDigit() || it == '+' }

@Composable
private fun SpinningAvatar(size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size).spinning(10000).drawBehind {
                drawCircle(Brush.sweepGradient(listOf(Palette.Blue, Palette.Periwinkle, Color(0xFFE0243B), Palette.Blue)))
            },
        )
        Box(Modifier.size(size - 6.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            ArtImage(AvatarArt, Modifier.size(size - 14.dp))
        }
    }
}

// =============================================================================================
// Profile
// =============================================================================================

@Composable
fun ProfileScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    val uri = LocalUriHandler.current
    val profile = store.profile
    val support = rememberResource("support", cacheKey = "support") { store.api.support() }
    val helpline = support.value?.helpline ?: HELPLINE
    val address = listOf(profile.address, profile.area, profile.district, profile.division)
        .filter { it.isNotBlank() }.distinct().joinToString(", ")
    SystemBarIcons(light = false)
    ScreenSurface(glow = 0.30f, glowHeight = 470.dp) {
        // Logout rests at the bottom on tall phones and follows the content on short ones.
        FillOrScrollColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = 24.dp + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TopBar(stringResource(Res.string.my_profile), nav::back)
            Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.enter(Enter.Zoom, 100)) {
                    SpinningAvatar(112.dp)
                    Box(
                        Modifier.align(Alignment.BottomEnd).offset((-4).dp, (-6).dp).size(28.dp)
                            .shadows(CircleShape, listOf(Elevation(6.dp, 12.dp, (-6).dp, Color(0x66102060))))
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Verified, 20.dp, Palette.Blue, 2.4f) }
                }
                Txt(
                    profile.shop, display(24f, lineHeight = 30f, tracking = -0.03f), Modifier.padding(top = 12.dp).enter(Enter.Rise, 180),
                    align = TextAlign.Center, fit = true,
                )
                Txt(profile.phone, ui(15f, 600, Palette.Slate, 22f), Modifier.enter(Enter.Rise, 220))
            }
            Column(Modifier.fillMaxWidth().enter(Enter.Rise, 280).card(RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 6.dp)) {
                Txt(stringResource(Res.string.account_information), ui(16f, 800), Modifier.padding(top = 12.dp, bottom = 2.dp))
                InfoRow(Icons.Pin, stringResource(Res.string.address), address)
                Hairline()
                InfoRow(Icons.Phone, stringResource(Res.string.phone), profile.phone)
                if (profile.email.isNotBlank()) {
                    Hairline()
                    InfoRow(Icons.Mail, stringResource(Res.string.email), profile.email)
                }
            }
            Column(Modifier.enter(Enter.Rise, 360), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    stringResource(Res.string.update_profile), { nav.go(UpdateProfileRoute) }, Modifier.fillMaxWidth(),
                    leading = Icons.Pencil, height = 52.dp, fontSize = 15f,
                )
                SoftButton(stringResource(Res.string.change_password), { nav.go(ChangePasswordRoute) }, Modifier.fillMaxWidth(), leading = Icons.Lock, height = 52.dp, fontSize = 15f)
            }
            HelplineCard(helpline, Modifier.enter(Enter.Rise, 440), onCall = { uri.open(dial(helpline)) })
            Spacer(Modifier.weight(1f))
            SoftButton(
                stringResource(Res.string.logout),
                {
                    store.signOut()
                    nav.restart(LoginRoute)
                },
                Modifier.fillMaxWidth().enter(Enter.Rise, 520),
                tone = ButtonTone.Danger, leading = Icons.Logout, height = 52.dp, fontSize = 15f,
            )
        }
    }
}

@Composable
private fun InfoRow(icon: IconSpec, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconTile(icon)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Overline(label)
            Txt(value.ifEmpty { "—" }, ui(15f, 700, Palette.Ink, 20f))
        }
    }
}

@Composable
private fun HelplineCard(number: String, modifier: Modifier, onCall: () -> Unit) {
    DeepPanel(
        modifier.fillMaxWidth(),
        radius = 24.dp,
        shadow = listOf(Elevation(22.dp, 40.dp, (-22).dp, Color(0xD91F4FE0))),
        orbs = arrayOf(Orb(170.dp, right = 60.dp, top = (-70).dp, fill = 0.08f, rim = 0.16f)),
        sweepAlpha = 0.14f, sweepPeriod = 7000,
    ) {
        Row(Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FrostTile(Icons.Headset, size = 44.dp, radius = 14.dp)
            Column(Modifier.weight(1f)) {
                Overline(stringResource(Res.string.helpline), color = Color.White)
                Txt(number, display(17f, color = Color.White, lineHeight = 24f, tracking = -0.01f), maxLines = 1, fit = true)
            }
            SoftButton(
                stringResource(Res.string.call), onCall, tone = ButtonTone.White, leading = Icons.Phone,
                height = 44.dp, fontSize = 14f, horizontalPadding = 16.dp,
            )
        }
    }
}

// =============================================================================================
// Update profile
// =============================================================================================

private val EmailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UpdateProfileScreen() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    val p = store.profile
    var shop by rememberSaveable { mutableStateOf(p.shop) }
    var email by rememberSaveable { mutableStateOf(p.email) }
    var address by rememberSaveable { mutableStateOf(p.address) }
    // One problem per field, shown right under it (and the form scrolls to the first one).
    var problems by remember { mutableStateOf(emptyMap<String, StringResource>()) }
    var toast by remember { mutableStateOf<String?>(null) }
    val location = remember { LocationDraft(p.division, p.district, p.area) }
    val submission = rememberSubmission()
    val shopSpot = remember { BringIntoViewRequester() }
    val emailSpot = remember { BringIntoViewRequester() }
    val locationSpot = remember { BringIntoViewRequester() }
    val addressSpot = remember { BringIntoViewRequester() }

    val save: () -> Unit = {
        val found = buildMap<String, StringResource> {
            if (shop.isBlank()) put("shop", Res.string.error_shop_name)
            if (email.isNotBlank() && !EmailPattern.matches(email.trim())) put("email", Res.string.error_email)
            if (!location.complete) put("location", Res.string.error_location)
            if (address.isBlank()) put("address", Res.string.error_address)
        }
        problems = found
        if (found.isEmpty()) {
            submission.run {
                // The phone number is the account's identity: it is sent back unchanged.
                store.updateProfile(
                    Profile(shop.trim(), p.phone, email.trim(), location.division, location.district, location.area, address.trim()),
                )
                toast = getString(Res.string.profile_updated)
            }
        } else {
            val first = when {
                "shop" in found -> shopSpot
                "email" in found -> emailSpot
                "location" in found -> locationSpot
                else -> addressSpot
            }
            scope.launch { first.bringIntoView() }
        }
    }

    FormScreen(
        stringResource(Res.string.update_profile),
        overlay = {
            Toast(toast, { toast = null; nav.back() }, Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp + navBarBottom()).zIndex(6f))
            Box(Modifier.matchParentSize().zIndex(10f)) { LocationSheet(location) }
        },
        bar = {
            ActionBar {
                PrimaryButton(
                    stringResource(if (submission.busy) Res.string.saving else Res.string.save_changes), save, Modifier.weight(1f),
                    leading = Icons.Check, loading = submission.busy,
                )
            }
        },
    ) {
        Box(Modifier.fillMaxWidth().enter(Enter.Zoom, 100), contentAlignment = Alignment.Center) { SpinningAvatar(92.dp) }
        Overline(stringResource(Res.string.shop_details), Modifier.enter(Enter.Fade, 160))
        InputField(
            shop, { shop = it; problems = problems - "shop" }, Icons.Store, stringResource(Res.string.shop_name_placeholder),
            Modifier.bringIntoViewRequester(shopSpot).enter(Enter.Rise, 200), label = stringResource(Res.string.shop_name), required = true,
            errorText = problems["shop"]?.let { stringResource(it) },
        )
        InputField(
            email, { email = it; problems = problems - "email" }, Icons.Mail, stringResource(Res.string.email_placeholder),
            Modifier.bringIntoViewRequester(emailSpot).enter(Enter.Rise, 260), label = stringResource(Res.string.email), optional = true,
            keyboardType = KeyboardType.Email, errorText = problems["email"]?.let { stringResource(it) },
        )
        Column(Modifier.enter(Enter.Rise, 320), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            InputField(
                p.phone, {}, Icons.Phone, stringResource(Res.string.phone_placeholder_long),
                label = stringResource(Res.string.phone_number), readOnly = true,
            )
            Txt(stringResource(Res.string.phone_locked), ui(12.5f, 600, Palette.Slate, 17f))
        }
        Overline(stringResource(Res.string.location), Modifier.padding(top = 4.dp).enter(Enter.Fade, 400))
        Column(Modifier.bringIntoViewRequester(locationSpot), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PickerField(
                stringResource(Res.string.division), location.division, stringResource(Res.string.select_division), Icons.Map, true,
                { location.picking = LocField.Division; problems = problems - "location" }, Modifier.enter(Enter.Rise, 440),
            )
            PickerField(
                stringResource(Res.string.district), location.district, stringResource(Res.string.select_district), Icons.Building,
                location.division.isNotEmpty(), { location.picking = LocField.District; problems = problems - "location" }, Modifier.enter(Enter.Rise, 480),
            )
            PickerField(
                stringResource(Res.string.area), location.area, stringResource(Res.string.select_area), Icons.Pin,
                location.district.isNotEmpty(), { location.picking = LocField.Area; problems = problems - "location" }, Modifier.enter(Enter.Rise, 520),
            )
            problems["location"]?.let { ErrorLine(stringResource(it)) }
        }
        InputField(
            address, { address = it; problems = problems - "address" }, Icons.Home, stringResource(Res.string.address_placeholder),
            Modifier.bringIntoViewRequester(addressSpot).enter(Enter.Rise, 560), label = stringResource(Res.string.address), required = true,
            multilineHeight = 104.dp, errorText = problems["address"]?.let { stringResource(it) },
        )
        submission.failure?.let { ErrorLine(errorMessage(it)) }
    }
}
// =============================================================================================
// Change password
// =============================================================================================

@Composable
fun ChangePasswordScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    var current by rememberSaveable { mutableStateOf("") }
    var fresh by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf<StringResource?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    val submission = rememberSubmission()

    val update: () -> Unit = {
        invalid = when (val problem = passwordProblem(fresh, confirm)) {
            Res.string.error_enter_confirm -> Res.string.error_fill_three
            else -> if (current.isEmpty()) Res.string.error_fill_three else problem
        }
        if (invalid == null) {
            submission.run {
                store.api.changePassword(current, fresh)
                current = ""; fresh = ""; confirm = ""
                toast = getString(Res.string.password_changed)
            }
        }
    }

    FormScreen(
        stringResource(Res.string.change_password),
        overlay = { Toast(toast, { toast = null }, Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp + navBarBottom()).zIndex(6f)) },
        bar = {
            ActionBar {
                PrimaryButton(
                    stringResource(Res.string.update_password), update, Modifier.weight(1f), leading = Icons.Lock, loading = submission.busy,
                )
            }
        },
    ) {
        Row(
            Modifier.fillMaxWidth().enter(Enter.Rise, 100).glass(RoundedCornerShape(24.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BlueTile(Icons.Lock, size = 52.dp, radius = 16.dp, iconSize = 24.dp, stroke = 2f)
            Txt(stringResource(Res.string.change_password_info), ui(14f, 600, Palette.Body, 20f))
        }
        InputField(
            current, { current = it; invalid = null }, Icons.Lock, stringResource(Res.string.current_password_placeholder),
            Modifier.enter(Enter.Rise, 180), label = stringResource(Res.string.current_password), required = true, password = true,
        )
        InputField(
            fresh, { fresh = it; invalid = null }, Icons.Lock, stringResource(Res.string.new_password_placeholder),
            Modifier.enter(Enter.Rise, 240), label = stringResource(Res.string.new_password), required = true, password = true,
        )
        InputField(
            confirm, { confirm = it; invalid = null }, Icons.Lock, stringResource(Res.string.confirm_password_placeholder),
            Modifier.enter(Enter.Rise, 300), label = stringResource(Res.string.confirm_new_password), required = true, password = true,
            imeAction = ImeAction.Done, onImeAction = update,
        )
        Box(Modifier.fillMaxWidth().offset(y = (-6).dp).enter(Enter.Rise, 400), contentAlignment = Alignment.CenterEnd) {
            TextLink(stringResource(Res.string.forgot_current_password), {
                store.resetPhone = store.profile.phone
                nav.go(ForgotRoute)
            })
        }
        invalid?.let { ErrorLine(stringResource(it)) }
        submission.failure?.let { ErrorLine(errorMessage(it)) }
    }
}

// =============================================================================================
// Contact us
// =============================================================================================

@Composable
fun ContactScreen() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val uri = LocalUriHandler.current
    val support = rememberResource("support", cacheKey = "support") { store.api.support() }

    FormScreen(stringResource(Res.string.contact_us), bottomPadding = 40.dp) {
        DeepPanel(
            Modifier.fillMaxWidth().enter(Enter.Zoom, 100),
            shadow = listOf(Elevation(26.dp, 44.dp, (-24).dp, Color(0xCC1F4FE0))),
            orbs = arrayOf(Orb(230.dp, right = (-70).dp, top = (-90).dp, fill = 0.09f, rim = 0.2f)),
            sweepAlpha = 0.16f, sweepPeriod = 7000,
        ) {
            Column(Modifier.padding(20.dp)) {
                FrostTile(Icons.Headset, size = 52.dp, radius = 16.dp, iconSize = 26.dp)
                Txt(stringResource(Res.string.here_to_help), display(22f, color = Color.White, lineHeight = 28f), Modifier.padding(top = 14.dp))
                Txt(stringResource(Res.string.help_body), ui(14f, 600, Color.White, 20f), Modifier.padding(top = 4.dp))
            }
        }
        // Live chat first: the quickest way to reach the team, with replies arriving in the app at once.
        Column(
            Modifier.fillMaxWidth().enter(Enter.Rise, 160).glass(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Txt(stringResource(Res.string.chat_start), display(18f, lineHeight = 24f))
            Txt(stringResource(Res.string.chat_start_body), ui(14f, 500, Palette.Slate, 21f))
            PrimaryButton(stringResource(Res.string.chat_open), { nav.go(ChatRoute) }, Modifier.fillMaxWidth(), leading = Icons.Chat)
        }
        val info = support.value
        if (info != null) {
            ContactCard(info, Modifier.enter(Enter.Rise, 220)) { uri.open(it) }
            if (info.social.isNotEmpty()) SocialRow(info.social, Modifier.enter(Enter.Rise, 260)) { uri.open(it) }
        } else {
            Column(Modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(4) { Bone(null, 40.dp, radius = 12.dp) }
            }
        }
    }
}
/** Helpline, phone, email and office, each one tap away. */
@Composable
private fun ContactCard(info: SupportInfo, modifier: Modifier, open: (String) -> Unit) {
    Column(modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(horizontal = 14.dp, vertical = 4.dp)) {
        ContactRow(Icons.Headset, stringResource(Res.string.hotline), info.helpline, Icons.Phone) { open(dial(info.helpline)) }
        if (info.phone.isNotBlank() && info.phone != info.helpline) {
            Hairline()
            ContactRow(Icons.Phone, stringResource(Res.string.phone), info.phone, Icons.Phone) { open(dial(info.phone)) }
        }
        if (info.email.isNotBlank()) {
            Hairline()
            ContactRow(Icons.Mail, stringResource(Res.string.email), info.email, Icons.Send) { open("mailto:${info.email}") }
        }
        if (info.office.isNotBlank()) {
            Hairline()
            ContactRow(Icons.Map, stringResource(Res.string.office), info.office, Icons.ArrowUpRight) {
                if (info.mapUrl.isNotBlank()) open(info.mapUrl)
            }
        }
    }
}

@Composable
private fun ContactRow(icon: IconSpec, label: String, value: String, action: IconSpec, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).tap(pressedScale = 0.98f, onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(icon, size = 42.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Overline(label)
            // Emails and numbers have no spaces: they shrink onto one line instead of breaking.
            Txt(value, ui(15f, 700, Palette.Ink, 20f), fit = true)
        }
        Box(Modifier.size(38.dp).glass(CircleShape), contentAlignment = Alignment.Center) {
            Icon(action, 17.dp, Palette.Blue, 2.2f)
        }
    }
}

private fun socialIcon(network: String): IconSpec = when (network.lowercase()) {
    "facebook" -> Icons.Facebook
    "youtube" -> Icons.YouTube
    "whatsapp" -> Icons.WhatsApp
    "linkedin" -> Icons.LinkedIn
    else -> Icons.Globe
}

@Composable
private fun SocialRow(links: List<SocialLink>, modifier: Modifier, open: (String) -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Overline(stringResource(Res.string.connect_with_us), Modifier.padding(start = 4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            links.forEach { link ->
                Column(
                    Modifier.weight(1f).tap(pressedScale = 0.92f, haptic = true) { open(link.url) }
                        .card(RoundedCornerShape(20.dp)).padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconTile(socialIcon(link.network), size = 40.dp, radius = 20.dp)
                    Txt(link.label, ui(11.5f, 700, Palette.Body), Modifier.padding(horizontal = 4.dp), maxLines = 1, fit = true)
                }
            }
        }
    }
}

@Composable
private fun TopicChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier.height(44.dp).tap(pressedScale = 0.94f, onClick = onClick)
            .then(
                if (selected) Modifier.shadows(shape, listOf(Elevation(8.dp, 16.dp, (-10).dp, Color(0xCC1F4FE0)))).background(Grad.Blue, shape)
                else Modifier.background(Color.White, shape).border(1.dp, Color(0x140A1033), shape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Txt(
            label, ui(13.5f, if (selected) 800 else 700, if (selected) Color.White else Palette.Body),
            Modifier.padding(horizontal = 4.dp), maxLines = 1, fit = true,
        )
    }
}

@Composable
private fun SuccessCard(title: String, body: @Composable () -> Unit, again: String, onAgain: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(64.dp).enter(Enter.Pop, always = true)
                .shadows(CircleShape, listOf(Elevation(14.dp, 26.dp, (-12).dp, Color(0xCC1F4FE0))))
                .background(Grad.Blue, CircleShape),
            contentAlignment = Alignment.Center,
        ) { DrawnCheck(30.dp, delayMs = 250) }
        Txt(title, display(19f, lineHeight = 26f), Modifier.padding(top = 6.dp))
        body()
        TextLink(again, onAgain)
    }
}

// =============================================================================================
// Request product
// =============================================================================================

private const val NameMarker = "\u0000"

@Composable
fun RequestScreen() {
    val nav = LocalNav.current
    val store = LocalStore.current
    var customer by rememberSaveable { mutableStateOf(store.profile.shop) }
    var phone by rememberSaveable { mutableStateOf(store.profile.phone) }
    var name by rememberSaveable { mutableStateOf("") }
    var company by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var qty by rememberSaveable { mutableIntStateOf(1) }
    var invalid by remember { mutableStateOf<StringResource?>(null) }
    var sent by rememberSaveable { mutableStateOf(false) }
    val submission = rememberSubmission()
    val submit: () -> Unit = {
        invalid = when {
            customer.isBlank() || phone.length < 11 -> Res.string.error_customer
            name.isBlank() -> Res.string.error_product_name
            else -> null
        }
        if (invalid == null) {
            submission.run {
                store.api.requestProduct(ProductRequest(customer.trim(), phone.trim(), name.trim(), company.trim(), qty, note.trim()))
                sent = true
            }
        }
    }

    FormScreen(
        stringResource(Res.string.request_product),
        bar = {
            ActionBar {
                AnimatedContent(sent, Modifier.weight(1f), transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) }, label = "reqBar") { isSent ->
                    if (isSent) {
                        PrimaryButton(stringResource(Res.string.back_to_home), { nav.tab(Tab.Home) }, Modifier.fillMaxWidth(), trailing = Icons.ArrowRight)
                    } else {
                        PrimaryButton(
                            stringResource(Res.string.submit_request), submit, Modifier.fillMaxWidth(),
                            leading = Icons.Send, loading = submission.busy,
                        )
                    }
                }
            }
        },
    ) {
        val wash = remember { WashBrush(Color(0xFFDCE6FF), cx = 0.85f, cy = 0.2f, stop = 0.62f) }
        Box(
            Modifier.fillMaxWidth().heightIn(min = 132.dp).enter(Enter.Zoom, 100)
                .card(RoundedCornerShape(26.dp)).background(wash, RoundedCornerShape(26.dp)),
        ) {
            Column(Modifier.align(Alignment.CenterStart).padding(start = 18.dp, end = 140.dp, top = 18.dp, bottom = 18.dp)) {
                Txt(stringResource(Res.string.cant_find_medicine), display(20f, lineHeight = 26f))
                Txt(stringResource(Res.string.request_body), ui(14f, 500, Palette.Slate, 20f), Modifier.padding(top = 6.dp))
            }
            ArtImage(
                BoxArt("", motif = BoxMotif.Question, palette = BoxPalette.Mystery),
                Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(104.dp, 116.dp).floating(5500),
            )
        }
        AnimatedContent(
            sent,
            transitionSpec = { (fadeIn(tween(300)) + scaleIn(tween(500, easing = Ease.Emphasized), 0.94f)) togetherWith fadeOut(tween(180)) },
            label = "request",
        ) { isSent ->
            if (isSent) {
                // The translated sentence wraps a marker where the product name goes, so the name can be bold.
                val body = stringResource(Res.string.request_sent_body, NameMarker)
                SuccessCard(
                    stringResource(Res.string.request_sent),
                    {
                        Txt(
                            buildAnnotatedString {
                                val (before, after) = body.split(NameMarker).let { it.first() to it.getOrElse(1) { "" } }
                                append(before)
                                withStyle(SpanStyle(color = Palette.Ink, fontWeight = FontWeight.W800)) { append(name.trim()) }
                                append(after)
                            },
                            ui(14f, 500, Palette.Slate, 21f), align = TextAlign.Center,
                        )
                    },
                    stringResource(Res.string.request_another),
                ) { sent = false; name = ""; company = ""; note = ""; qty = 1 }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    InputField(
                        customer, { customer = it; invalid = null }, Icons.User, stringResource(Res.string.customer_name_placeholder),
                        Modifier.enter(Enter.Rise, 200), label = stringResource(Res.string.customer_name), required = true,
                        error = invalid == Res.string.error_customer && customer.isBlank(),
                    )
                    InputField(
                        phone, { phone = it.filter { c -> c.isDigit() || c == '+' }.take(14); invalid = null }, Icons.Phone,
                        stringResource(Res.string.phone_placeholder_long),
                        Modifier.enter(Enter.Rise, 240), label = stringResource(Res.string.phone_number), required = true,
                        keyboardType = KeyboardType.Phone, error = invalid == Res.string.error_customer && phone.length < 11,
                    )
                    InputField(
                        name, { name = it; invalid = null }, Icons.PlusSquare, stringResource(Res.string.product_name_placeholder),
                        Modifier.enter(Enter.Rise, 280), label = stringResource(Res.string.product_name), required = true,
                        error = invalid == Res.string.error_product_name,
                    )
                    InputField(
                        company, { company = it }, Icons.Building, stringResource(Res.string.company_placeholder),
                        Modifier.enter(Enter.Rise, 320), label = stringResource(Res.string.company), optional = true,
                    )
                    Column(Modifier.enter(Enter.Rise, 360), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel(stringResource(Res.string.quantity), required = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Stepper(qty, { qty = (qty - 1).coerceAtLeast(1) }, { qty++ }, width = 148.dp, height = 52.dp)
                            Txt(pluralStringResource(Res.plurals.units, qty), ui(14f, 600, Palette.Slate))
                        }
                    }
                    InputField(
                        note, { note = it }, Icons.Pencil, stringResource(Res.string.note_placeholder),
                        Modifier.enter(Enter.Rise, 420), label = stringResource(Res.string.note), optional = true, multilineHeight = 96.dp,
                    )
                    invalid?.let { ErrorLine(stringResource(it)) }
                    submission.failure?.let { ErrorLine(errorMessage(it)) }
                }
            }
        }
    }
}
