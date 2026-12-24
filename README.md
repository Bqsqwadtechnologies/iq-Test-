# BQIQ Tester

**by BQ Squad Technologies**

BQIQ Tester is a native Android app (Kotlin + Jetpack Compose) for testing and growing your mind. It has seven assessments, a pay-to-unlock result reveal through Google Play, encouraging feedback with a personal growth plan, progress tracking and a community comment wall.

Package: `com.bqsqwad.iqtester` · minSdk 24 · targetSdk 35

## Tests
| Test | Questions | Measures |
| --- | --- | --- |
| Core IQ Test | 15 (from a bank of 20) | Numerical, verbal, logic, pattern, spatial |
| Emotional Intelligence | 12 scenarios | Empathy, self-awareness, self-regulation, social skills, motivation |
| Mindset & Mental Strength | 10 statements | Growth mindset, resilience, focus |
| Self-Belief & Capability | 10 statements | Confidence, capability, purpose |
| Memory & Focus | 8 (from 10) | Number, word and visual memory, attention |
| Critical Thinking | 10 (from 11) | Deduction, fallacies, probability, evidence |
| Creativity & Problem Solving | 8 (from 9) | Lateral and divergent thinking |

## Features
- Premium dark "aurora" design, glass cards, gradient buttons, Poppins type, animated score ring, confetti
- Onboarding with name, daily brain challenge, brain tip of the day
- Timed quizzes with auto-advance, back/next, memorise-then-answer rounds
- "Analysing" sequence → paywall → blinking result reveal
- Always-positive tiers (Genius Mind, Brilliant Thinker, Sharp Mind, Rising Star, Hidden Genius), strengths breakdown, 7-day growth plan, retest prompt, score change since last attempt
- Comments with star ratings on every result + Community tab (saved on device; shared online when Supabase is configured)
- Progress tab with growth chart per test and full history
- Share result, rate app, contact, privacy policy, terms, about, delete-all-data
- © BQ Squad Technologies on every main screen

## Build
```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/ (includes a debug-only free unlock)
./gradlew bundleRelease      # app/build/outputs/bundle/release/ (upload to Play Console)
```
GitHub Actions builds both on every push. Download them from the run's **Artifacts**.

See `docs/PLAY_STORE.md` for Play Console setup (in-app product, listing, data safety), `docs/BACKEND.md` for online comments, and `CONTINUATION.md` for hand-off notes.

© 2026 BQ Squad Technologies. All rights reserved.
