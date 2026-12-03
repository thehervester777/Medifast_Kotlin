# Medget

B2B medicine ordering app for pharmacies: Android, iOS and web from one **Kotlin + Compose
Multiplatform** codebase. All UI, animation and state live in `shared/src/commonMain`; the platform
apps are thin hosts.

```
Medifast_Kotlin/
├── shared/            the whole app, shared by every platform
│   └── src/commonMain/kotlin/com/medget/
│       ├── App.kt, Navigation.kt    navigation host, routes and transitions
│       ├── data/                    state (Store), models, cached loading, API client and demo backend
│       ├── design/                  design system: tokens, components, motion, icons, art, adaptive sizing
│       └── ui/                      screens, one file per screen or area:
│             Shell.kt (glass tab bar, bag button), HomeTab, CategoriesTab, CartTab, Checkout,
│             AccountTab, Orders, Discover (search, product), ProductListScreen, Auth, SignUp,
│             Account (profile, contact, request), Sheets, Filters
├── androidApp/        Android host: splash hand-off, edge-to-edge, 120 Hz, notifications, FCM
├── iosApp/            Xcode project hosting the shared UI, iOS 14+
├── webApp/            browser host (Kotlin/Wasm)
├── docs/API.md        REST API contract for the backend team
├── scripts/           release.ps1: builds the Android APK into dist/
└── dist/              build outputs (not committed)
```

## Features

- **Navigation:** a floating frosted-glass tab bar (Home, Categories, Orders, Account) whose
  highlight stretches between tabs, and a round bag button beside it with the item count; the bag
  opens with a blue circle that floods out of the button. Screens open with a quick fade and a
  short glide (back glides in from the left); the tabs stay alive underneath, so going back never
  reloads them.
- **Accounts:** phone + password log in that stays signed in, 3-step registration, forgot password
  with SMS code, change password, log out (asks first). The Account tab shows the shop and an
  orders summary, with notifications, offers, profile and support one tap away.
- **Home:** branded header with notifications bell, search that stays reachable while scrolling,
  promo banner carousel, Good Discount / New Products shortcuts, Top Brands, and category rails
  (Medicine, Injectables, Hygiene products) that scroll sideways, each with View all.
- **Catalogue:** server-driven categories; category, brand, Good Discount (≥ 50% off) and New
  Products (last 30 days) pages with sort and filters; product cards with image, brand, price,
  struck MRP, red discount badge and add-to-cart; product details with description, pack size,
  generic name, stock and quantity selector; similar products.
- **Search:** by product name, brand, generic name or manufacturer; sort by price/discount/newest;
  filter by category, brand and price range; recent searches; a Request Product shortcut when
  nothing matches; a Companies tab that lists every company as a two-column grid of cards (the
  company's initial on a plate in its own colour, name underneath) and opens that company's products.
- **Cart and checkout:** the bag button with live count beside the tab bar (and on catalogue
  screens), quantities limited to stock, delivery address from the profile, review sheet with
  payment method (cash on delivery / credit), slide to place the order, confirmation with order
  number and summary.
- **Orders:** history (newest first) with status filters, live tracker (Pending → Confirmed →
  Packed → Shipped → Delivered / Cancelled), details with items, totals, payment and address,
  Reorder.
- **Profile and support:** profile, update profile, one-tap helpline; Contact Us with hotline,
  email, office and social links (all tappable) plus a message form; Request Product form.
- **Notifications:** in-app notification centre with unread count and mark-all-read; system
  notifications for order status changes; FCM push on Android once Firebase is configured.
- **Everywhere:** loading skeletons, error states with retry, an offline banner, and automatic
  reload when the connection returns. All text is in one resource file, ready for Bangla.
- **Every phone size:** phones narrower than 360dp (iPhone SE) are scaled to fit, short phones get
  smaller heroes and illustrations so the main button stays visible, labels shrink instead of
  clipping, and system font size is honoured up to 120%. See `design/Adaptive.kt`.

## Configuration

| What | Where |
|---|---|
| **Backend URL** | `AppConfig.API_BASE_URL` (`shared/.../data/Config.kt`) is empty by default = the built-in demo backend. On Android it is set from the build: `./scripts/release.ps1 -Connect` (or `-ApiUrl …`), see *Connect to the MediFast admin panel*. The API is described in [`docs/API.md`](docs/API.md). |
| Order status polling | Same file: `ORDER_SYNC_SECONDS_LIVE` (default 60 s). |
| Push notifications | Put the Firebase project's `google-services.json` in `androidApp/` (see below). |
| Play Store signing | `androidApp/keystore.properties` (see below). |
| Fallback helpline | `HELPLINE` in `shared/.../ui/Auth.kt`; everywhere else the number comes from `GET support`. |

### Demo backend

With no `API_BASE_URL` the app runs on an offline demo backend that keeps its data on the device:

- **Demo pharmacy:** phone **01700000000**, password **demo1234** ("Shifa Pharmacy", Dhanmondi,
  with order history). Tapping the demo note on the log-in screen fills these in.
- The older seeded account **01919795774** accepts any password of 4+ characters, or register a
  new pharmacy.
- Any 6-digit code passes phone verification (demo only; a live server checks a real code that
  staff read out from the customer's page in the admin panel).
- Placed orders move through their statuses over about an hour and raise notifications.
- Catalogue, prices and contact details are placeholders (`SampleData.kt`).

### Connect to the MediFast admin panel

The admin panel (`D:\MediFast\medifast-admin\web`) serves this app's API at `/api/v1/` from its own
data, so the app and the panel share pharmacies, catalogue, orders and support messages:

1. In the panel folder: `npm run build`, then `npm start` (listens on port 3000).
2. Build the app against it: `./scripts/release.ps1 -Connect` (phone on the same Wi-Fi as the
   computer; allow port 3000 through Windows Firewall) → `dist/Medget-connected.apk`.
   For the Android emulator use `./scripts/release.ps1 -ApiUrl http://10.0.2.2:3000/api/v1/`.
3. Create a pharmacy account in the app (or add one in the panel under Customers; it then sets its
   password with *Forgot password*). The panel starts with no sample data. Orders placed in the app
   appear in the panel's Orders (Pending); moving them to Accepted / In Process / In-Transit /
   Delivered updates the app's tracker within a second. Cancel requests, spin & win, delivery speed,
   referral codes and the support chat are all linked the same way.

## Run on Android

Requires JDK 17+ (Android Studio's bundled JDK works) and the Android SDK.

```
./gradlew :androidApp:installRelease     # optimized build, the one to judge smoothness on
./gradlew :androidApp:installDebug       # debug build, noticeably slower
./scripts/release.ps1                    # runs the tests, builds the release APK into dist/Medget.apk
```

Judge frame rate on the **release** build: it is R8-optimized and ships a baseline profile, so the
UI runs as precompiled code from the first launch. Supports Android 8.0 (API 26) and later.

### Push notifications (FCM)

1. Create a Firebase project and add an Android app with package `com.medget.app`.
2. Download `google-services.json` into `androidApp/`. The build picks it up automatically.
3. On the backend, send data messages as described in `docs/API.md` → *Push notifications*.

Without the file the app still shows notifications for order changes it finds while open.

### Play Store release

1. Create an upload key once:
   `keytool -genkeypair -v -keystore medget-upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`
2. Create `androidApp/keystore.properties` (it is git-ignored):
   ```
   storeFile=../medget-upload.jks
   storePassword=…
   keyAlias=upload
   keyPassword=…
   ```
3. Raise `versionCode` / `versionName` in `androidApp/build.gradle.kts`.
4. `./gradlew :androidApp:bundleRelease` → upload `androidApp/build/outputs/bundle/release/*.aab`
   to Play Console (Play App Signing recommended).

Without `keystore.properties` release builds are signed with the debug key, which installs on
devices but is not accepted by Play.

## Run on iOS (macOS only)

1. Install Xcode 15+ and a JDK 17+ (`JAVA_HOME` must be set for the Gradle step).
2. Open `iosApp/iosApp.xcodeproj`.
3. Pick a simulator or device and press Run. The "Compile Kotlin Framework" build phase runs
   `./gradlew :shared:embedAndSignAppleFrameworkForXcode` automatically.
4. For a physical device, set your Team under *Signing & Capabilities*.

Deployment target is iOS 14. `CADisableMinimumFrameDurationOnPhone` is enabled in `Info.plist`, so
ProMotion iPhones render at 120 Hz. Order-status notifications work while the app is open; remote
push on iOS needs APNs keys and the Firebase iOS SDK added in Xcode.

## Web

```
./gradlew :webApp:wasmJsBrowserDevelopmentRun        # local dev server
./gradlew :webApp:wasmJsBrowserDistribution          # production build
```

The production files are in `webApp/build/dist/wasmJs/productionExecutable/`. Host them on any
static host (Firebase Hosting, Netlify, Nginx, S3 + CloudFront). The server must send `.wasm` files
as `application/wasm`. On a desktop-sized window the app is shown as a centred phone-width column.
Kotlin/Wasm needs a current browser (Chrome/Edge 119+, Firefox 120+, Safari 18.2+).

If the backend is on another domain, allow the web origin in its CORS settings.

## Adding Bangla

All text is in `shared/src/commonMain/composeResources/values/strings.xml`. Copy it to
`composeResources/values-bn/strings.xml` and translate the values; the app follows the device
language. The Bangla typeface (Hind Siliguri) is already bundled.

## Tests

```
./gradlew :shared:testAndroidHostTest    # demo backend rules, catalogue filters, bag, REST client
```

The tests live in `shared/src/commonTest` and run on the computer against Android, no device needed.

## Performance notes

- Entrance, float, spin and breathing animations change only graphics-layer properties, so they
  never trigger recomposition or relayout.
- Lists, grids and product rails are lazy, so only visible items are composed.
- The light sweep on buttons and banners animates only while it crosses the surface.
- Product illustrations are vector drawings with text measured once and cached; catalogue photos
  load through Coil with caching.
- Android requests the display's fastest mode (`preferredDisplayModeId`); many devices otherwise
  cap apps at 60 Hz.
