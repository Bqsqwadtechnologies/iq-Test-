# CONTINUATION — BQIQ Tester

Hand-off notes for any developer or AI continuing this project.

## Product
- **App:** BQIQ Tester by **BQ Squad Technologies** (package `com.bqsqwad.iqtester`)
- Native Android, Kotlin + Jetpack Compose (Material 3), minSdk 24, targetSdk 35.
- 7 tests: Core IQ, Emotional Intelligence, Mindset & Mental Strength, Self-Belief & Capability, Memory & Focus, Critical Thinking, Creativity.
- Flow: test intro → timed quiz → "analysing" → paywall (Google Play one-time consumable `result_unlock`, $0.49–$0.99) → blinking reveal → result with breakdown, encouraging feedback, improvement plan, share, retake and comments.
- Feedback is always encouraging (IQ shown on a 100–145 scale, other tests 60–100). Results are labelled "for self-reflection and entertainment, not a clinical assessment" for Google Play policy.

## Status
See the checklist at the bottom; update it every time you push.

## Build
```
./gradlew assembleDebug        # debug APK (has a debug-only free unlock button)
./gradlew bundleRelease        # release AAB for Play Console
```
GitHub Actions (`.github/workflows/android.yml`) builds both on every push.

## Checklist
- [x] Project setup, theme, fonts, icon
- [x] Question bank (7 tests) + scoring + insights
- [x] Storage, billing, comments (local + optional Supabase)
- [ ] All screens compiled and verified
- [ ] CI workflow, Play Store docs, privacy policy
