package com.medget.data

/** Bangladesh administrative divisions, districts and areas for delivery addresses. */
object Locations {
    val districts: Map<String, List<String>> = linkedMapOf(
        "Barishal" to listOf("Barguna", "Barishal", "Bhola", "Jhalokati", "Patuakhali", "Pirojpur"),
        "Chattogram" to listOf(
            "Bandarban", "Brahmanbaria", "Chandpur", "Chattogram", "Cox’s Bazar", "Cumilla", "Feni",
            "Khagrachhari", "Lakshmipur", "Noakhali", "Rangamati",
        ),
        "Dhaka" to listOf(
            "Dhaka", "Faridpur", "Gazipur", "Gopalganj", "Kishoreganj", "Madaripur", "Manikganj", "Munshiganj",
            "Narayanganj", "Narsingdi", "Rajbari", "Shariatpur", "Tangail",
        ),
        "Khulna" to listOf(
            "Bagerhat", "Chuadanga", "Jashore", "Jhenaidah", "Khulna", "Kushtia", "Magura", "Meherpur", "Narail", "Satkhira",
        ),
        "Mymensingh" to listOf("Jamalpur", "Mymensingh", "Netrokona", "Sherpur"),
        "Rajshahi" to listOf("Bogura", "Chapainawabganj", "Joypurhat", "Naogaon", "Natore", "Pabna", "Rajshahi", "Sirajganj"),
        "Rangpur" to listOf("Dinajpur", "Gaibandha", "Kurigram", "Lalmonirhat", "Nilphamari", "Panchagarh", "Rangpur", "Thakurgaon"),
        "Sylhet" to listOf("Habiganj", "Moulvibazar", "Sunamganj", "Sylhet"),
    )

    private val areas: Map<String, List<String>> = mapOf(
        "Dhaka" to listOf(
            "Adabor", "Badda", "Banani", "Bangshal", "Cantonment", "Chawkbazar", "Dakshinkhan", "Darus Salam", "Demra",
            "Dhamrai", "Dhanmondi", "Dohar", "Gendaria", "Gulshan", "Hazaribagh", "Jatrabari", "Kadamtali", "Kafrul",
            "Kalabagan", "Kamrangirchar", "Keraniganj", "Khilgaon", "Khilkhet", "Kotwali", "Lalbagh", "Mirpur",
            "Mohammadpur", "Motijheel", "Nawabganj", "Pallabi", "Paltan", "Ramna", "Rampura", "Sabujbagh", "Savar",
            "Shah Ali", "Shahbagh", "Sher-e-Bangla Nagar", "Shyampur", "Sutrapur", "Tejgaon", "Turag", "Uttara",
            "Uttarkhan", "Vatara", "Wari",
        ),
        "Chattogram" to listOf(
            "Akbar Shah", "Anwara", "Bakalia", "Bandar", "Banshkhali", "Bayazid Bostami", "Boalkhali", "Chandanaish",
            "Chandgaon", "Chawkbazar", "Double Mooring", "EPZ", "Fatikchhari", "Halishahar", "Hathazari", "Khulshi",
            "Kotwali", "Lohagara", "Mirsharai", "Pahartali", "Panchlaish", "Patenga", "Patiya", "Rangunia", "Raozan",
            "Sadarghat", "Sandwip", "Satkania", "Sitakunda",
        ),
        "Gazipur" to listOf("Gazipur Sadar", "Kaliakair", "Kaliganj", "Kapasia", "Sreepur"),
        "Narayanganj" to listOf("Araihazar", "Bandar", "Narayanganj Sadar", "Rupganj", "Sonargaon"),
        "Cumilla" to listOf(
            "Barura", "Brahmanpara", "Burichang", "Chandina", "Chauddagram", "Cumilla Adarsha Sadar",
            "Cumilla Sadar Dakshin", "Daudkandi", "Debidwar", "Homna", "Laksam", "Lalmai", "Meghna", "Monohorgonj",
            "Muradnagar", "Nangalkot", "Titas",
        ),
        "Khulna" to listOf(
            "Batiaghata", "Dacope", "Daulatpur", "Dighalia", "Dumuria", "Khalishpur", "Khan Jahan Ali", "Khulna Sadar",
            "Koyra", "Paikgachha", "Phultala", "Rupsha", "Sonadanga", "Terokhada",
        ),
        "Rajshahi" to listOf(
            "Bagha", "Bagmara", "Boalia", "Charghat", "Durgapur", "Godagari", "Mohanpur", "Motihar", "Paba", "Puthia",
            "Rajpara", "Shah Makhdum", "Tanore",
        ),
        "Sylhet" to listOf(
            "Balaganj", "Beanibazar", "Bishwanath", "Companiganj", "Dakshin Surma", "Fenchuganj", "Golapganj",
            "Gowainghat", "Jaintiapur", "Kanaighat", "Osmani Nagar", "Sylhet Sadar", "Zakiganj",
        ),
    )

    /** The distributor's own list (from the API); empty until fetched, or when the server does not provide one. */
    private var served: List<GeoDivision> = emptyList()

    fun serve(list: List<GeoDivision>) {
        served = list
    }

    val divisions: List<String> get() = if (served.isNotEmpty()) served.map { it.name } else districts.keys.toList()

    fun districtsOf(division: String): List<String> =
        if (served.isNotEmpty()) served.firstOrNull { it.name == division }?.districts?.map { it.name }.orEmpty() else districts[division].orEmpty()

    fun areasOf(district: String): List<String> {
        if (district.isEmpty()) return emptyList()
        if (served.isNotEmpty()) {
            return served.firstNotNullOfOrNull { div -> div.districts.firstOrNull { it.name == district } }?.areas?.map { it.name }
                ?.ifEmpty { null } ?: listOf("$district Sadar")
        }
        return areas[district] ?: listOf("$district Sadar")
    }
}
