# CONTINUATION — BQIQ Tester

Hand-off notes for any developer or AI continuing this project.

## Product
- **App:** BQIQ Tester by **BQ Squad Technologies** (package `com.bqsqwad.iqtester`)
- Native Android: Kotlin + Jetpack Compose (Material 3), minSdk 24, targetSdk 35, AGP 8.5.2, Kotlin 2.0.20, Gradle 8.9.
- 7 tests in `data/QuestionBank.kt`; scoring and encouraging copy in `data/Insights.kt`.
- Flow: test intro → timed quiz → "analysing" → paywall (Google Play consumable `result_unlock`) → blinking reveal → full result (score ring, tier, strengths, 7-day plan, retest, share, comments).
- Storage: DataStore (JSON) in `data/Repository.kt`. Comments: local, plus optional Supabase (`data/RemoteComments.kt`, `docs/BACKEND.md`).
- Billing: `billing/BillingManager.kt`. Debug builds show a "Developer unlock" link on the paywall.
- Feedback is always positive (IQ 100–145, others 60–100) and labelled as not a clinical assessment, for Google Play policy.

## Build
```
./gradlew assembleDebug
./gradlew bundleRelease
```
CI: `.github/workflows/android.yml` builds both and uploads them as artifacts.

## Checklist
- [x] Project setup, theme, Poppins fonts, adaptive icon, splash
- [x] Question bank (7 tests), scoring, insights
- [x] Storage, Play Billing, comments
- [x] All screens (onboarding, home, intro, quiz, analysing, paywall, reveal, result, progress, community, profile, legal)
- [x] Compiles (assembleDebug)
- [x] CI workflow, Play Store guide, privacy policy
- [x] Release AAB builds (bundleRelease)
- [x] Store icon + feature graphic (store/), phone screenshots (store/screenshots, regenerate with ./gradlew recordRoborazziDebug)
- [ ] Generate upload keystore, create Play Console app + `result_unlock` product, host privacy policy, confirm support email

## Ideas for later
- More questions per test (bigger banks = fresher retests)
- Daily streaks and reminder notifications
- Certificate image export for sharing
- Localisation (French, Yoruba, Hausa, Igbo, Swahili)
