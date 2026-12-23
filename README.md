# YantraSaathi – Farm Machinery Booking (Karnataka)

A bilingual (ಕನ್ನಡ / English) Android app modelled on Karnataka's **Krishi Yantra Dhare** scheme.

## Features
- Farmer registration: name, mobile, Aadhaar (last 4 digits only), FRUITS ID, district (all 31), taluk, land, income, category, gender, FPO
- Machine catalogue (10 types) with the subsidised rate next to the private-market rate
- Booking: Custom Hiring Centre, date (next 14 days), acreage, pickup or doorstep delivery, a live quote and an availability check
- Automatic pricing rules: small/medium/non-subsidised tiers, 50% SC/ST/women rebate, FPO discount
- My Bookings: reference number, cancel, mark as returned, 5-star rating
- Eligibility check, list of required documents, step-by-step guide, link to the official portal, Kisan Call Centre dial button
- Offline: all data stays on the phone

## Before publishing (important)
1. Rates in `Data.kt` (`Catalog.machines`, `SchemeRules`) are **indicative** and come from public summaries. Check them with the Dept. of Agriculture.
2. The centres in `Catalog.centres` are **sample data**. Replace them with the official CHC list or your backend API.
3. OTP or Aadhaar e-KYC is **not** connected. Connect an SMS/OTP provider (for example Firebase Auth) if you need verified logins.
4. Google Play policy: the app clearly states that it is **not an official government app**. Don't use government logos or emblems, and keep this disclaimer in the store listing.
5. Add a privacy-policy URL in Play Console. The Data safety form should declare that personal info is stored only on the device.

## Build
### Option A – Android Studio (easiest)
Open this folder → let Gradle sync → **Build ▸ Generate Signed App Bundle / APK** → choose **Android App Bundle (.aab)** for Play Store, or APK for testing.

### Option B – GitHub Actions (no local setup)
Push this folder to a GitHub repo → **Actions** tab → *Build YantraSaathi* → download the `YantraSaathi-builds` artifact.
For a signed release, add the repo secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.

### Create an upload key (once, keep it safe)
```
keytool -genkey -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
Then create `keystore.properties` (never commit it):
```
storeFile=upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

## Play Store
Google Play requires an **.aab** (not an APK) for new apps: `gradle bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`.
Package id: `com.yantrasaathi.app` · minSdk 26 · targetSdk 36.
