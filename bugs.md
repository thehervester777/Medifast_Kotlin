# Medget — Bug & UI Report

**Tested:** 2 Dec 2026, `http://localhost:8090` (Compose Multiplatform / Wasm build), Chrome desktop
**Account used:** Shifa Pharmacy (`01700000000`)
**How:** Manual click-through of every screen, form edge cases, plus checks of the console, network and the demo backend stored in `localStorage`.

> **Note:** The app was rebuilt and reloaded partway through testing (the `.wasm` file name changed). I re-checked every High-severity bug on the newer build, and they all still happen.

**Not tested:** Login, sign-up and logout (I didn't want to sign you out), phone-sized viewports (the browser window couldn't be resized), and any real server (the app makes no API calls; all data lives in `localStorage`).

---

## Summary

| Severity | Count |
|---|---|
| 🔴 High | 6 |
| 🟠 Medium | 10 |
| 🟡 Low | 11 |
| 🔒 Security (fix before production) | 3 |

---

## 🔴 High

### H1. Express delivery is ignored; the order is saved as Standard
**Steps:** Add any product → Cart → Checkout → select **Express delivery** → slide to place order → open the order.
**Expected:** The order shows Express delivery.
**Actual:** Order Details shows "**Standard delivery** · …", and the stored order has `delivery: "standard"`.
**Reproduced:** Twice (MG-24018 and MG-24019), on both builds.

### H2. The Product Details quantity stepper drifts out of sync with the cart
**Steps:** Open a product → **Add to Cart** (qty 1) → the button changes to **View Cart** → tap **+** twice (stepper shows 3) → View Cart.
**Expected:** The cart has 3, or the stepper is locked or labelled.
**Actual:** The cart still has **1**. The stepper still works but changes nothing.
**Related:** If a product was already added with the **+** button on Home, its Product Details page still says "Add to Cart" with qty 1 and doesn't show that it's in the cart.

### H3. The back arrow on the empty cart does nothing
**Steps:** Empty the cart (or open it while it's empty) → click the **‹** back arrow.
**Actual:** Nothing happens, so users are stuck unless they tap "Start Shopping". The Esc key and the accessibility "click" both work, so the empty-state illustration layer is probably covering the header and catching the click. The back arrow works when the cart has items.
**Reproduced:** Every time (4 separate visits, on both builds).

### H4. Update Profile saves invalid data and silently drops phone changes
**Steps:** Account → My Profile → Update Profile → set Email to `not-an-email` and Phone to `12` → Save Changes.
**Actual:**
- A "Profile updated" toast appears and the invalid email **is saved**.
- The phone change is **silently thrown away** (it stays `01700000000`) even though the field can be edited.
- With Shop Name empty, the only error ("Fill in every required field") sits at the very bottom of the form, off-screen, and no field is highlighted.

**Expected:** Email and phone format checks, plus inline errors like the Request Product form has. If the phone can't be changed, make that field read-only.

### H5. Order status and notification read-state go stale
- After placing an order, **My Orders** and **Order Details** showed **Pending** while the notification ("Order confirmed") and the stored status already said **Confirmed**. It only refreshed after leaving and re-opening the Orders tab.
- Opening a notification marks it read in the data, but after pressing Back the list still shows "**5 new**" and the blue dot, while the Account badge says **4**.

### H6. The delivery charge contradicts the announcement
The announcement bar and notice say "**ডেলিভারি চার্জ প্রযোজ্য**" (delivery charge applies), but the cart and checkout always show **Delivery charge: Free**, including for Express. Every stored order has `deliveryCharge: 0`.

---

## 🟠 Medium

### M1. The company directory and Brand filter only know 4 companies
- Search → **Companies**, then search `square` or `aci`: "No companies match", even though Square Toiletries and ACI Limited products exist (the Products tab finds them).
- The Brand filter chips only offer Ambee, Sun Pharma, Biopharma and OSL Pharma. Users can't filter by Gk pharma, Pharmik, Incepta, Opsonin, ACI, Popular, Square, Medisure or SMC.
- **Top Brands → View all** shows the same 4 companies as the Home row.

### M2. The banner advertises a product that doesn't exist
The "MEGA BIG SELL OFFER" banner shows **Fexo 120**, but searching `fexo` returns nothing. **Shop offer** opens the general Medicine list (11 products, including 56%-off items, while the banner says "UP TO 14%").

### M3. The banner carousel never moves, and a swipe acts as a tap
The banner shows 3 page dots but stayed on the first slide for the whole session. A mouse drag across it opened the offer page instead of changing slides.

### M4. Item counts and number formats are inconsistent
| Place | Same order shows |
|---|---|
| Cart header | "1 item" (product lines) |
| Order placed / My Orders | "2 items" (units) |
| Notification | "1 item(s) (৳3250)" |

MG-24016 is "3 items" in its notification but "15 items" on its order card. Notifications also drop the thousands separator (`৳3250` vs `৳3,250`).

### M5. The floating cart button covers other UI
- It covers the right end of the **Show results** button in the Filters sheet.
- It sits on top of the "Can't find your product? / Request Product" banner on company and category pages.

### M6. The browser Back button and refresh lose your place
The URL is always `/`, so the browser **Back** button reloads the whole app (splash screen) and **refresh** always lands on Home. Esc already works as in-app back, which is good.

### M7. Live chat problems
- The support greeting ("Hi! How can we help you today?…") **disappears** after you send your first message.
- No reply ever arrives, and messages aren't stored (they're gone after a reload).
- The header says "replies appear instantly" while the body says "usually within minutes".

### M8. Request Product shows success but stores nothing
"Request sent" appears, but the request isn't saved in the demo backend and no network request is made.

### M9. Prescription medicine can be ordered without a prescription
Stonil 325mg says "Prescription medicine. Dispense as directed by a registered physician.", but checkout has no prescription upload or verification step.

### M10. "Change" address in checkout permanently edits the profile
**Change** opens the full **Update Profile** screen, so changing the address for one order overwrites the saved shop address. After saving, you land back on the Cart instead of the Review sheet.

---

## 🟡 Low

1. **Discount rounding overstates savings.** Stonil shows "10% OFF / Save 10%", but the real discount is 9.7% (৳175 off ৳1,800). Oral Contraceptive Pill: 12.5% is shown as 13%.
2. **Errors hidden under sticky buttons.** On Request Product, "Enter the product name" renders under the Submit bar. On Update Profile, the error is at the bottom of a long form.
3. **Back-stack oddities.** Back from the Cart (opened via View Cart on Product Details) skips Product Details and goes to Home. Back from My Orders right after placing an order lands on the empty Cart.
4. **Weak password rule.** The minimum is 4 characters, while the screen says "Choose a strong password".
5. **Quantity limit is silent.** Quantity stops at 99, but the **+** button stays enabled with no message.
6. **Dismissed announcement returns.** It comes back after every reload.
7. **Placeholder content left in.** `support@example.com`, "Office address, Dhaka", and the Facebook button opens generic facebook.com. The Account menu promises "visiting hours" that aren't on the Contact page. The "MediFast support/team" branding appears inside the Medget app.
8. **Wrong placeholder on the Companies tab.** It still says "Search products…".
9. **Home sometimes opens mid-page.** After a reload it occasionally starts scrolled to the Injectables section. I saw this twice but couldn't reproduce it later.
10. **Accessibility gaps.**
    - Icon-only buttons (back, cart, trash, +/−) have no labels for screen readers.
    - The hidden bottom-nav buttons stay in the accessibility tree on full-screen pages.
    - Radio options aren't exposed as radio buttons.
11. **Out-of-stock badge inconsistency.** The detail page still shows a bright red "14% OFF" badge, while the list card greys it out.

---

## 🔒 Security / demo backend (fix before production)

1. **Any one-time code works.** The verification screen says "Demo data: any 6-digit code works", so anyone who knows a phone number could reset that account's password.
2. **Plain-text data in `localStorage`.** `demo_backend_v1` holds **all accounts**, including another user (`01919795774`), with **plain-text passwords**, orders and notifications, readable by anyone using the same browser.
3. **Confusing link.** "Forgot current password?" leads to a screen with **"Back to Login"** while you're logged in.

---

## 🎨 Suggested UI changes

**Checkout and cart**
- Show the price on each delivery option (e.g. *Standard — Free*, *Express — ৳60*) and make the announcement match.
- When a product is already in the cart, show **"In cart: 2"** on Product Details and bind the stepper to the cart (or label the button **Update cart**).
- Add an **Undo** snackbar when an item is removed with the trash icon (removal is currently instant with no confirmation).
- Offer a one-off delivery address (or saved addresses) instead of editing the profile.
- Add a **prescription upload** step when the cart contains Rx items.
- After placing an order, make Back go to Home (clear Cart from the back stack).

**Browsing and search**
- In the Filters sheet, change **Show results** to a live count like **"Show 12 results"**, and hide the floating cart button while a sheet is open.
- Add bottom padding to lists so the cart button never covers content.
- Use real company logos instead of letter avatars, and list **all** manufacturers.
- Show a product count on each Categories tile.
- Out-of-stock items: replace the disabled button with **"Notify me when available"**.
- Make the banner auto-advance, or remove the dots, and point the CTA at an offer-specific list.

**Forms**
- Show the error **under the field** with a red border, scroll to the first error, and keep messages out from under sticky buttons.
- Add a search box to the Area picker (the Dhaka district list is long).

**Orders and support**
- Add a **Cancel order** button while an order is Pending, and show delivery type and delivery charge in Order Details.
- Live chat: keep the greeting, add an "We'll reply within X min" state, and show a typing indicator when an agent replies.

**General**
- Use real routes (`/product/stonil`, `/cart`, `/orders`) so refresh, the Back button and shared links work.
- Use one word for counts everywhere ("items" = lines, "units" = quantity) and one number format (consider Bangladeshi grouping like ৳1,60,875).
- Add accessibility labels to every icon button.

---

## ✅ What worked well
- Search is case-insensitive and trims spaces.
- Sorting, the category filter, the price slider and the "No products match" empty state all work.
- Out-of-stock products can't be added to the cart.
- Request Product validation is good: it trims input, checks phone length and highlights fields.
- Change Password correctly rejects a wrong current password, mismatched passwords and short passwords.
- Division → District → Area dropdowns reset correctly when a parent changes.
- Cart math (subtotal, discount, total) was correct in every case I checked, and quantity is capped at 99.
- The Esc key works as in-app back, and there were no console errors.

---

## Test data left in the app
- Orders **MG-24018** (Stonil ×2, Buy on credit) and **MG-24019** (Moov ×1, COD) on the Shifa Pharmacy account.
- One "QA Test Product - please ignore" request (not actually stored) and one chat message (memory only).
- The profile was restored to its original values (email `demo@example.com`), and the password was not changed.
