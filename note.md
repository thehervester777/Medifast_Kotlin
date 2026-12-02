# Medget app — feature notes

The Medget **app** only (pharmacy ordering app). Nothing about the admin panel here except where the app depends on it.
Last updated: 2026-11-30.

---

## 1. What it is

A B2B medicine ordering app for pharmacies. One Kotlin + Compose Multiplatform codebase runs on **Android**, **iOS** and the **web** (Kotlin/Wasm). All screens, animations and state live in `shared/src/commonMain`; the platform apps are thin hosts.

| | |
|---|---|
| App name | Medget — "A Next Gen B2B Medicine Platform" |
| Android | package `com.medget.app`, version 1.0 (code 1), min Android 8.0 (API 26), target API 36, portrait only |
| iOS | Xcode project in `iosApp/`, iOS 14+ |
| Web | `webApp/`, needs Chrome/Edge 119+, Firefox 120+ or Safari 18.2+ |
| Language | English only today (all text is in one file, ready for a Bangla copy). Bangla text (ticker, announcements) uses the Hind Siliguri font |
| Server | Talks to a REST API at `…/api/v1/` (see section 14). With no server address built in, it runs on a built-in **offline demo** (section 12) |

---

## 2. Navigation (keep as is)

**Bottom bar:** a floating frosted-glass bar with four tabs — **Home, Categories, Orders, Account** — whose highlight stretches from one tab to the next. Beside it is a round **bag button** (64) with the item count. Opening the bag floods the screen with a blue circle that grows out of the button.

- The four tabs stay alive underneath other screens, so going back never reloads them.
- Opening a screen: quick fade plus a short glide in from the right. Going back (button or Android back swipe): the screen underneath is already there, the one you leave fades out to the right.
- Moving between whole flows (splash → log in → shop, order placed → shop) uses a slower fade with a small rise.
- Taps are debounced (350 ms) so a double tap never opens a screen twice.
- A product's picture flies from the tapped card to the product page and back (shared-element move).

**Screens**

Splash · Log in · Forgot password · Verify code · Set new password · Sign up (3 steps) · Main tabs (Home / Categories / Orders / Account / Bag) · Notifications · Search · Product list (category, brand, Good Discount, New Products) · Product details · Order success · My Orders · Order details · My Profile · Update profile · Change password · Contact us · Live chat · Request product.

---

## 3. Start-up and accounts

- **Splash:** animated brand screen, then log in or straight into the shop if a session is saved. The session is kept on the device, so people stay signed in.
- **Log in:** phone number + password. Shows the helpline ("Need help? …").
- **Sign up (3 steps):**
  1. Basic information — shop name, email (optional), phone number.
  2. Location — division → district → area (pickers), full address, and an optional **referral code**. The lists come from the distributor's delivery locations; a built-in Bangladesh list is the fallback.
  3. Create password (with confirm), plus the terms and privacy note.
  - A wrong or expired referral code is rejected by the server with a clear message.
- **Forgot password:** phone number → 6-digit code screen (auto-submits on the last digit, 30-second countdown before "Resend code") → set a new password.
- **Change password** (signed in): current + new + confirm, with a "Forgot current password?" shortcut into the reset flow.
- **Update profile:** shop name, email, location, address. This address is the delivery address on every order.
- **Session expiry:** if the server rejects the saved session, the app signs out and returns to log in with "Your session ended. Please log in again."
- **Log out:** a confirmation sheet first. Logging out clears the bag, recent searches, cached data and saved order states on that phone.

---

## 4. Shopping

### Home
Header with logo, notification bell (unread dot) and profile initial · **announcement ticker** (scrolling text set by the distributor, can be dismissed with ×) · search bar · **offer banner carousel** that advances by itself, with progress dots (each banner opens a product, a category or a collection) · shortcut cards **Good Discount** (half price or more) and **New Products** (added in the last 30 days) · **Top Brands** row · **category rails** that scroll sideways, each with "View all". Loading shows shimmering skeletons.

### Categories
Server-driven category grid; each opens its product list.

### Search
- Finds products by **name, brand, generic name or manufacturer**; results update as you type.
- **Products** and **Companies** tabs.
- Sort: Relevance, Price low→high, Price high→low, Biggest discount, Newest.
- Filter: category, brand, price range (with a count of active filters and a Reset).
- **Recent searches:** last 8, newest first, no duplicates, only terms of 2+ letters; can be cleared.
- When nothing matches there is a **"Can't find your product?"** shortcut to Request product.

### Product lists
Category, brand, Good Discount and New Products pages share the same sort and filter sheet and the same product cards.

### Product card
Studio-style picture (real photo from the catalogue, otherwise a drawn illustration), brand, name, price, struck-through MRP, red discount badge (e.g. −56%), "Out of stock" marking, and a **+** button that turns into a quantity stepper once added.

### Product details
Picture and discount badge, price and MRP with "You save", manufacturer, description, pack size, generic name, stock state (In stock / Available to order / Currently unavailable to order), a quantity stepper capped at the stock on hand (99 when stock is unknown), **Add to Cart / View Cart**, and **Similar Products** (same category, in stock, up to 8). The page opens instantly with what the tapped card already knew, then refreshes quietly.

---

## 5. Bag and checkout

### Bag (cart tab)
- Each line: picture, name, company, quantity stepper, trash button.
- Delivery address strip (from the profile) with a way to add one if missing.
- Summary: Subtotal (MRP), Discount, Delivery charge, **Total**, and **Checkout**.
- **Offer nudge:** "Add ৳X more to get Y% off" when a larger cart discount is within reach.
- Empty bag: "Your cart is empty" with **Start Shopping**.
- The bag is saved on the phone and survives restarts.

### Checkout
- **Review your order** sheet: item summary, **Deliver to** (profile address — placing an order without an address shows "Add a delivery address in your profile first").
- **Delivery speed:** Standard (usually next working day) or **Express** (priority dispatch, same day where possible). Express uses the area's express charge. **Each option shows its price** ("Free" or the amount) for the bag on screen, and the choice is the one that is saved on the order.
- **Change** (next to the address) sends **this order only** to another address; the saved profile address is never touched. "Use my saved address" switches back.
- **Prescription medicine** in the bag shows a notice and a checkbox ("I will show a valid prescription on delivery"). The slide to order is refused until it is ticked.
- **Payment method:** Cash on delivery, or Buy on credit (added to the pharmacy's account).
- **Slide to place order** (shows the amount). While placing it says "Placing order…".
- The **server re-prices everything** (discounts and delivery charge); the app can't set its own prices. Prices on screen come from a live quote that refreshes after every bag change.

### Order success
Confetti, "Order placed!", order number, item count, amount saved, **Continue Shopping** and **View My Orders**. If the order earned a spin, the prize wheel opens by itself after about 2 seconds.

---

## 6. Orders

- **My Orders:** filters **All / Active / Delivered / Cancelled**. Active orders appear as blue cards with a live **5-step tracker** (Placed → Confirmed → Packed → Shipped → Delivered); past orders are listed below with a **Reorder** button.
- **Status names in the app:** Pending, Confirmed, Packed, Shipped, Delivered, Cancelled.
- **Order details:** status tracker, items with quantities and prices, totals (items, order discount, delivery charge), payment method, delivery address and delivery speed, "Need help with this order?" → Contact us.
- **Reorder:** puts the earlier order's in-stock items back in the bag at **today's prices**; if none are in stock it says so.
- **Cancel order:** a two-step button ("Tap again to confirm cancellation"). Only available while the order is **Pending or Confirmed** and no cancel request exists. After tapping, the page shows "Cancellation requested. We will confirm shortly." The distributor approves or refuses; a refusal shows "Cancellation was not possible for this order."
- **Spin & win:** when an order reaches the distributor's minimum amount and the prize list has stock, the order earns one spin (details in section 9).
- Orders open from a notification tap straight to that order.

---

## 7. Notifications

- **In-app notification centre** (bell): grouped **Today / Earlier**, "n new" count, **Mark all as read**, empty state. Built from: order placed, every status change (confirmed, packed, on the way, delivered, cancelled), replies from MediFast support, and a welcome message.
- **System notifications** for order status changes, raised while the app is open (and instantly when the live connection sees a change). Two channels: **Orders** and **Offers**.
- **Push (FCM)** on Android once a Firebase `google-services.json` is added. The server sends a data message with `title`, `body`, optional `orderId` and `channel` ("orders" or "offers"). The phone registers its token after sign-in, when online.
- Android 13+ asks for notification permission right after sign-in.
- Without Firebase the app still notifies about order changes it finds while open.

---

## 8. Live chat and support

- **Live chat** (Account → Live chat, or Contact us → Open live chat): one continuous conversation with the MediFast team, message box fixed at the bottom. Your message shows immediately ("Sending…"); a staff reply appears on its own, within about a second, and the thread scrolls to it. If sending fails the text returns to the box. A green dot says "Live · replies appear instantly". With no history it greets you with a welcome message.
  - A new message goes into your open conversation; if the last conversation was closed by staff, a new one starts.
  - A quiet refresh every 4 seconds is the safety net if the live connection drops.
- **Contact us:** "We're here to help" — live chat card first, then hotline, phone, email, office address (opens maps) and social links (Facebook, YouTube, WhatsApp, LinkedIn, Instagram). Everything is tappable. These details come from the distributor and stay readable even during maintenance.
- **Request product:** name, company, quantity, your name and phone, extra details → goes to the distributor's product requests list. Confirmation screen with "Request another product".
- **Helpline** is shown on the log-in screen, profile and the maintenance screen, one tap to call.

---

## 9. Offers, prices and rewards (all decided by the server)

| Rule | What the app does |
|---|---|
| **Cart discount** | The best active rule applies to the order; the bag shows it, plus the "add ৳X more" nudge for the next one |
| **Tier-1 bonus** | An extra percentage when the order reaches the set amount |
| **Referral welcome discount** | Code entered at sign-up (fixed or percent). Applies to the pharmacy's **first order only** |
| **Delivery charge** | The charge of the pharmacy's **area** — standard or express. Shown as "Calculated at checkout" in the bag until the server quotes it, "Free" when zero |
| **Order total** | items − order discount + delivery charge |
| **Discount %** | (MRP − price) ÷ MRP, rounded; **Good Discount** = 50% or more |
| **New Products** | Added in the last 30 days, newest first |
| **Stock** | A quantity can't go above the stock on hand; out-of-stock products can't be ordered; out-of-stock sorts last when sorting by price |
| **Spin & win** | The order's item total must reach the distributor's minimum; one spin per order; the **server picks the prize** by weight and takes it out of stock; the wheel then turns to land on it. The prize shows on the order ("Prize: …") |

---

## 10. Maintenance and switch-off

This is the screen pharmacies see when the distributor pauses the app.

**What triggers it (the app can't tell them apart)**
1. **Maintenance mode** switched on by staff, with a reason and optionally a return time.
2. The **Panel God "Medget app" switch** turned off, with an optional message and no return time.

**What the server does while it is on:** every API call except `GET status`, `GET support` and `GET locations` is refused with **503 + a message** (`{message, maintenance: true, until?}`). Nobody can browse, log in or order, even on an old copy of the app. A bare 503 with no message is treated as an ordinary server error, not maintenance.

**What the app shows:** a full-screen "**We'll be right back**" that covers everything (including the tab bar) and **blocks every tap underneath**. It fades in and out over 0.3 s.
- The reason text, or the default: "Medget is being updated. Please try again in a little while."
- If a return time was given: "**Expected back at 26/11, 5:30 PM**" (in the phone's time zone) and a countdown — "Back in about 45 min", "Back in about 2 h 10 min", or "Back any moment now". The countdown refreshes every 20 seconds.
- A **Try again** button (shows "Checking…" while it asks the server).
- A **Call helpline** button (the helpline is public, so it loads even in maintenance).
- A note: "This screen closes by itself as soon as we're back."

**How the app notices, and how it ends**
- Any API call answered with the maintenance 503.
- The live connection (section 11) carries the maintenance state, so it appears and disappears within about a second of the switch.
- A backup status check every **20 seconds**, every **8 seconds** while the screen is showing.
- When maintenance ends the screen leaves by itself and every open screen refreshes quietly. The bag, session and everything else are untouched.
- The offline demo never shows maintenance.

---

## 11. Real-time updates and background work

While the app is open and signed in it keeps itself current without the user pulling anything.

- **Live connection (long poll):** the app asks `GET live?key=…`. The server holds the request up to about 22 seconds and answers **the moment something this pharmacy sees changes**; the app then refreshes and asks again (waits 0.3 s between rounds, 4 s after a failure, 3 s while offline). The app's timeout for this call is 40 s. The key resets on log in / log out.
- **What counts as a change:** maintenance on/off, the announcement text, products (price, stock, active), home slider, contact details, this pharmacy's orders (status, items, charges, cancel request, prize), support messages and ticket status, the pharmacy's profile and the spin prizes.
- **On a change:** orders are checked and a notification is raised for each status change, and every open screen reloads quietly (a counter called `dataVersion` goes up).
- **Backup polling:** order status every **60 seconds** (15 s in the demo); maintenance status every 20 s.
- **Push messages** (when Firebase is set up) trigger the same quiet refresh.
- Measured on the same network: a staff reply wakes the app in about 5–10 ms. Over the internet speed depends on the connection.

---

## 12. Offline, errors and loading

- **Offline banner** under the status bar: "You're offline. Showing what was loaded earlier." The app returns by itself and reloads when the connection comes back.
- **Cached results** show instantly while fresh data loads (data under 30 s old isn't refetched on open).
- **Skeleton placeholders** (shimmer) instead of spinners.
- **Error states** with Try again: "You're offline" (with Wi-Fi-off icon), "Something went wrong", "Our server had a problem. Please try again in a moment."
- **Network rules:** 20-second timeout; **reads retry up to 2 times** (connection failures and 5xx); **writes never retry** (so an order can't be placed twice); a 4xx shows the server's own message; a 401 signs the user out; a maintenance 503 raises the maintenance screen.

---

## 13. Look, feel and sizing

- **Design:** the "Glass" language — light frosted surfaces, studio-lit product tiles, motion that guides the eye. Blue acts, red signals an offer, one clear primary action per screen.
- **Colours:** Action Blue `#1F4FE0`, Blue Tint `#EAF0FF`, Offer Red `#E0243B`, Red Tint `#FFE7EB`, Ink `#0A1033`, Slate `#5B6483`, Canvas `#F3F5FA`, Deep Blue `#1436B4`.
- **Fonts:** Sora (titles, prices, numbers), Manrope (interface and body), Hind Siliguri (Bangla). Scale: Title 30 · Section 19 · Card title 15 · Body 14 · Caption 12 · Overline 11. Radii 12 / 18 / 24 / 28 / capsule.
- **Size:** every size follows **ui.md** (the UI specification in the project root): 56-high buttons and fields, 24-corner cards, 28-corner panels, capsule buttons, 206-high offer banner, 132-high product tile, and so on. Sizes are exact in dp on any phone 360 dp wide or more; narrower windows are scaled down (not below 82%). One setting, `MaxScale` in `design/Adaptive.kt`.
- **Text size:** follows the phone's font setting up to **115%** (ui.md 1.1) so buttons and the tab bar never clip. Short phones get smaller hero art so the main button stays visible.
- **Motion:** staggered entrances, springy steppers, floating product art, blur on the glass bar where the phone supports it (Android 12+; otherwise the bar turns nearly solid). Animations change only graphics-layer properties, so they don't force relayout.
- **Android extras:** edge-to-edge screen, system splash hand-off, asks the display for its fastest refresh rate (120/144 Hz where available), baseline profile + R8 for speed.
- **Wide windows** (desktop browser, tablet): shown as a centred phone-width column (430 dp).

---

## 14. Server contract the app uses

Base: `…/api/v1/`. A 🔒 means the session token is sent as `Authorization: Bearer …`.

| Area | Endpoints |
|---|---|
| Accounts | `POST auth/login` · `POST auth/register` (+ optional `referralCode`) · `POST auth/otp` · `POST auth/otp/verify` · `POST auth/password/reset` · 🔒 `POST me/password` · 🔒 `GET/PUT me` |
| Catalogue | 🔒 `GET home` · `GET categories` · `GET brands` · `GET products` (`q`, `category`, `brand`, `collection`, `sort`, `minPrice`, `maxPrice`) · `GET products/{id}` · product photos at `products/{id}/image` |
| Locations | `GET locations` (divisions → districts → areas with standard/express charges; public) |
| Orders | 🔒 `POST orders/quote` · 🔒 `POST orders` · 🔒 `GET orders` · 🔒 `GET orders/{id}` · 🔒 `POST orders/{id}/cancel-request` · 🔒 `POST orders/{id}/spin` · 🔒 `GET rewards` |
| Notifications | 🔒 `GET notifications` · 🔒 `POST notifications/read` · 🔒 `POST devices` (push token) |
| Support | `GET support` (public) · 🔒 `GET support/tickets` · 🔒 `POST support/chat` · 🔒 `POST support/tickets/{id}/reply` · 🔒 `POST support/messages` · 🔒 `POST product-requests` |
| Service | `GET status` (always answers, even in maintenance) · `GET live?key=` (long poll) |

The full contract is in `docs/API.md`.

---

## 15. What the phone stores

Saved on the device (SharedPreferences on Android, UserDefaults on iOS, localStorage on web): the **session** (token + profile), the **bag**, **recent searches**, and the **last-known status of each order** (used to spot changes). Screen data is cached in memory only. Cleared on log out.

Android notes: backups are allowed; plain `http://` is only permitted when the build points at an `http://` server address (for testing on a local network).

---

## 16. Offline demo mode

With no server address built in, the app runs on a built-in backend with sample products and keeps its data on the device.

- Demo pharmacy: **01700000000** / **demo1234** ("Shifa Pharmacy", Dhanmondi, with order history). Tapping the demo note on the log-in screen fills it in.
- The older seeded account **01919795774** accepts any password of 4+ characters, or register a new pharmacy.
- Any 6-digit code passes phone verification (demo only; the live server checks a real code).
- Placed orders move through their statuses over about an hour and raise notifications.
- Differences: no maintenance, no live updates, cancel requests are applied at once, no prize wheel, chat lives in memory for the session, products are placeholders (`SampleData.kt`).

---

## 17. Build and run

| Goal | Command |
|---|---|
| Android APK against the live server (phone on the same Wi-Fi) | `./scripts/release.ps1 -Connect` → `dist/Medget-connected.apk` |
| Android APK for the emulator | `./scripts/release.ps1 -ApiUrl http://10.0.2.2:3000/api/v1/` |
| Android APK, offline demo | `./scripts/release.ps1` → `dist/Medget.apk` |
| Run tests only | `./gradlew :shared:testAndroidHostTest` (no device needed) |
| Web build | `./gradlew :webApp:wasmJsBrowserDistribution` → `webApp/build/dist/wasmJs/productionExecutable/` |
| Web, live server | open the page as `index.html?api=http://localhost:3000/api/v1/` (without `?api=` it runs the demo). The file server must send `.wasm` as `application/wasm` |
| iOS | open `iosApp/iosApp.xcodeproj` on a Mac and press Run |
| Push | put the Firebase `google-services.json` in `androidApp/` |
| Play Store | `androidApp/keystore.properties` (git-ignored), raise `versionCode`/`versionName`, `./gradlew :androidApp:bundleRelease` |

Needs JDK 17+ (on this PC: the Adoptium JDK; set `JAVA_HOME` before Gradle). The phone must reach the computer on port 3000 — allow it in Windows Firewall and keep the computer awake.

**Tests** (in `shared/src/commonTest`): catalogue search/filter/sort rules, the demo backend, the REST client (token, retries, error mapping, maintenance 503 vs bare 503, quote, live key), and the store (bag, session, restart, reorder, recent searches, sign out).

---

## 18. Known limits

- **No SMS gateway.** On the live server the reset code is real (6 digits, valid 10 minutes, burned after 5 wrong tries, reset token single-use), but it is not texted: it appears on the customer's page in the admin panel, and staff read it out after checking who is calling. Add an SMS provider before wide use. The offline demo still accepts any 6-digit code (and says so on screen).
- The web build has no browser history: the Back button leaves the app and a refresh returns to Home. The pinned navigation library (2.10.0) has no browser binding; the Android and iOS apps are not affected.
- Push notifications need a Firebase project; without it, only in-app and while-open notifications work.
- No online payment — only cash on delivery and credit (recorded, not charged).
- English only; Bangla translation file not added yet.
- Sub-categories and child categories exist in the distributor's catalogue but the app shows top-level categories only.
- Android is portrait only. The web build is for preview; the Android APK is the main target.
- Not yet tested on a physical phone in this project (no device was available); checked in Chrome and by automated tests.
- Pharmacies added by staff have no password until they use "Forgot password".

---

## 19. Where things live (code map)

```
shared/src/commonMain/kotlin/com/medget/
  App.kt, Navigation.kt         navigation host, routes, transitions, persistent tab shell
  data/                         AppStore (state, live loop, sync), models, REST client, demo backend
  design/                       tokens (Palette, fonts), components, motion, icons, art, Adaptive.kt (sizing)
  ui/                           one file per screen area:
    Shell (tab bar, bag button) · HomeTab · CategoriesTab · CartTab · Checkout · Orders
    Discover (search, product details) · ProductListScreen · Filters · Sheets
    Auth (splash, log in, forgot, verify, reset) · SignUp · Account / AccountTab (profile, contact, request)
    Extras (live chat, spin wheel) · Maintenance
shared/src/commonMain/composeResources/   strings.xml (all text), fonts
androidApp/                     Android host: notifications, push service, splash, refresh rate
iosApp/  webApp/                iOS and browser hosts
docs/API.md                     server contract
scripts/release.ps1             test + build the Android APK into dist/
```

---

## 20. Recent changes (newest first)

- **Bug-fix round (bugs.md):** express delivery is saved as chosen and priced per option; the Product Details stepper follows the bag; the empty-bag back arrow works; Update Profile checks every field inline (phone is read-only), scrolls to the first problem and saves what you typed; orders and notifications refresh themselves; "Free" delivery is no longer shown when a charge applies; all companies are listed (Home shows the first 8); the offer carousel advances on its own again, its dots are tappable and a swipe no longer opens an offer; item counts mean "different products" everywhere; the floating bag button only shows when the bag has items and hides behind the filter sheet; the chat greeting stays at the top; a Toast tells you when the quantity limit is reached; a dismissed announcement stays dismissed; the new-password minimum is 6 everywhere; "Forgot current password?" while signed in goes back to the account; the Companies search says "Search companies…"; the live server checks a real reset code (see section 18).

- UI restyled to **ui.md**: shared components (buttons, fields, chips, steppers, sheets, toasts, segmented switch, shadows and glass), Home, bag, checkout, search, product details, orders, notifications, chat and sign-in. The tab bar keeps its design and behaviour but is now 64 high with larger icons and labels, 16 from each side and 12 above the bottom edge.
- Real **live chat** replaces the one-shot "send message" form (Contact us now opens it).
- **Spin & win**, **cancel order**, **express delivery** and **referral code** added.
- **Maintenance screen** and **real-time updates** (long poll + push) added.
- All sample data removed from connected builds; the demo only runs when no server address is built in.
