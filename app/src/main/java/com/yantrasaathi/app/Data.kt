package com.yantrasaathi.app

import kotlin.math.roundToInt

/* ----------------------------- Domain models ----------------------------- */

enum class Category { TRACTOR, TILLER, ROTAVATOR, HARVESTER, TRANSPLANTER, SEED_DRILL, SPRAYER, THRESHER, PLOUGH, BALER }

enum class SocialCategory { GENERAL, OBC, SC, ST }

enum class Gender { MALE, FEMALE, OTHER }

enum class BookingStatus { BOOKED, CONFIRMED, COMPLETED, CANCELLED }

data class Machine(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val category: Category,
    /** Indicative subsidised rate per acre in INR (scheme range ₹200 – ₹2,000). */
    val ratePerAcre: Int,
    /** Indicative private-market rate per acre in INR, for comparison. */
    val privateRatePerAcre: Int,
    val emoji: String
)

data class Chc(
    val id: String,
    val name: String,
    val district: String,
    val taluk: String,
    val machineIds: List<String>,
    /** Units of each machine held at this centre. */
    val unitsPerMachine: Int = 2
)

data class Farmer(
    val name: String,
    val mobile: String,
    val aadhaarLast4: String,
    val fruitsId: String,
    val district: String,
    val taluk: String,
    val landHectares: Double,
    val socialCategory: SocialCategory,
    val gender: Gender,
    val fpoMember: Boolean,
    val annualIncome: Int
)

data class Booking(
    val id: String,
    val machineId: String,
    val chcId: String,
    val date: String,          // yyyy-MM-dd
    val acres: Double,
    val doorstep: Boolean,
    val quote: Quote,
    val status: BookingStatus,
    val rating: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class Quote(
    val base: Int,
    val tierAdjustment: Int,
    val rebate: Int,
    val fpoDiscount: Int,
    val deliveryCharge: Int,
    val total: Int,
    val notes: List<String>
)

/* ------------------------------ Scheme rules ----------------------------- */
/*
 * Values below are INDICATIVE and taken from public scheme summaries
 * (schemesinindia.in, Sept 2026). Replace them with figures from the
 * Department of Agriculture, Government of Karnataka before going live.
 */
object SchemeRules {
    const val SMALL_FARMER_MAX_HA = 5.0
    const val MEDIUM_FARMER_MAX_HA = 10.0
    const val INCOME_LIMIT = 800_000
    const val MEDIUM_TIER_SURCHARGE = 0.20      // "slightly higher rates" for 5-10 ha
    const val NON_SUBSIDISED_SURCHARGE = 0.60   // above 10 ha or income over limit
    const val SC_ST_WOMEN_REBATE = 0.50
    const val FPO_DISCOUNT = 0.10
    const val DOORSTEP_CHARGE = 300

    fun eligibleForRebate(f: Farmer) =
        f.socialCategory == SocialCategory.SC || f.socialCategory == SocialCategory.ST || f.gender == Gender.FEMALE

    fun subsidised(f: Farmer) = f.landHectares <= MEDIUM_FARMER_MAX_HA && f.annualIncome < INCOME_LIMIT

    fun quote(machine: Machine, acres: Double, doorstep: Boolean, f: Farmer?): Quote {
        val notes = mutableListOf<String>()
        val base = (machine.ratePerAcre * acres).roundToInt()
        var tier = 0
        var rebate = 0
        var fpo = 0
        if (f != null) {
            when {
                !subsidised(f) -> {
                    tier = (base * NON_SUBSIDISED_SURCHARGE).roundToInt()
                    notes += "Non-subsidised rate (land > 10 ha or income ≥ ₹8 lakh)"
                }
                f.landHectares > SMALL_FARMER_MAX_HA -> {
                    tier = (base * MEDIUM_TIER_SURCHARGE).roundToInt()
                    notes += "Medium farmer (5–10 ha) rate"
                }
                else -> notes += "Small/marginal farmer priority rate"
            }
            val afterTier = base + tier
            if (subsidised(f) && eligibleForRebate(f)) {
                rebate = (afterTier * SC_ST_WOMEN_REBATE).roundToInt()
                notes += "50% rebate for SC/ST/women farmers (certificate verified at CHC)"
            }
            if (subsidised(f) && f.fpoMember) {
                fpo = ((afterTier - rebate) * FPO_DISCOUNT).roundToInt()
                notes += "FPO member discount"
            }
        }
        val delivery = if (doorstep) DOORSTEP_CHARGE else 0
        if (doorstep) notes += "Doorstep delivery charge"
        val total = (base + tier - rebate - fpo + delivery).coerceAtLeast(0)
        return Quote(base, tier, rebate, fpo, delivery, total, notes)
    }
}

/* ------------------------------- Catalogue ------------------------------- */

object Catalog {
    val machines = listOf(
        Machine("m1", "Tractor with Cultivator", "ಕಲ್ಟಿವೇಟರ್ ಸಹಿತ ಟ್ರ್ಯಾಕ್ಟರ್", Category.TRACTOR, 900, 1800, "🚜"),
        Machine("m2", "Power Tiller", "ಪವರ್ ಟಿಲ್ಲರ್", Category.TILLER, 600, 1200, "🛠️"),
        Machine("m3", "Rotavator", "ರೋಟವೇಟರ್", Category.ROTAVATOR, 1000, 2000, "⚙️"),
        Machine("m4", "Combine Harvester", "ಕಂಬೈನ್ ಹಾರ್ವೆಸ್ಟರ್", Category.HARVESTER, 2000, 4000, "🌾"),
        Machine("m5", "Paddy Transplanter", "ಭತ್ತ ನಾಟಿ ಯಂತ್ರ", Category.TRANSPLANTER, 1500, 3000, "🌱"),
        Machine("m6", "Seed Drill", "ಬೀಜ ಬಿತ್ತನೆ ಯಂತ್ರ", Category.SEED_DRILL, 700, 1400, "🌰"),
        Machine("m7", "Power Sprayer", "ಪವರ್ ಸ್ಪ್ರೇಯರ್", Category.SPRAYER, 200, 500, "💧"),
        Machine("m8", "Multi-crop Thresher", "ಬಹುಬೆಳೆ ಒಕ್ಕಣೆ ಯಂತ್ರ", Category.THRESHER, 800, 1600, "🌽"),
        Machine("m9", "Disc Plough", "ಡಿಸ್ಕ್ ನೇಗಿಲು", Category.PLOUGH, 1000, 2000, "🔩"),
        Machine("m10", "Straw Baler", "ಹುಲ್ಲು ಬೇಲರ್", Category.BALER, 1200, 2500, "📦")
    )

    val districts = listOf(
        "Bagalkot", "Ballari", "Belagavi", "Bengaluru Rural", "Bengaluru South (Ramanagara)",
        "Bengaluru Urban", "Bidar", "Chamarajanagar", "Chikkaballapur", "Chikkamagaluru",
        "Chitradurga", "Dakshina Kannada", "Davanagere", "Dharwad", "Gadag", "Hassan", "Haveri",
        "Kalaburagi", "Kodagu", "Kolar", "Koppal", "Mandya", "Mysuru", "Raichur", "Shivamogga",
        "Tumakuru", "Udupi", "Uttara Kannada", "Vijayanagara", "Vijayapura", "Yadgir"
    )

    /**
     * SAMPLE centres (two per district) so the app is usable out of the box.
     * Replace with the official Custom Hiring Centre list or a backend API.
     */
    val centres: List<Chc> = districts.flatMapIndexed { i, d ->
        val all = machines.map { it.id }
        listOf(
            Chc("c${i}a", "Yantra Dhare Kendra – $d HQ", d, "$d (HQ)", all),
            Chc("c${i}b", "Custom Hiring Centre – $d Cluster 2", d, "$d Cluster 2",
                all.filterIndexed { idx, _ -> (idx + i) % 3 != 0 }, unitsPerMachine = 1)
        )
    }

    fun machine(id: String) = machines.first { it.id == id }
    fun centre(id: String) = centres.first { it.id == id }
    fun centresIn(district: String) = centres.filter { it.district == district }
}
