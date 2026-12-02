package com.medget.data.api

import com.medget.data.Banner
import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.Collection
import com.medget.data.Notice
import com.medget.data.NoticeKind
import com.medget.data.Order
import com.medget.data.OrderLine
import com.medget.data.OrderStatus
import com.medget.data.PaymentMethod
import com.medget.data.Product
import com.medget.data.Profile
import com.medget.data.SocialLink
import com.medget.data.SupportInfo

/**
 * Placeholder catalogue served by [FakeMedgetApi] until the app is pointed at the real backend.
 * Prices, stock and descriptions are sample values, not the distributor's data.
 */
internal object SampleData {
    private const val DAY = 24L * 60 * 60 * 1000

    val categories = listOf(
        Category("medicine", "Medicine", "capsule", 0xFFDCE6FF),
        Category("injectables", "Injectables", "syringe", 0xFFDCE6FF),
        Category("hygiene", "Hygiene products", "hygiene", 0xFFE3EAFF),
        Category("contraceptives", "Contraceptives", "pillpack", 0xFFFFE3E8),
        Category("devices", "Medical Device", "thermometer", 0xFFDFE8FF),
    )

    val brands = listOf(
        Brand("ambee", "Ambee", "A", 0xFFEAF0FF, 0xFF1F4FE0),
        Brand("sun-pharma", "Sun Pharma", "S", 0xFFFFEEF1, 0xFFC81C34),
        Brand("biopharma", "Biopharma", "B", 0xFFE8EDFB, 0xFF0F2A94),
        Brand("osl-pharma", "OSL Pharma", "O", 0xFFEAF0FF, 0xFF1F4FE0),
    )

    /** Every company in the catalogue, most products first, with a rotating tint (the Companies tab and the brand filter). */
    fun brandsOf(products: List<Product>): List<Brand> {
        val tints = listOf(
            0xFFEAF0FF to 0xFF1F4FE0, 0xFFFFEEF1 to 0xFFC81C34, 0xFFE8EDFB to 0xFF0F2A94, 0xFFE3F4EC to 0xFF157347, 0xFFFFF3DD to 0xFF9A5B00,
        )
        return products.groupBy { it.company }.entries
            .sortedWith(compareByDescending<Map.Entry<String, List<Product>>> { it.value.size }.thenBy { it.key })
            .mapIndexed { i, (name, _) ->
                val (tint, ink) = tints[i % tints.size]
                Brand(name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-'), name, name.first().uppercaseChar().toString(), tint, ink)
            }
    }

    /** (product, days since it was added) */
    private val catalogue: List<Pair<Product, Int>> = listOf(
        Product(
            "fexo", "Fexo 120mg", "Square Pharmaceuticals Ltd.", 258, 300, "medicine",
            packSize = "Box of 3 × 10 tablets", genericName = "Fexofenadine",
            description = "Antihistamine tablet for allergy symptoms. Use as directed by a physician.",
        ) to 14,
        Product(
            "stonil", "Stonil 325mg", "Gk pharma", 1625, 1800, "medicine",
            packSize = "Box of 10 × 10 tablets",
            description = "Prescription medicine. Dispense as directed by a registered physician.",
        ) to 120,
        Product(
            "moov", "Moov 25gm", "Pharmik", 60, 135, "medicine",
            packSize = "25 g tube",
            description = "Topical pain-relief ointment for muscle and joint aches. For external use only.",
        ) to 90,
        Product(
            "betamesal", "Betamesal 30ml Lotion", "Incepta Pharmaceuticals Ltd.", 132, 150, "medicine", units = 4,
            packSize = "30 ml bottle", genericName = "Betamethasone + Salicylic Acid",
            description = "Topical lotion for scaly, inflamed skin conditions. Use as directed by a physician.",
        ) to 60,
        Product(
            "metryl", "Metryl 60ml Suspension", "Opsonin Pharma Limited", 30, 35, "medicine", inStock = false,
            packSize = "60 ml bottle", genericName = "Metronidazole",
            description = "Oral suspension. Shake well before use. Use as directed by a physician.",
        ) to 75,
        Product(
            "ambee-paracetamol", "Paracetamol 500mg", "Ambee", 25, 30, "medicine",
            packSize = "Strip of 10 tablets", genericName = "Paracetamol",
            description = "For relief of fever and mild to moderate pain.",
        ) to 40,
        Product(
            "ambee-cetirizine", "Cetirizine 10mg", "Ambee", 30, 40, "medicine",
            packSize = "Strip of 10 tablets", genericName = "Cetirizine Hydrochloride",
            description = "Antihistamine tablet for allergy symptoms.",
        ) to 12,
        Product(
            "sun-omeprazole", "Omeprazole 20mg", "Sun Pharma", 70, 90, "medicine",
            packSize = "Strip of 14 capsules", genericName = "Omeprazole",
            description = "Capsule that reduces stomach acid. Take before meals as directed.",
        ) to 33,
        Product(
            "sun-metformin", "Metformin 500mg", "Sun Pharma", 45, 60, "medicine",
            packSize = "Strip of 10 tablets", genericName = "Metformin Hydrochloride",
            description = "Prescription tablet for blood-sugar control. Use as directed by a physician.",
        ) to 5,
        Product(
            "bio-azithromycin", "Azithromycin 500mg", "Biopharma", 210, 300, "medicine",
            packSize = "Strip of 3 tablets", genericName = "Azithromycin",
            description = "Prescription antibiotic. Complete the full course as directed by a physician.",
        ) to 21,
        Product(
            "osl-calcium", "Calcium + D3", "OSL Pharma", 120, 150, "medicine",
            packSize = "Bottle of 30 tablets", genericName = "Calcium Carbonate + Vitamin D3",
            description = "Calcium and vitamin D supplement.",
        ) to 9,
        Product(
            "osl-zinc", "Zinc Syrup 100ml", "OSL Pharma", 55, 110, "medicine",
            packSize = "100 ml bottle", genericName = "Zinc Sulphate",
            description = "Zinc supplement syrup. Shake well before use.",
        ) to 3,
        Product(
            "d3", "D3 Injection 200000IU", "ACI Limited", 100, 120, "injectables", inStock = false,
            packSize = "1 ml ampoule", genericName = "Cholecalciferol",
            description = "Vitamin D3 injection for administration by a healthcare professional.",
        ) to 45,
        Product(
            "hpc", "HPC ds 500mg/2ml Injection", "Popular Pharmaceuticals Ltd.", 652, 750, "injectables",
            packSize = "Box of 5 × 2 ml ampoules",
            description = "Injection for administration by a healthcare professional.",
        ) to 30,
        Product(
            "sun-ceftriaxone", "Ceftriaxone 1g Injection", "Sun Pharma", 180, 220, "injectables",
            packSize = "1 vial with diluent", genericName = "Ceftriaxone Sodium",
            description = "Antibiotic injection for administration by a healthcare professional.",
        ) to 14,
        Product(
            "bio-insulin", "Insulin 100IU/ml 10ml", "Biopharma", 450, 520, "injectables", units = 12,
            packSize = "10 ml vial", genericName = "Human Insulin",
            description = "Keep refrigerated at 2–8 °C. Use as directed by a physician.",
        ) to 7,
        Product(
            "hand-sanitizer", "Hand Sanitizer 250ml", "ACI Limited", 120, 240, "hygiene",
            packSize = "250 ml pump bottle",
            description = "Alcohol-based hand rub for quick hand hygiene without water.",
        ) to 2,
        Product(
            "antiseptic", "Antiseptic Liquid 500ml", "ACI Limited", 150, 180, "hygiene",
            packSize = "500 ml bottle",
            description = "Antiseptic liquid for first aid and household hygiene. Dilute before use.",
        ) to 50,
        Product(
            "hand-wash", "Antibacterial Hand Wash 200ml", "Square Toiletries", 90, 110, "hygiene",
            packSize = "200 ml pump bottle",
            description = "Gentle antibacterial liquid hand wash.",
        ) to 18,
        Product(
            "oral-pill", "Oral Contraceptive Pill", "SMC Enterprise", 35, 40, "contraceptives",
            packSize = "Cycle of 28 tablets",
            description = "Combined oral contraceptive. Use as directed by a physician.",
        ) to 65,
        Product(
            "condoms", "Condoms 3 pcs", "SMC Enterprise", 30, 35, "contraceptives",
            packSize = "Pack of 3",
            description = "Latex condoms.",
        ) to 80,
        Product(
            "thermometer", "Digital Thermometer", "Medisure", 180, 400, "devices",
            packSize = "1 unit",
            description = "Fast-reading digital thermometer with fever alarm.",
        ) to 4,
        Product(
            "bp-monitor", "Digital BP Monitor", "Medisure", 1850, 3900, "devices",
            packSize = "1 unit with cuff",
            description = "Automatic upper-arm blood-pressure monitor with memory.",
        ) to 11,
        Product(
            "glucometer", "Glucometer Kit", "Medisure", 1150, 1600, "devices",
            packSize = "Meter, 25 strips, lancets",
            description = "Blood-glucose meter kit with test strips and lancets.",
        ) to 26,
    )

    fun products(now: Long): List<Product> = catalogue.map { (p, days) -> p.copy(addedAt = now - days * DAY) }

    val banners = listOf(
        Banner("mega", "MEGA BIG SELL OFFER", 14, "fexo", productId = "fexo"),
        Banner("discount", "GOOD DISCOUNT", 56, "moov", collection = Collection.GoodDiscount),
        Banner("injectables", "INJECTABLES", 13, "hpc", categoryId = "injectables"),
    )

    const val ANNOUNCEMENT = "ডেলিভারি চার্জ প্রযোজ্য। সাম্প্রতিক ত্রুটির জন্য আমরা দুঃখিত।"

    val demoProfile = Profile("none pharma", "01919795774", "", "Dhaka", "Dhaka", "Kadamtali", "kodomtoli")

    /** A ready-made pharmacy with fixed sign-in details, for trying the app and client demos. */
    object DemoUser {
        const val PHONE = "01700000000"
        const val PASSWORD = "demo1234"
        val profile = Profile("Shifa Pharmacy", PHONE, "demo@example.com", "Dhaka", "Dhaka", "Dhanmondi", "House 12, Road 5")
    }

    /** Order history for [DemoUser]: one on its way, two delivered. */
    fun demoUserOrders(now: Long): List<Order> {
        val to = DemoUser.profile.address
        return listOf(
            Order(
                "d-24016", "MG-24016", now - 45 * 60 * 1000, OrderStatus.Shipped,
                listOf(
                    OrderLine("osl-calcium", "Calcium + D3", "OSL Pharma", 2, 120, 150),
                    OrderLine("ambee-paracetamol", "Paracetamol 500mg", "Ambee", 10, 25, 30),
                    OrderLine("sun-omeprazole", "Omeprazole 20mg", "Sun Pharma", 3, 70, 90),
                ),
                to,
            ),
            Order(
                "d-23954", "MG-23954", now - 6 * DAY, OrderStatus.Delivered,
                listOf(
                    OrderLine("hpc", "HPC ds 500mg/2ml Injection", "Popular Pharmaceuticals Ltd.", 2, 652, 750),
                    OrderLine("hand-sanitizer", "Hand Sanitizer 250ml", "ACI Limited", 6, 120, 240),
                ),
                to, PaymentMethod.Credit,
            ),
            Order(
                "d-23810", "MG-23810", now - 18 * DAY, OrderStatus.Delivered,
                listOf(
                    OrderLine("bio-insulin", "Insulin 100IU/ml 10ml", "Biopharma", 1, 450, 520),
                    OrderLine("glucometer", "Glucometer Kit", "Medisure", 1, 1150, 1600),
                ),
                to,
            ),
        )
    }

    fun demoUserNotices(now: Long): List<Notice> = listOf(
        Notice(
            "dn1", NoticeKind.Order, "Order on the way",
            "Your order MG-24016 of 3 items (৳700) has left our warehouse.", now - 20 * 60 * 1000, orderId = "d-24016",
        ),
        Notice("dn2", NoticeKind.Offer, "Good Discount week", "Half price or more on hygiene products and devices.", now - 3 * 60 * 60 * 1000),
        Notice("dn3", NoticeKind.Announcement, "Announcement", ANNOUNCEMENT, now - DAY, read = true),
        Notice(
            "dn4", NoticeKind.Delivered, "Order delivered",
            "Your order MG-23954 of 2 items (৳2,024) has been delivered.", now - 5 * DAY, read = true, orderId = "d-23954",
        ),
        Notice(
            "dn5", NoticeKind.Announcement, "Welcome to Medget",
            "Your pharmacy account is ready. Start ordering from the catalogue.", now - 20 * DAY, read = true,
        ),
    )

    /** Demo contact details; a connected build shows the distributor's own (set in the admin panel). */
    val support = SupportInfo(
        helpline = "+8801952677396",
        phone = "+8801952677396",
        email = "hello@medget.app",
        office = "Medget demo office, Dhanmondi, Dhaka 1209",
        mapUrl = "https://maps.google.com/?q=Dhanmondi+Dhaka",
        social = listOf(
            SocialLink("facebook", "Facebook", "https://facebook.com/medget"),
            SocialLink("youtube", "YouTube", "https://youtube.com/@medget"),
            SocialLink("whatsapp", "WhatsApp", "https://wa.me/8801952677396"),
            SocialLink("linkedin", "LinkedIn", "https://linkedin.com/company/medget"),
        ),
    )

    fun seedOrders(now: Long): List<Order> = listOf(
        Order(
            "o-24017", "MG-24017", now - 2 * 60 * 60 * 1000, OrderStatus.Confirmed,
            listOf(
                OrderLine("stonil", "Stonil 325mg", "Gk pharma", 1, 1625, 1800),
                OrderLine("moov", "Moov 25gm", "Pharmik", 4, 60, 135),
                OrderLine("hpc", "HPC ds 500mg/2ml Injection", "Popular Pharmaceuticals Ltd.", 1, 652, 750),
            ),
            "kodomtoli",
        ),
        Order(
            "o-23880", "MG-23880", now - 14 * DAY, OrderStatus.Delivered,
            listOf(
                OrderLine("betamesal", "Betamesal 30ml Lotion", "Incepta Pharmaceuticals Ltd.", 2, 132, 150),
                OrderLine("stonil", "Stonil 325mg", "Gk pharma", 1, 1625, 1800),
            ),
            "kodomtoli",
        ),
        Order(
            "o-23712", "MG-23712", now - 21 * DAY, OrderStatus.Cancelled,
            listOf(OrderLine("metryl", "Metryl 60ml Suspension", "Opsonin Pharma Limited", 3, 30, 35)),
            "kodomtoli",
        ),
    )

    fun seedNotices(now: Long): List<Notice> = listOf(
        Notice(
            "n1", NoticeKind.Order, "Order confirmed",
            "Your order MG-24017 of 3 items (৳2,517) is confirmed and being processed.",
            now - 2 * 60 * 60 * 1000 + 5 * 60 * 1000, orderId = "o-24017",
        ),
        Notice("n2", NoticeKind.Offer, "Mega Big Sell Offer", "Get up to 14% off on selected medicines.", now - 3 * 60 * 60 * 1000),
        Notice("n3", NoticeKind.Announcement, "Announcement", ANNOUNCEMENT, now - DAY - 60 * 60 * 1000, read = true),
        Notice(
            "n4", NoticeKind.Delivered, "Order delivered",
            "Your order MG-23880 of 2 items (৳1,889) has been delivered.", now - 13 * DAY, read = true, orderId = "o-23880",
        ),
        Notice(
            "n5", NoticeKind.Cancelled, "Order cancelled",
            "Your order MG-23712 of 1 item (৳90) was cancelled.", now - 21 * DAY, read = true, orderId = "o-23712",
        ),
    )
}
