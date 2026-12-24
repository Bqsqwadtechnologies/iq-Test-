# Google Play release guide — BQIQ Tester

## 1. Signing key
```bash
keytool -genkeypair -v -keystore bqiq-release.jks -alias bqiq -keyalg RSA -keysize 2048 -validity 10000
```
Keep the file and passwords safe. Either create `keystore.properties` in the project root (git-ignored):
```
BQIQ_KEYSTORE_PATH=/full/path/bqiq-release.jks
BQIQ_KEYSTORE_PASSWORD=...
BQIQ_KEY_ALIAS=bqiq
BQIQ_KEY_PASSWORD=...
```
or add GitHub repository secrets `BQIQ_KEYSTORE_BASE64` (`base64 -w0 bqiq-release.jks`), `BQIQ_KEYSTORE_PASSWORD`, `BQIQ_KEY_ALIAS`, `BQIQ_KEY_PASSWORD` so CI produces a signed AAB.

## 2. Create the app in Play Console
- App name: **BQIQ Tester** · Default language: English · App · Free (with in-app purchases)
- Package: `com.bqsqwad.iqtester`
- Upload the AAB to **Internal testing** first.

## 3. In-app product (required for the paywall)
Monetize → Products → **In-app products** → Create product
- Product ID: `result_unlock` (must match `UNLOCK_PRODUCT_ID` in `app/build.gradle.kts`)
- Name: Unlock Result · Description: Unlock your full test result and growth plan
- Price: USD 0.99 (or 0.49). Play converts it for other countries.
- Activate it.
The app consumes the purchase, so users pay once per result they unlock.
Add your Gmail as a **License tester** (Settings → License testing) to test purchases without being charged.

## 4. Store listing (suggested copy)
**Short description (80):** Test your IQ, EQ, memory & mindset. Get your score and a plan to grow. 🧠

**Full description:**
How brilliant is your mind? BQIQ Tester by BQ Squad Technologies goes beyond a simple IQ quiz with seven beautifully designed assessments:

• Core IQ Test: numerical, verbal, logic, pattern and spatial reasoning
• Emotional Intelligence: real-life scenarios about empathy and self-control
• Mindset & Mental Strength: growth mindset, resilience and focus
• Self-Belief & Capability: confidence and sense of purpose
• Memory & Focus: memorise-then-answer challenges
• Critical Thinking: spot fallacies, weigh evidence, reason about odds
• Creativity & Problem Solving: lateral-thinking brain-benders

After each test, unlock your result to see your score, ranking, strengths breakdown and a personal 7-day growth plan. Retest to track your progress on a beautiful chart, join the community and share your score with friends.

New questions every attempt • Daily brain challenge • Brain tip of the day • No account needed

BQIQ Tester is for self-reflection and entertainment and is not a clinical assessment.

**Category:** Education (or Trivia)
**Privacy policy URL:** required. Host `docs/PRIVACY_POLICY.md` publicly (for example with GitHub Pages) and paste the URL.

## 5. Graphics needed
- App icon 512×512 PNG
- Feature graphic 1024×500
- At least 2 phone screenshots (Home, Quiz, Paywall, Result, Progress recommended)

## 6. App content forms
- **Data safety:** Name (optional, user-provided) and comments (user-generated content) are collected only if the online comment wall is enabled. Purchases are handled by Google Play. No data sold. Encrypted in transit: yes (HTTPS). Users can request deletion.
- **Ads:** No ads.
- **Target audience:** 13+.
- **Content rating:** complete the IARC questionnaire (user-generated content: yes if comments are online).
- **User-generated content:** users can delete their own comments; moderate the comments table regularly.
