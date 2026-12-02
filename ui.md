# MediFast UI specification

The visual design of the MediFast app: tokens, components and screens, with sizes. Every
value here is taken from the code (`lib/`), so it matches what the app draws. All sizes are
logical pixels (dp). The design frame is **390 × 844**.

**Not covered:** navigation. That means the floating glass tab bar, the More drawer, back
buttons and screen headers, route transitions and addresses. Those are specified separately.

Where a value lives: tokens in `lib/theme/`, motion in `lib/motion/motion.dart`, shared
components in `lib/widgets/`, one file per screen in `lib/screens/`.

---

## 1. Foundations

### 1.1 Frame and layout

| Item | Value |
|---|---|
| Design frame | 390 × 844 |
| Narrowest supported width | 360 (every screen is laid out at 360 × 740 in tests) |
| Web / desktop | The app sits in a 390 × min(844, window − 48) phone frame, corner radius 44, drop shadow `0 40 80 −30 rgba(16,32,96,.45)`, on `#E4E9F4`. Under 600 wide it fills the screen. |
| Text scaling | Follows the system, clamped to **1.15×** |
| Page side margin | **16** (sign-in and account-creation pages: 20) |
| Top inset | `max(safe top, 24) + 8` (the web frame reserves 44, so 52) |
| Bottom inset | `max(safe bottom, 12) + 8` |
| Vertical rhythm | 2 · 4 · 6 · 8 · 10 · 12 · 14 · 16 · 18 · 20 · 24 · 32 |
| Stacked blocks | 14 on form and detail pages, 24 between Home sections, 12 between a section header and its content |
| Two-column grid | 12 gap, rows share the tallest card's height. At 390 each card is **173** wide. |
| Background | Canvas `#F3F5FA` with a **page glow** behind the top of each page |

**Page glow** (soft light behind the top of a screen): a red glow at the top left,
`rgba(255,77,100,.10)`, and a blue glow at the top right, `rgba(64,110,255,.24)`. Height is
430 by default; Home shrinks it 430 → 300 as the page scrolls, Product Details 360, Profile
470, sign-in pages 300.

### 1.2 Colour

| Token | Hex | Use |
|---|---|---|
| `ink` | `#0A1033` | Headings, body, toast fill |
| `inkSoft` | `#2C3557` | Labels, secondary copy |
| `slate` | `#5B6483` | Captions, placeholders, MRP |
| `blue` (Action Blue) | `#1F4FE0` | Actions, focus, links on white |
| `blueDeep` | `#1A3FCC` | Link text on white, stepper minus |
| `blueTint` | `#EAF0FF` | Tonal fills, icon tiles |
| `bluePeri` | `#8AA6FF` | Ring accent, Undo, empty-state icon |
| `navy` | `#0F2A94` | "Medi" in the wordmark |
| `red` (Offer Red) | `#E0243B` | Discounts, counters |
| `redDeep` | `#C81C34` | Red text on light, errors |
| `redTint` | `#FFE7EB` | Savings chips, out of stock |
| `redSoft` / `redBorder` | `#FFEEF1` / `#F6C9D0` | Soft red fill / danger border |
| `pink` | `#FF9AA6` | "Fast" on blue |
| `canvas` | `#F3F5FA` | App background |
| `track` | `#EEF1F7` | Segmented tracks, progress tracks |
| `white` | `#FFFFFF` | Cards |
| `divider` | `rgba(10,16,51,.07)` | Hairlines |
| `glassFill` | `rgba(255,255,255,.72)` | Frosted surfaces |
| `glassBorder` | `rgba(255,255,255,.95)` | 1 px rim on glass and fields |

Blue acts, red signals an offer. Red text on a light surface is always `redDeep`.
Other one-off tones: muted badge and sold-out button `#E9ECF4`; option and payment card border
`#E3E8F4`; outline button border `#C9D6FB`; quantity chip border `#D3DFFB`.

### 1.3 Gradients

| Name | Definition | Use |
|---|---|---|
| `primary` | 180° `#3864F8 → #1D47D9` | Primary buttons, add and plus buttons |
| `offer` | 180° `#E3233D → #C81A31` | Discount badges, counters |
| `deep` | 135° `#3266FF 0% · #1F4FE0 46% · #1436B4 100%` | Banners and order panels |
| `splash` | 165° `#3D6FFF · #2353EA 38% · #1638B8 72% · #0C1E7E` | Splash |
| `studio` | radial 95% × 80% at 50% 28%: `#FFFFFF → #F1F4FA 60% → #E4E9F4` | Tile behind every product |

### 1.4 Shadows

| Token | CSS | Use |
|---|---|---|
| `card` | `0 1 2 rgba(10,16,51,.04), 0 16 32 −20 rgba(16,32,96,.34)` | White cards |
| `raised` | `0 1 2 .04, 0 16 32 −18 rgba(16,32,96,.38)` | Home search bar |
| `glass` | `0 8 22 −12 rgba(16,32,96,.30)` | Frosted controls |
| `primary` | `0 12 24 −10 rgba(31,79,224,.65)` | Primary button |
| `fab` | `0 8 16 −6 rgba(31,79,224,.60)` | Round blue buttons |
| `deep` | `0 26 44 −24 rgba(31,79,224,.80)` | Deep blue banners and panels |
| `offer` | `0 6 12 −6 rgba(200,20,40,.60)` | Red badges |
| `danger` | `0 8 22 −14 rgba(200,28,52,.35)` | Danger button |
| `segment` | `0 8 18 −10 rgba(16,32,96,.45)` | Selected segment |
| `focus` | `0 0 0 4 rgba(31,79,224,.14)` + soft drop | Focused field |
| `field` | `0 1 2 .04, 0 14 28 −18 rgba(16,32,96,.35)` | Resting field |
| `fieldError` | `0 0 0 4 rgba(200,28,52,.12)` | Invalid field |

Shadows are drawn outside the box only, so they never darken a translucent surface.

### 1.5 Corner radius

| Radius | Use |
|---|---|
| 12 | Icon tiles |
| 14–16 | Larger icon tiles, option rows, OTP boxes |
| 18 | Fields, studio tiles |
| 20 | Notification cards, chips, small capsules |
| 24 | Cards (product, cart, order, info) |
| 28 | Panels, banners, bottom action bars (top corners) |
| 30 / 32 | Option sheet (top) / glass sheet (top), product hero |
| Capsule | `height ÷ 2` on every button and pill |

### 1.6 Typography

Three bundled families: **Sora** for titles, prices and numerals; **Manrope** for interface
and body; **Hind Siliguri** for Bangla (and the ৳ sign). Letter-spacing is in em, line height
in px. Taka are printed `৳1,625`; a negative amount uses a true minus `−৳573`.

| Style | Spec |
|---|---|
| Screen title | Sora 700 · 26/32 · −.03 |
| Large page title (My Cart, Categories) | Sora 700 · 30/36 · −.03 |
| Auth heading | Sora 700 · 28/34 · −.03 |
| Sheet title | Sora 700 · 22/28 · −.02 |
| Section header | Sora 700 · 19 · −.02 |
| Product name (details) | Sora 700 · 21/28 · −.02 |
| Price | Sora 700 · 18/24 · −.02 (details page 32/38 · −.03; cart total 24/30 · −.03) |
| Card title | Manrope 800 · 15/20 · −.01 |
| Button label | Manrope 800 · 16/20 (14–15 on small buttons) |
| Body | Manrope 500 · 15/22, slate |
| Field label | Manrope 800 · 13/18, inkSoft |
| Caption | Manrope 600 · 12/16, slate |
| Struck MRP | Manrope 600 · 12, slate, line-through (15 on the details page) |
| Overline | Manrope 800 · 11 · .14em, slate (banner copy .16em) |
| Bangla notice | Hind Siliguri 500 · 14/20 |

Input text is Manrope 16, placeholder slate. Quantity digits are Sora (15 in steppers, 26 in
the quantity sheet, 24 in OTP boxes).

### 1.7 Icons

One stroke icon set (24 × 24 view box), stroke 2 by default (range 1.8–2.8). Sizes: 13–15 in
chips and pills, 16 inline, 18 in links, **20 in buttons and fields**, 22 in search and header
buttons, 26 in sheet tiles, 30 on the sent tick, 34 in empty states. Icon tiles are 40 (rows,
fields), 44 (round buttons, stock card), 36 (summary rows), 48 (maker card), radius 12–16.

### 1.8 Glass surface

White at .72 with a 1 px rim at .95 and the `glass` shadow. A **live backdrop blur** (σ 18,
saturate 180%) is used only where content moves behind: toasts, the bottom action bars
(σ 22), the option sheet (σ 24). Everywhere else glass is a plain translucent fill, which
looks the same and costs nothing per frame.

### 1.9 Motion

| Curve | Value | Use |
|---|---|---|
| `out` | cubic-bezier(.2, .8, .2, 1) | Every entrance |
| `spring` | cubic-bezier(.2, .9, .3, 1.25) | Pops, add → stepper, toasts |
| `inOut` / `ease` | (.42, 0, .58, 1) / (.25, .1, .25, 1) | Segmented switches (ease), secondary transitions |

Entrances play once. The design's timings are scaled for phones: durations × **0.62**,
stagger delays × **0.55**.

| Entrance | Motion | Design duration |
|---|---|---|
| rise | fade, up 18 → 0 | 0.8 s |
| up | fade, up 40 → 0 (sheets, bars) | 0.9 s |
| fade | opacity only | 0.7 s |
| zoom | fade, scale .94 → 1 (banners, hero art) | 0.9 s |
| slide | fade, from −24 | 0.8 s |
| pop | scale .4 → 1.12 → 1, spring (badges, ticks) | 0.5 s |
| stretch | scaleX .3 → 1, spring (add → stepper) | 0.35 s |

Product cards on a shelf rise 0.06 s after one another. **Press feedback:** a control scales
to .96 (cards .98, round buttons .9, stepper buttons .86) in 110 ms, then springs back over
420 ms. **State changes:** fields 220 ms, pickers and chips 200–250 ms, quantity count roll
220 ms, inline messages 260 ms. **Loops:** floating art (period 5, ±7), light sweeps on
buttons and banners (5–7 s), spinning brand rings (9 s and up), status dot blink 1.6 s, order
step pulse 2 s. **Reduced motion:** every screen rests on its finished frame.

### 1.10 Accessibility

- Every control has a **44 × 44 touch target** at least (a 40 px button sits in a 44 px slot).
- A control is announced once, with a label that says what it does ("View all Top Brands",
  not "View all"). Counts read as words: "Cart, 1 item".
- Out of stock never relies on colour alone: it has an icon and the words "Out of stock".
- Errors say what to do, in text beside the field, not only in a red border.
- The slide to place an order has a tap action for screen readers that asks "Place this order?"
  first.

---

## 2. Components

### 2.1 Buttons and links

| Component | Size and style |
|---|---|
| **Primary button** | Height **56**, full width, capsule, gradient `primary`, shadow `primary`, 1 px top highlight (white .28), side padding 22, label 16/800 white, leading icon 20 and trailing arrow 20 (gap 10). Optional light sweep every 5 s. |
| **Outline button** | Height 56, white, 1.5 px `#C9D6FB` border, label 16/800 `blueDeep`, back-arrow icon 20 |
| **Glass button** | Height 48 (52 in sheets), glass, side padding 22, label 14/800 (15 in sheets) |
| **Danger button** | Height 48 (52 in sheets), glass with `redBorder` border and `danger` shadow, label 14/800 `redDeep`, icon 20 |
| **Text link** | Height 44, label 14/800 `blueDeep`, optional icon 18 |
| **View all link** | Height 44, label 13/800 `blue`, chevron 16 |
| **Add button** | **40** circle in a 44 slot, gradient `primary`, shadow `fab`, plus icon 20 stroke 2.4, press .9 |
| **Quantity stepper** | Glass pill, height 40; 32 circle buttons inside 40 × 40 slots (44 target); minus on `blueTint` with `blueDeep` icon 16, plus on `primary`; count in Sora 15, min width 22 (30 when tappable); at the stock limit the plus fades to 40% and says why |
| **Product-page stepper** | 128 × 56 glass, same buttons |
| **Add to cart control** | "+" morphs into the stepper in 350 ms, stretching from the right (spring); a typed quantity opens the quantity sheet |
| **Round glass button** | 44 circle, glass, icon 22 stroke 1.8, optional badge |
| **Segmented switch** | Glass track height 52, padding 4, pills 44 (radius 22), 4 gap; selected pill is white with `segment` shadow and 14/800 text; idle is slate 14/700; icon 18 |
| **Slide to confirm** | Height **64**, thumb 56, inset 4; confirms at 85% travel; also confirms through a screen reader's tap after a "Place this order?" sheet |

Buttons never shrink below their label: a label is one line with an ellipsis. Disabled
controls fade rather than disappear.

### 2.2 Fields

| Component | Spec |
|---|---|
| **Field label** | 13/800 inkSoft, 6 above the box. Required: red `*`. Optional: grey "(Optional)" 13. |
| **Text field** | Box **56** high, white, radius 18, 1.5 px border (`glassBorder`), shadow `field`. Icon tile 40 × 40 (radius 12, `blueTint`, icon 20 blue) at the left, padding 8 / 6, gap 10. Text 16 ink, hint 16 slate. |
| **Focused** | Border `blue`, ring `focus` (4 px at .14) |
| **Invalid** | Border `redDeep`, ring `fieldError` |
| **Text area** | Same box taller (Contact 112, address 104, request note 96), padding 8, icon tile at the top, text 16/22 |
| **Password** | Eye toggle in a 44 × 44 target, icon 20 slate |
| **Picker field** | Same 56 box, value 16/700 (placeholder 16/600 slate), chevron 20. Disabled until the field above it is set: fill white .5, border `rgba(10,16,51,.07)`. |
| **Inline message** | Icon 16 + text 13/700, lh 18, `redDeep` (success: `blueDeep`); the slot opens and closes in 260 ms |
| **OTP boxes** | Six boxes, height **60**, gap 8, radius 16, 1.5 px border (blue active, white filled, faint idle), digit Sora 24, 2 px blue caret |
| **Search field** | Height 56, radius 28, white; on the Search screen 1.5 px blue border; text 16; clear button 40 × 44 with a 26 disc and icon 14; go arrow 44 circle |

### 2.3 Badges, chips and pills

| Component | Spec |
|---|---|
| **Offer badge** | Height 22, radius 11, side padding 8, gradient `offer`, shadow `offer`, 11/800 white. Text `−9%` with a true minus. |
| **Out-of-stock chip** | Glass, height 26, radius 13, ban icon 13 + "Out of stock" 11/800 `redDeep` |
| **Out-of-stock pill (rows)** | Height 32, `redTint`, radius 16, icon 14, 12/800 `redDeep` |
| **Save chip** | `redTint`, tag icon + "Save ৳175" 12–13/800 `redDeep`; height 28 (cart) or 32 (product page), radius 14 / 16 |
| **Muted badge** | Height 22, `#E9ECF4`, 11/800 slate (out-of-stock discount) |
| **Count badge** | Gradient `offer`, 2 px white ring, 18 (10/800) or 20 (11/800, header, ring `#F6F8FC`) |
| **Unread dot** | 8 px `red` with a 2 px white ring |
| **Status pill** | Height 28, white, radius 14, shadow `0 8 18 −10 rgba(6,18,80,.6)`, 12/800. "Processing" has an 8 px dot blinking every 1.6 s; Delivered a tick; Cancelled a cross (`redDeep`). |
| **Filter chip** | Padding 14 × 11, radius 20, 13/800; selected is `blue` with white text, idle inkSoft on white |
| **Sort & filter button** | Glass, height 40, radius 20, icon 18, label 13/800 `blueDeep`, count bubble 20 high (`blue`, radius 10, 11/800 white) |
| **Count chip** | "3 items": height 24, radius 12, `blueTint`, 12/800 `blueDeep` |

### 2.4 Product art

Product art stands on a mirror: a **20 px** flipped reflection at 16% fading to nothing (30 px
at 14% on the details page). The art sits on a **studio tile** (gradient `studio`, radius 18).
Out of stock: art and reflection are grey at half opacity.

### 2.5 Cards

**Product card (grid)** · white, radius 24, padding 8, shadow `card`.
- Studio tile **132** high. Offer badge at top 8 / left 8. Add control at bottom 6 / right 6.
- Text block, padding 6 / 10 / 6 / 4: company line (verified rosette 14 + 12 slate), name
  (card title), 6 gap, price row (Sora 18 + MRP 12 struck, 8 gap).
- Out of stock: muted art, chip centred 10 from the bottom, price in slate.

**Product row (lists, results)** · white, radius 24, padding 10.
- Studio tile **104 × 104**, 12 gap; art 76 high (70 for shorter packs).
- Right column (padding top 4): company line, name, price in Sora 18/22 with the struck MRP
  (12/16) under it. The add control sits bottom right and overhangs the corner by 4.

**Cart line** · white, radius 24, padding 10. Thumbnail 92 × 92 (art 70), 12 gap. Name and
company, the stepper, the line total in Sora 17/22 over the struck MRP. A trash button (34
inside a 44 target) sits at the top right.

**Cart summary** · glass, radius 24, padding 16 / 14 / 16 / 10. Savings chip, then rows
(14 text, 30 high): Subtotal (MRP) 14/700, Discount and Order discount 14/800 red, Delivery
charge ("Free" or `৳60`). A nudge ("Add ৳250 more to get 4% off") is a `blueTint` row,
radius 14, padding 12 × 8, sparkle icon 16, text 13/800 `blueDeep`.

**Total panel (cart)** · 76 high, gradient `deep`, shadow `deep`, a halo circle (180) at the
top right. "TOTAL" 11/800 .16em white, amount Sora 24/30 white; the Checkout button is a white
capsule (56) with a 40 px blue arrow disc, label 16/800 `blueDeep`.

**Order card, active (My Orders)** · gradient `deep`, radius 28, padding 18, shadow `deep`.
"ACTIVE ORDER" overline 11/800 .16em white and the status pill; date in Sora 22/28 white, the
order number 13/800 white, "Deliver to …" 13 white; TOTAL 11/800 with the amount in Sora
22/28; the tracker; thumbnails (44, overlapping 12) and a 36 px chevron disc.

**Order card, past (My Orders)** · white, radius 24, padding 14 / 14 / 14 / 12. Thumbnails 52
(art 40, overlap 16); status chip 24 high, radius 12; **order number 13/800**; "Placed 30 Nov ·
3 items" 13 slate, **allowed to wrap onto a second line** (it shares the row with the
thumbnails and the total, so it must never be cut with "…"); total Sora 17/22; a hairline; the
product names 13 inkSoft; a Reorder button 44 high (`blueTint`, radius 22).

**Notification card** · radius 20, padding 14. Icon tile 40 (radius 12) tinted by kind; title
15/800 (lh 20), time 12 slate, body 13/500 inkSoft (lh 19; Bangla 14/21). Unread: white,
shadow `card`, 8 px blue dot with a 3 px `rgba(31,79,224,.16)` ring. Read: white at .5 with a
`rgba(255,255,255,.9)` border. Group header: an overline, an "N new" chip (22 high, radius 11,
11.5/800 `blueDeep`) and "Mark all as read" 13/800 `blueDeep`.

**Info row** · icon tile 40 (radius 12), a caption, the value 15/700 (lh 20), 12 padding.
Contact rows use a 44 tile and a small-caps label.

### 2.6 Banners and strips

**Offer carousel** · height **206**, radius 28, gradient `deep`, shadow `deep`.
- Decoration: ring 272 (fill .10, rim .20) at right −70 / top −90; ring 232 (.07 / .14) at
  right 30 / bottom −130; a light sweep (band 70, every 6 s from 1.6 s).
- Copy at left 22 / top 20: badge 22 high (radius 11, side 9, red, 10.5/800 .08em white);
  12 below, "UP TO" or "FLAT" 11/800 .16em white; the percentage in **Sora 50/54 −.04** white
  with "OFF" in Sora 20/600; 10 below, the **Shop offer** capsule (height 40, white, radius 20,
  label 14/800 `blueDeep`, a 30 px `blueTint` arrow disc).
- Art 146 high (131 wide) at right 20 / top 22, floating; a navy oval shadow 140 × 22 under it.
- Progress dots at left 22 / bottom 16: 6 × 4 idle, **26 × 4** active, radius 2, gap 6.
- Advances every 5 s (first after 1 s); swipe to change. The art shown is always the product
  the percentage belongs to.

**Request-product banner** · height 132, radius 28, `deep`. Ring 222 at right −50 / top −70;
title Sora 19/24 white (max width 170) and a white "Request Product" pill (40 high, radius 20,
14/800 `blueDeep`, arrow 18); mystery box art 90 × 100 at right 18 / top 16.

**Announcement ticker** · glass, height 40, radius 20, left padding 6: a 28 px `redTint` disc
with a megaphone 16, 10 gap, the scrolling Bangla notice (14/20), 10 gap, a dismiss button 44 × 38.
Dismissing collapses the ticker and its 12 gap in 420 ms.

**Top Brands badge** · 76 wide: a 64 px ring (conic `blue → bluePeri → red → blue`, slowly
spinning), a 60 white disc, a 54 `blueTint` disc with the initial in Sora 21; 8 below, the
name 12/700 inkSoft (lh 16), one line.

### 2.7 Order tracker

Five steps (Placed → Confirmed → Packed → Shipped → Delivered) on a deep blue panel. Step
column **58** wide; dot **30** (icon 15): reached = white with a blue icon, upcoming = white .14
fill with a 1.5 px .45 rim; line **3 px** (white .28 track, white fill) between dots, inset 29;
labels 11 (800 when reached, 600 otherwise) white, 6 below the dot. The current step pulses
(a white ring swelling to 10 px and fading, every 2 s).

### 2.8 Sheets

| Sheet | Spec |
|---|---|
| **Glass sheet** (checkout review, quantity, confirmations, sort & filter) | `canvas` fill, top radius **32**, shadow `0 −18 40 −24 rgba(6,21,106,.55)`, padding 20 / 10 / 20 / bottom + 8, grab handle 40 × 5 (radius 3) with 18 under it, scrim `rgba(10,16,51,.40)`. It rises above the keyboard. |
| **Confirmation sheet** (log out, cancel order, discard changes, place order) | A 56 × 56 `redTint` tile (radius 18, icon 26), 14, a Sora 22/28 title centred, 6, body 14/500 slate (lh 20) centred, 20, then a 52 px danger or primary button, 10, and a 52 px glass button ("Keep order", "Keep editing", "Stay signed in", "Not yet") |
| **Option sheet** (division, district, area) | Frosted white .95 with blur 24, top radius 30, max height `min(612, screen − top − 24)`, padding 14 / 10 / 14 / bottom + 6, handle 40 × 5, title Sora 19/26 with a 13 slate subtitle and a 44 close button; rows min **52** high, radius 16, gap 2, text 16 (selected: `blueTint`, 800 `blueDeep`, tick 20); the current choice is scrolled to the middle. Scrim `rgba(10,16,51,.38)`; opens in 450 ms, closes in 260 ms. |
| **Quantity sheet** | Title "Quantity" (Sora 22/28), the product name 14 slate; a glass input **60** high, radius 30, Sora 26 digits (red when above the stock), hint "Up to 85"; an inline message "Only 85 units available. This will be set to 85."; chips +10, +25, +50 and "Max · 85" (padding 16 × 11, radius 20, `blueTint` with a `#D3DFFB` rim, 14/800 `blueDeep`, gap 8); a primary button "Set quantity to N" |
| **Checkout review** | Max height 88% of the screen. Title Sora 22/28; an items card (white, radius 24, padding 16 / 12 / 16 / 8, rows 34 high, 14 text, "+ N more" 30 high); overlines DELIVER TO, DELIVERY, PAYMENT; an address card (glass, radius 24, padding 14 / 12 / 6 / 12, tile 40, address 15/800, area 13 slate, a "Change" link); a delivery card (white, 1.5 px `#E3E8F4` rim, radius 24, min 60, tile 36); payment options (radius 24, min 60, 1.5 px rim, selected = `blue` rim on `blueTint`, radio 22; a method still to come is `#F7F8FC` with a "Coming soon" tag); the itemised bill; the slide to confirm (64) |

**Bottom action bar** (forms, product page) · frosted white at .84, blur σ 22, top radius 28,
top rim `glassBorder`, shadow `0 −14 34 −20 rgba(16,32,96,.45)`, padding 16 / 14 / 16 / bottom +
8. Actions sit side by side, 56 high, 12 apart; they cross-fade when their number changes.

### 2.9 Toasts

Centred, 16 from each side, floating above the bottom bars (never over a page title). Text is
always plain (no underline). Only one is on screen at a time.

| Toast | Spec |
|---|---|
| **Glass toast** (confirmations, limits) | Glass at .92, radius 24, padding 8 / 8 / 16 / 8; a 32 `blueTint` disc with a 16 icon, 10 gap, text 14/700 ink (lh 20); rises in 0.5 s; stays 2.4 s |
| **Ink toast** ("Profile updated") | Ink fill, height 44, radius 22, padding 12 / 18; a 24 `primary` disc with a tick 14; text 14/800 white; shadow `0 16 30 −14 rgba(10,16,51,.6)`; 12 px rise with scale .96 → 1 in 0.4 s; stays 2.4 s |
| **Undo toast** ("Removed Moov from your cart") | Ink fill, min height 48, radius 24, padding left 18 / right 4; text 14/700 white; an **Undo** button 40 high, 14/800 `bluePeri`; stays 5 s; the only toast that takes taps |

---

## 3. Screens

Layouts at 390 wide. "Gap" is the space between blocks.

### 3.1 Splash
Gradient `splash`. A 7-second brand moment: the logo tile (150 × 150, radius 42, mark 108 × 105)
drops in, squashes and bounces; rings (264, 2 px rim) and dust burst from each landing; the
wordmark (Sora 800 · 50/56 · −.025) rises letter by letter; the tagline follows (Manrope 700 ·
16). Tapping anywhere skips ahead.

### 3.2 Log in
A deep blue header 330 high (rings 302, floating Stonil box 115 × 128, capsule art 105 × 118, a
bottle 52 × 92, the logo bar 58 high). The form, padding 20 / 28: "Welcome back" (Sora 28/34),
15/500 slate subtitle, two fields (gap 14), "Forgot password?" link, Log in button 56 (arrow
trailing), "New to MediFast?" link. A frosted **help pill** (46 high, headset 18, 13/700
inkSoft) rests at the bottom and scrolls with the page.

### 3.3 Create account
Three steps under one deep blue header (gradient `deep`, **276** high; rings and a light sweep
every 7 s). In the header: the title "Create Account" (Sora 18/24 white, centred), then at 112 from
the top "STEP 1 OF 3" (11/800 .14em white), three **progress bars** (6 high, radius 3, 8 apart;
filled up to the current step, each fills over 0.9 s) and the step's icon tile (48, radius 16)
with its title. Below, the form, padding 20 / 28 / 20: steps slide in from the side they come
from (420 ms); fields 56 with gap 14 (Shop Name, Email, Phone Number; Location and Address with an
optional Referral Code; Password and Confirm Password). The action bar holds **Previous**
(outline, from step 2) and **Next** (primary; "Register" on the last step), 56 high, 12 apart.

### 3.4 Forgot password · Verify · Set new password
Page glow plus a soft blue radial glow behind the hero (480 high, `rgba(64,110,255,.18)`).
Content padding 20 / top + 40 / 20. A **236** high hero area holds a **112** halo badge (rings
212 and 164); 16 below, a centred title Sora 28/34 and a 15/500 slate subtitle (max width
about 270–280); one field and one primary button on forgot password; six OTP boxes (60 high)
and a 30 s resend countdown on verify; two password fields on reset. Success swaps the form
for a "sent" card (see 3.20).

### 3.5 Home
Padding 16 / top inset / 16. In order:

| Block | Spec |
|---|---|
| Header | 44 high: logo mark 36 × 35 + wordmark (Sora 800 · 21, skewed −8°, "Medi" `navy`, "Fast" `red`), 8 gap; bell and cart, 44 glass circles 10 apart. The bell shows an unread dot (8 px); the cart a count badge. |
| Ticker | 40 high + 12 gap (see 2.6) |
| Search bar | 56 high, radius 28, white, shadow `raised`, padding 18 / 6; search icon 22 blue, 12 gap, "Search products..." 15/500 slate; a 44 circle `primary` button with a building icon 20 (browse companies) |
| gap 16 | |
| Offer carousel | 206 high (see 2.6) |
| gap 24 | |
| Top Brands | Section header 28 high (Sora 19), 12, then a row of 76-wide badges |
| gap 24 | |
| Medicine, Injectables | Section header with "View all", 12, a two-column grid of product cards (gap 12) |

As the page scrolls the search bar slides up and pins; the page glow shrinks 430 → 300.

### 3.6 Categories
Page title Sora 30/36 with a 44 glass search button, 20 gap. A **Medicine hero** (184 high,
radius 28, gradient `deep`, shadow `deep`, rings 252 and 242, a light sweep every 7 s; a 34
white-tint arrow disc at top left, the name in Sora 30/34 white at the bottom left, art 142 ×
160 floating at the right); 12; a row with the **Injectables** tile (248 high, art 150, label
16/800) beside two **corner tiles** (Hygiene, Contraceptives: 118 high, a 34 glass arrow chip at
top left, small floating art at top right) stacked 12 apart; 12; the **Medical Device** tile (124
high, art 95 × 100 at the right). The four tiles are white cards (radius **24**, shadow `card`)
lit by a tinted radial glow from the upper right (`#DCE6FF`, `#E3EAFF`, `#FFE3E8`, `#DFE8FF`);
their arrow chip is glass with a blue ↗ (16). Entrances zoom in, staggered about .06 s apart.

### 3.7 Search and results
- **Search:** the field (56, radius 28, 1.5 px blue border) flies in from the Home bar; below
  it the Products | Companies switch (52 high). Idle shows recent searches and a floating
  magnifier; in Companies mode, an "ALL COMPANIES" list (glass card, radius 24, rows 60 high:
  tile 44 radius 14 `blueTint` with a building icon 21, name 14/700, "N products" 12 slate,
  chevron 18). Typing shows **suggestions**: a glass card (radius 24) with a "Search for
  “moov”" row (52 high, 32 gradient disc), then rows 60 high (thumbnail 44 radius 14 with a 2 px
  white rim, name 14/700 with the typed letters in blue 800, company 12 slate, price Sora 14).
- **Results:** the editable field, the switch, a count line (14/700 slate, the number in ink 800)
  with the Sort & filter button (40), rows (product rows, 12 apart) sliding in 0.08 s apart,
  and the request-product banner (132) at the end. Empty: a glass card (radius 24, padding
  20 / 22 / 20 / 18) with a medkit icon 34 `bluePeri`, "No products found" Sora 18/24, a
  14/500 slate line.

### 3.8 Product lists
Category, brand, Good Discount, New Products and the offers list ("Mega Big Sale"): a title and
a caption (13/600 slate), the Sort & filter button, product rows 12 apart, the request-product
banner. **Sort & filter sheet** (glass sheet, max height 82% of the screen): title Sora 22/28 and,
once anything is changed, a **Reset** text link; overlines SORT BY, CATEGORY, COMPANY and PRICE
(12 apart), each followed by chips (8 gap, wrapping; see 2.3); the price is a range slider
(track 5, thumb radius 11, `blue` active / `track` inactive) with the range in 13/800 `blueDeep`;
14 above a primary button that reads "Show 4 results" (or "No products match"). Out-of-stock
products are last in every sort.

### 3.9 Product details
Page glow 360. A **hero** 276 high, radius 32, with two soft halos (268), the art at twice its
list height, floating, a **discount badge** (30 high, radius 15, 13/800, "55% OFF", right 16 /
top 16; muted when out of stock). 12 below, in order:
- **Price card** (white, radius 24, padding 18 / 16 / 18 / 18): name Sora 21/28; price Sora
  **32/38**; struck MRP 15 slate; Save chip 32 ("Save ৳75").
- **Stock card** (radius 24, padding 16 / 14): a 44 tile (radius 14; blue with a tick, or red
  with a ban), "In stock" 16/800 `blueDeep` (or "Out of stock" `redDeep`), "85 units available"
  13 inkSoft with a medkit icon 15.
- **Manufacturer card** (white, radius 24, padding 14 / 12 / 12 / 12): a 48 tile (`track`,
  radius 14), the overline, the name 14/700, a 40 chevron.
- **Similar products**: cards 172 wide, 12 apart, side padding 16.
- **Action bar:** the 128 × 56 stepper and an **Add to Cart** button (56, radius 28, gradient
  `primary`, bag icon 20, label 16/800, a light sweep every 5 s). After adding it becomes a
  **View Cart** pill (56, gradient `deep`, a 28 tick disc, arrow 18). Out of stock: a grey
  `#E9ECF4` "Out of stock" button (slate, ban icon 20).

### 3.10 Cart
Page title "My Cart" (Sora 30/36) with an item-count pill (32 high, 13/800), 14 gap. An address
warning row when there is no address (padding 14 / 8 / 6 / 8, pin icon 20, 13/700 `redDeep`).
Cart lines (12 apart), the summary (see 2.5), the total panel. Removing a line folds it away in
420 ms and shows the Undo toast. **Empty:** a 260 × 260 stage (a 184 glass disc, a floating 3D bag
143 × 150, a slowly turning dashed ring 236), "Your cart is empty" Sora 22, a 15/500 slate line,
and a 220-wide **Start Shopping** button (top padding 120).

### 3.11 Order placed
Confetti falls; two breathing glass rings (236, 184) around a **120** blue badge whose tick (62)
draws itself. Heading Sora 30/36 ("Order placed!"), 15/500 slate line (max width 290). A glass
summary card (radius 24, padding 16 × 4): rows with a 36 tile (radius 12): **Order number**,
Items, Order total, You saved (red), Deliver to; labels 14 slate, values 15/800. Below: Continue
Shopping (primary 56) and View My Orders (glass 52), 12 apart.

### 3.12 My Orders
A four-way filter (glass, 52 high, radius 24, padding 4; pills 44 high, radius 22, 13/800),
the **active order card**, a "Past orders" heading, then **past order cards**, 12 apart (see
2.5). Reorder adds what is in stock and says how many.

### 3.13 Order details
Gradient `deep` status card (radius 28, padding 18): ORDER STATUS overline and pill; the title
Sora 22/28; **"Order MF-24024"** 14/800 white; Deliver to and Standard delivery · payment (13,
15 icons); 16; the tracker or, for a cancelled order, a note (radius 16, white .14 fill, 18
icon). Then an **Items** card (white, radius 24, padding 16 / 14 / 16 / 6, rows with a studio
thumbnail), the **bill** (glass, radius 24, padding 16 × 12, rows 30 high, 14 text: Subtotal
(MRP), Discount, Order discount, Welcome discount, Delivery charge; a hairline; Total 15/800
with the amount in Sora 21/28), a **help** row (glass, radius 22, a 40 tile, "Need help with
this order?", a white 44 "Contact Us" capsule), and **Cancel order** (danger 52). An unknown
order shows a white card "Order not found".

### 3.14 Notifications
Groups TODAY and EARLIER: an overline with the "N new" chip and "Mark all as read", then
notification cards (see 2.5), 14 apart, rising in 0.06 s apart. The offer notice reads
"Running now" (it has no time of day).

### 3.15 Profile
Page glow 470 (blue .30, red .12). A **112** avatar ring (conic, turning every 10 s) around a
104 white disc and 96 art, with a 28 white disc holding the verified seal (20) at the lower
right; the shop name Sora 24/30; the phone 15 slate (12 below the avatar). An **Account
information** card (white, radius 24, padding 16 × 6; heading 16/800; rows with a 40 tile). Then
**Update Profile** (primary, 52, 15/800) and **Change Password** (glass, 52), 12 apart, 16
gaps between blocks; a **helpline card** (gradient `deep`, radius 24, padding 16 / 14 / 12 / 14:
a 44 tile, "HELPLINE" 11/800 .14em white, the number in Sora 17/24, a white 44 "Call" capsule);
and **Logout** pinned above the bottom (danger 52, radius 26, 15/800 `redDeep`).

### 3.16 Update profile · Change password
HeaderPage with a bottom action bar ("Save Changes", 56). Update Profile: a 92 avatar ring (86
disc, art 80), overlines SHOP DETAILS and LOCATION (24 high), fields 56 (gap 14), three pickers,
an address text area (104). Leaving with unsaved edits opens "Discard changes?" (see 2.8). Change
Password: three password fields, "Forgot current password?" link, "Update Password" primary.

### 3.17 Contact us
HeaderPage, gap 14: a deep **hero** (radius 28, padding 20; a 52 tile radius 16, title Sora
22/28 white, 14 white copy); a **live chat card** (glass, radius 24, padding 14 / 12 / 8 / 12; a
44 tile, "Live chat" 15/800, a 40 "Open" pill); **contact rows** (white, radius 24, padding 16 /
14 / 14 / 14, tile 44): Helpline (Sora 17/24, a "Call" capsule), Email (14.5/800, a 44 round
mail button) and, once the business supplies it, Office; then the **message form** (glass,
radius 24, padding 16 / 18 / 16 / 16): Sora 18/24 title; when opened from an order a 36 high
**"About order MF-24024"** chip (`blueTint`, radius 18, 13/800 `blueDeep`); topic chips (Order,
Delivery, Account, Other: 44 high, radius 22, 6 apart, 13.5; selected is `primary` white 800,
idle white with a `rgba(10,16,51,.08)` rim); a 112 text area; Send Message (primary 56). Sent:
see 3.20.

### 3.18 Live chat
A "Demo chat · messages stay on this phone" chip (glass, 32 high, radius 16, 12/700 slate, an 8
dot) and the conversation: bubbles radius 20 with a 6 tail corner, max width **78%** of the
screen, padding 14 × 10, text 15/600 (lh 21), the time (or "Sending…") 11/600 slate, 3 below;
list padding 16 / 10 / 16 / 12, bubbles 10 apart. Mine are `primary` gradient with white text
(tail at the bottom right); theirs are white with ink text and the `card` shadow (tail at the
bottom left). The composer: a glass 52 pill (radius 26, padding 18, text 15/600) and a 52 round
send button (`primary`, shadow `fab`, icon 22).

### 3.19 Request product
A glow card (min height 132, radius 26, shadow `card`, padding 18 / 18 / 140 / 18; title Sora
20/26, 14/500 slate copy, a mystery box 104 × 116 floating at the right). Then, 14 apart:
Product Name (required), Company (optional), a **Quantity** stepper (148 × 52, then "unit" or
"units" 14 slate), a Note area (96, optional), and a Submit Request button (56) in the action
bar. Sent: see 3.20.

### 3.20 Sent confirmation
A glass card (radius 24, padding 20 / 26 / 20 / 20): a 64 `primary` disc with a tick 30 popping in
(0.6 s), 14, the title Sora 19/26, 8, the body (14/500 slate, lh 21), 12, a text link
("Send another message").

---

## 4. States and feedback

| State | Treatment |
|---|---|
| Out of stock | Muted art, the "Out of stock" chip or pill, slate price, no add control; listed last in every sort |
| Stock limit | "+" fades to 40% and is labelled "Only N of X in stock"; typing more says "Only N units available. This will be set to N." |
| Discount | `−9%` offer badge (rounded down, never overstated); the details page also shows "Save ৳175" |
| Delivery | Free in Dhaka, ৳60 elsewhere, shown the same on Home, in the cart and at checkout |
| Empty | Cart, search, product list and missing order each have a card with a title, one line of help and, where it helps, an action |
| Error | The field's red border and ring **and** an inline message; the first problem also shows a toast |
| Success | A toast (glass for confirmations, ink for saves), or a sent card |
| Destructive | Always asks first in a confirmation sheet (log out, cancel order, discard changes); removing a cart line instead offers Undo for 5 s |
| Loading | None: the demo runs on the device |

---

## 5. Responsive notes

- **390** is the design and the web frame; **360** is the narrowest phone laid out. Nothing may
  overflow at 360: text that shares a row with a thumbnail or a total (past order cards) wraps
  to two lines instead of being cut.
- Wide windows show the 390 × 844 phone frame; the layout never goes wider.
- With larger system text (up to 1.15×) fixed-height pills, badges and buttons keep their copy
  on one line; longer text ends with an ellipsis, never overflows.
- The keyboard lifts sheets; fields scroll clear of the bottom action bar (130 px of scroll
  padding).
