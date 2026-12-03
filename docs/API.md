# Medget REST API contract

This is the API the Medget apps (Android, iOS, web) call. The backend team implements these
endpoints; the app's client is `shared/src/commonMain/kotlin/com/medget/data/api/HttpMedgetApi.kt`.
Until a base URL is configured the app runs on a built-in demo backend
(`FakeMedgetApi.kt`) that follows the same rules, so it doubles as a reference implementation.

> **Reference server:** the MediFast admin panel (medifast-admin/web) implements this contract at `/api/v1/` on its own data, so the app can run against it end to end (see the README's *Connect to the MediFast admin panel*).

## Conventions

| | |
|---|---|
| Base URL | Set in `AppConfig.API_BASE_URL` (`shared/src/commonMain/kotlin/com/medget/data/Config.kt`), e.g. `https://api.example.com/v1`. Paths below are relative to it. |
| Format | JSON bodies, `Content-Type: application/json`, UTF-8. |
| Auth | Endpoints marked 🔒 need `Authorization: Bearer <token>` (the token from log in / register). |
| Money | Whole Taka as integers (`1625` = ৳1,625). |
| Time | Epoch milliseconds (UTC) as integers. |
| Phone | Bangladeshi mobile number as typed, e.g. `01919795774` (the app also accepts `+88…`). Normalise server-side. |
| Unknown fields | The app ignores fields it doesn't know, so new fields can be added at any time. Optional fields may be omitted or `null`. |
| Enums | Sent and expected exactly as written here (case-sensitive). |

### Errors

| Status | Body | What the app does |
|---|---|---|
| 2xx | Response as documented | — |
| 401 | anything | Signs the user out and returns to Log In with "Your session ended". |
| 4xx (other) | `{"message": "Text for the user"}` | Shows `message` under the form or list. Write it for pharmacy staff. |
| 5xx | anything | Shows "Our server had a problem. Please try again in a moment." |
| No response / timeout (20 s) | — | Shows the offline message and retries when the connection returns. |

GET requests are retried up to twice on 5xx or connection failures. Writes (POST/PUT) are never
retried automatically, so placing an order can't create duplicates; the user taps again.

## Objects

**Session**
```json
{ "token": "opaque-string", "profile": Profile }
```

**Profile**
```json
{
  "shop": "none pharma", "phone": "01919795774", "email": "",
  "division": "Dhaka", "district": "Dhaka", "area": "Kadamtali",
  "address": "House 12, Road 3"
}
```

**Product**
```json
{
  "id": "stonil", "name": "Stonil 325mg", "company": "Gk pharma",
  "price": 1625, "mrp": 1800, "categoryId": "medicine",
  "inStock": true,
  "units": 12,
  "packSize": "Box of 10 × 10 tablets",
  "genericName": "Paracetamol",
  "description": "Text shown under About this product.",
  "imageUrl": "https://cdn.example.com/p/stonil.png",
  "addedAt": 1761400000000
}
```
- `price` is the pharmacy's price; `mrp` is printed retail price. The red discount badge is computed
  as `round((mrp - price) / mrp × 100)`.
- `units` (optional) is stock on hand: the quantity selector stops there and "N units available" is
  shown. Omit when unknown.
- `imageUrl` (optional): a transparent PNG/WebP on no background looks best. Without it the app
  draws a generic carton.
- `addedAt` drives **New Products** (last 30 days).

**Category** — `{ "id": "medicine", "name": "Medicine", "art": "capsule", "tint": 4292667135 }`
`art` picks the illustration: `capsule`, `syringe`, `hygiene`, `pillpack`, `thermometer`.
`tint` is an ARGB colour as a number (`0xFFDCE6FF` = 4292667135) for the card's wash.
The first category is shown as the large blue card, the next three as a tall card beside two small
ones, the rest as wide cards.

**Brand** — `{ "id": "sun-pharma", "name": "Sun Pharma", "initial": "S", "tint": 4294962929, "ink": 4291304500 }`
`name` must equal `Product.company` for that brand's products (brand pages filter by it).

**Banner** (home carousel)
```json
{ "id": "mega", "badge": "MEGA BIG SELL OFFER", "percent": 14, "art": "fexo",
  "productId": null, "categoryId": "medicine", "collection": null }
```
Tapping opens, in order of precedence: `productId` → that product; `collection`
(`GoodDiscount` | `NewArrivals`) → that page; `categoryId` → that category; otherwise search.
`art` is a product id or category art key used for the illustration.

**Order**
```json
{
  "id": "o-24017", "number": "MG-24017", "placedAt": 1761400000000,
  "status": "Confirmed",
  "lines": [ { "productId": "stonil", "name": "Stonil 325mg", "company": "Gk pharma",
               "qty": 1, "price": 1625, "mrp": 1800, "imageUrl": null } ],
  "deliverTo": "House 12, Road 3",
  "payment": "CashOnDelivery"
}
```
- `status`: `Pending` → `Confirmed` → `Packed` → `Shipped` → `Delivered`, or `Cancelled`.
- `payment`: `CashOnDelivery` | `Credit`.
- Lines keep name and price **as ordered**, so history doesn't change when the catalogue does.
- `number` is what staff and customers quote on the phone.

**Notice** (notification centre)
```json
{ "id": "n1", "kind": "Order", "title": "Order confirmed", "body": "…", "at": 1761400000000,
  "read": false, "orderId": "o-24017" }
```
`kind`: `Order`, `Offer`, `Announcement`, `Delivered`, `Cancelled`. A notice with `orderId` opens
that order; `Offer` opens Good Discount.

**SupportInfo**
```json
{
  "helpline": "+8801952677396", "phone": "+8801952677396", "email": "support@example.com",
  "office": "Office address, Dhaka", "mapUrl": "https://maps.google.com/?q=…",
  "social": [ { "network": "facebook", "label": "Facebook", "url": "https://facebook.com/…" } ]
}
```
`network` picks the icon: `facebook`, `youtube`, `whatsapp`, `linkedin`; anything else shows a globe.

## Endpoints

### Accounts

| Method & path | Body | Response |
|---|---|---|
| `POST auth/login` | `{ "phone", "password" }` | `Session` |
| `POST auth/register` | `{ "shop", "email", "phone", "division", "district", "area", "address", "password" }` | `Session` |
| `POST auth/otp` | `{ "phone" }` — issue a 6-digit code (valid 10 min; asking again within 30 s keeps the same code). The MediFast admin panel shows it on the customer's page for staff to read out; a deployment with an SMS provider would text it instead | `204` |
| `POST auth/otp/verify` | `{ "phone", "code" }` — the code must match; 5 wrong tries burn it | `{ "resetToken": "…" }` (random, single-use, 15 min); `400` when wrong or expired |
| `POST auth/password/reset` | `{ "resetToken", "password" }` — password of 6+ characters | `204`; `400` when the token is unknown, used or expired |
| `POST me/password` 🔒 | `{ "current", "new" }` | `204`; `4xx` with message if `current` is wrong |
| `GET me` 🔒 | — | `Profile` |
| `PUT me` 🔒 | `Profile` | updated `Profile` |

Use `4xx` + `message` for "No account found for this number", "Incorrect password",
"An account with this number already exists", "That code didn't work", etc.

### Catalogue

| Method & path | Response |
|---|---|
| `GET home` 🔒 | `{ "banners": [Banner], "brands": [Brand], "rails": [Rail], "announcement": "…" or null }` |
| `GET categories` 🔒 | `[Category]` |
| `GET brands` 🔒 | `[Brand]` — every active company, most products first: the Companies tab in search and the brand filter. (The Top Brands strip is the `brands` list inside `GET home`.) |
| `GET products` 🔒 | `[Product]` (query parameters below) |
| `GET products/{id}` 🔒 | `Product`; `404` + message if gone |

`Rail` = `{ "categoryId": "medicine", "title": "Medicine", "products": [Product] }`. The app shows
rails in the order sent (the brief asks for Medicine, Injectables, Hygiene products), each scrolling
sideways with a View all link to the full category. 8–12 products per rail is plenty.
`announcement` is the scrolling banner under the header (Bangla is fine).

**`GET products` query parameters** (all optional, combine with AND):

| Parameter | Meaning |
|---|---|
| `q` | Search text: match product name, company/brand, generic name and category name, case-insensitive. |
| `category` | Category id. May repeat: `category=medicine&category=hygiene` (OR within the list). |
| `brand` | Company name, exact (case-insensitive). May repeat. |
| `collection` | `GoodDiscount` (discount ≥ 50%) or `NewArrivals` (added in the last 30 days). |
| `sort` | `Relevance` (default), `PriceLowHigh`, `PriceHighLow`, `Discount` (biggest first), `Newest`. For `NewArrivals`, treat `Relevance` as `Newest`. |
| `minPrice`, `maxPrice` | Inclusive price bounds in Taka. |

Please list out-of-stock products after in-stock ones. Paging isn't needed for catalogues up to a
few thousand products; if it is later, add `page`/`pageSize` and the app will be updated.

### Orders

| Method & path | Body | Response |
|---|---|---|
| `POST orders` 🔒 | `{ "lines": [{ "productId", "qty" }], "deliverTo": "…", "payment": "CashOnDelivery" }` | the new `Order` (status `Pending`) |
| `GET orders` 🔒 | — | `[Order]`, newest first |
| `GET orders/{id}` 🔒 | — | `Order` |

On `POST orders` the server is the source of truth for prices and stock: re-price each line,
cap or reject quantities above stock, and reject out-of-stock items with a message
("Metryl 60ml is out of stock. Remove it to continue."). The app clears the bag only on success.

**Reorder** is done on the device: it fetches each product of a past order with
`GET products/{id}` and adds the in-stock ones to the bag at today's price. No endpoint needed.

### Notifications

| Method & path | Body | Response |
|---|---|---|
| `GET notifications` 🔒 | — | `[Notice]`, newest first |
| `POST notifications/read` 🔒 | `{ "ids": ["n1", "n2"] }` | `204` |
| `POST devices` 🔒 | `{ "token": "<FCM token>", "platform": "android" }` | `204` — store per user; a user can have several devices |

The unread count on the bell comes from `GET notifications`.

### Real-time updates

| Method & path | Response |
|---|---|
| `GET status` | `{ maintenance, message, until }`. Answers even during maintenance. |
| `GET live?key=<last key>` | `{ key, maintenance }`. A long poll: it answers at once if `key` is out of date, otherwise it holds the request (up to ~22 s) and answers as soon as anything this pharmacy sees changes (maintenance, an order status, a reply, prices, stock). Call it again with the new key. Works without a token too (maintenance only). |

During maintenance every other call returns `503` with `{ "message", "maintenance": true, "until" }`; `support`, `locations`, `status` and `live` keep answering.

### Delivery speed, cancel requests, spin & win, referral codes

| Method & path | Body | Response |
|---|---|---|
| `POST orders/quote` 🔒 | `{ "lines": […], "delivery": "standard" \| "express" }` | `Quote`; express uses the area's express charge |
| `POST orders` 🔒 | adds `"delivery": "standard" \| "express"` | `Order` with `delivery`, `cancelRequest`, `prize`, `canSpin`, `canCancel` |
| `POST orders/{id}/cancel-request` 🔒 | `{ "reason": "…" }` | the `Order` with `cancelRequest: "requested"`; only while Pending or Confirmed. Staff approve or refuse in the admin panel. |
| `GET rewards` 🔒 | — | `{ spinMinOrder, prizes: [{ id, title, color, category }] }` (prizes still in stock) |
| `POST orders/{id}/spin` 🔒 | — | `{ id, title, color, category }`; the **server** picks the prize by weight and reduces its stock. `409` if already played. |
| `POST auth/register` | adds optional `"referralCode"` | `400` with a message if the code is unknown, expired or used up |

An `Order` has `canSpin` when the order total reaches the Tier 2 minimum and its spin has not been played. A pharmacy that signed up with a referral code gets the code's discount on its **first** order.

### Support

| Method & path | Body | Response |
|---|---|---|
| `GET support` 🔒 | — | `SupportInfo` |
| `POST support/messages` 🔒 | `{ "topic": "Order", "message": "…" }` | `204` (starts a conversation) |
| `GET support/tickets` 🔒 | — | `[{ id, code, subject, status, createdAt, messages: [{ fromSupport, text, at }] }]`, most recently active first |
| `POST support/tickets/{id}/reply` 🔒 | `{ "message": "…" }` | the updated conversation |
| `POST support/chat` 🔒 | `{ "message": "…" }` | live chat: adds the message to the open conversation (or starts one, subject "Live chat") and returns every conversation. Staff replies reach the app through `GET live` within milliseconds. |
| `POST product-requests` 🔒 | `{ "customerName", "phone", "productName", "company", "quantity", "note" }` | `204` |

## Push notifications (FCM)

When an order changes status, or for an offer, send an FCM **data** message to the user's device
tokens:

```json
{
  "message": {
    "token": "<device token>",
    "data": {
      "title": "Order MG-24017",
      "body": "Your order is on the way.",
      "orderId": "o-24017",
      "channel": "orders"
    },
    "android": { "priority": "high" }
  }
}
```

- `channel`: `orders` (high importance) or `offers`.
- `orderId` (optional): tapping the notification opens that order.
- Also add a matching `Notice` so it appears in the in-app notification centre.

While the app is open it also checks `GET orders` every 60 seconds and on every push, and shows a
system notification for any status change, so order updates arrive even before FCM is set up.
