package com.yantrasaathi.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** Bilingual UI text: Kannada (default) and English. */
object L {
    private val kn = mapOf(
        "tagline" to "ನಿಮ್ಮ ಹೊಲಕ್ಕೆ ಕೃಷಿ ಯಂತ್ರ – ರಿಯಾಯಿತಿ ದರದಲ್ಲಿ",
        "home" to "ಮುಖಪುಟ", "machines" to "ಯಂತ್ರಗಳು", "bookings" to "ಬುಕಿಂಗ್", "profile" to "ಪ್ರೊಫೈಲ್",
        "register" to "ನೋಂದಣಿ", "name" to "ರೈತರ ಹೆಸರು", "mobile" to "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ",
        "aadhaar4" to "ಆಧಾರ್ ಕೊನೆಯ 4 ಅಂಕಿಗಳು", "fruits" to "ಫ್ರೂಟ್ಸ್ (FRUITS) ಐಡಿ",
        "district" to "ಜಿಲ್ಲೆ", "taluk" to "ತಾಲ್ಲೂಕು / ಹಳ್ಳಿ", "land" to "ಭೂಮಿ (ಹೆಕ್ಟೇರ್)",
        "income" to "ಕುಟುಂಬದ ವಾರ್ಷಿಕ ಆದಾಯ (₹)", "category" to "ವರ್ಗ", "gender" to "ಲಿಂಗ",
        "fpo" to "ರೈತ ಉತ್ಪಾದಕ ಸಂಸ್ಥೆ (FPO) ಸದಸ್ಯ", "sendOtp" to "OTP ಕಳುಹಿಸಿ",
        "verify" to "ಪರಿಶೀಲಿಸಿ ಮತ್ತು ಮುಂದುವರಿಸಿ", "otp" to "OTP",
        "book" to "ಬುಕ್ ಮಾಡಿ", "acres" to "ಎಕರೆ", "date" to "ದಿನಾಂಕ", "centre" to "ಕಸ್ಟಮ್ ಹೈರಿಂಗ್ ಕೇಂದ್ರ",
        "pickup" to "ಕೇಂದ್ರದಿಂದ ಪಡೆಯುವುದು", "doorstep" to "ಮನೆಬಾಗಿಲಿಗೆ ವಿತರಣೆ (+₹300)",
        "operator" to "ಪ್ರಮಾಣೀಕೃತ ಚಾಲಕರು ನಿಮ್ಮ ಹೊಲದಲ್ಲಿ ಯಂತ್ರ ಚಲಾಯಿಸುತ್ತಾರೆ",
        "confirm" to "ಬುಕಿಂಗ್ ದೃಢೀಕರಿಸಿ", "total" to "ಒಟ್ಟು ಬಾಡಿಗೆ", "perAcre" to "/ಎಕರೆ",
        "market" to "ಖಾಸಗಿ ದರ", "noBookings" to "ಇನ್ನೂ ಯಾವುದೇ ಬುಕಿಂಗ್ ಇಲ್ಲ",
        "cancel" to "ರದ್ದುಮಾಡಿ", "complete" to "ಯಂತ್ರ ಹಿಂತಿರುಗಿಸಲಾಗಿದೆ", "rate" to "ಸೇವೆಗೆ ರೇಟಿಂಗ್ ನೀಡಿ",
        "eligibility" to "ಅರ್ಹತೆ ಪರಿಶೀಲನೆ", "scheme" to "ಯೋಜನೆಯ ಮಾಹಿತಿ", "help" to "ಸಹಾಯ",
        "calculator" to "ಬಾಡಿಗೆ ಲೆಕ್ಕಾಚಾರ", "documents" to "ಅಗತ್ಯ ದಾಖಲೆಗಳು", "logout" to "ಲಾಗ್ ಔಟ್",
        "language" to "English", "available" to "ಲಭ್ಯವಿದೆ", "full" to "ಭರ್ತಿಯಾಗಿದೆ",
        "booked" to "ಬುಕ್ ಆಗಿದೆ", "confirmed" to "ದೃಢೀಕರಿಸಲಾಗಿದೆ", "completed" to "ಪೂರ್ಣಗೊಂಡಿದೆ", "cancelled" to "ರದ್ದಾಗಿದೆ",
        "payAtChc" to "ಪಾವತಿ: ಕೇಂದ್ರದಲ್ಲಿ / ಬಳಕೆಯ ನಂತರ", "ref" to "ಉಲ್ಲೇಖ ಸಂಖ್ಯೆ",
        "back" to "ಹಿಂದೆ", "save" to "ಉಳಿಸಿ", "search" to "ಯಂತ್ರ ಹುಡುಕಿ"
    )
    private val en = mapOf(
        "tagline" to "Farm machinery for your field – at subsidised rates",
        "home" to "Home", "machines" to "Machines", "bookings" to "Bookings", "profile" to "Profile",
        "register" to "Register", "name" to "Farmer name", "mobile" to "Mobile number",
        "aadhaar4" to "Aadhaar – last 4 digits", "fruits" to "FRUITS ID",
        "district" to "District", "taluk" to "Taluk / Village", "land" to "Land holding (hectares)",
        "income" to "Family annual income (₹)", "category" to "Category", "gender" to "Gender",
        "fpo" to "Member of a Farmer Producer Organisation (FPO)", "sendOtp" to "Send OTP",
        "verify" to "Verify & continue", "otp" to "OTP",
        "book" to "Book", "acres" to "Acres", "date" to "Date", "centre" to "Custom Hiring Centre",
        "pickup" to "Pick up from centre", "doorstep" to "Doorstep delivery (+₹300)",
        "operator" to "A certified operator runs the machine on your field",
        "confirm" to "Confirm booking", "total" to "Total rent", "perAcre" to "/acre",
        "market" to "Private rate", "noBookings" to "No bookings yet",
        "cancel" to "Cancel", "complete" to "Machine returned", "rate" to "Rate the service",
        "eligibility" to "Eligibility check", "scheme" to "Scheme info", "help" to "Help",
        "calculator" to "Rent calculator", "documents" to "Documents needed", "logout" to "Log out",
        "language" to "ಕನ್ನಡ", "available" to "Available", "full" to "Fully booked",
        "booked" to "Booked", "confirmed" to "Confirmed", "completed" to "Completed", "cancelled" to "Cancelled",
        "payAtChc" to "Payment: at the centre / after use", "ref" to "Reference no.",
        "back" to "Back", "save" to "Save", "search" to "Search machines"
    )

    /** Compose-observable so every screen re-renders on language switch. */
    var lang: String by androidx.compose.runtime.mutableStateOf("kn")
    fun t(key: String): String = (if (lang == "kn") kn[key] else en[key]) ?: en[key] ?: key

    fun machineName(m: Machine) = if (lang == "kn") m.nameKn else m.nameEn

    fun status(s: BookingStatus) = t(s.name.lowercase())

    val documents = listOf(
        "Aadhaar card (mobile number linked for OTP)",
        "FRUITS ID (Farmer Registration & Unified beneficiary InformaTion System)",
        "Land records – RTC / Pahani extract",
        "Caste certificate (for SC/ST 50% rebate)",
        "Bank passbook – account in the applicant's own name, Aadhaar-seeded",
        "FPO membership proof (if applicable)"
    )

    val steps = listOf(
        "Register with your mobile number, FRUITS ID and Aadhaar (last 4 digits)",
        "Browse machines available at Custom Hiring Centres in your district",
        "Choose machine, date and acreage (typically 1–5 acres per session)",
        "Pick up from the centre or choose doorstep delivery",
        "Rebates for SC/ST, women and FPO members are applied automatically and verified at the centre",
        "A certified operator from the centre works the machine on your field",
        "Return the machine, settle the rent and rate the service"
    )
}
