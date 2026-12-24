# Store setup — BQIQ Tester (Google Play + Amazon Appstore)

Everything to enter during registration, in order. Copy each value exactly.

## Key facts
| Field | Value |
| --- | --- |
| App name | BQIQ Tester |
| Developer / company | BQ Sqwad Technologies |
| Package name | `com.bqsqwad.iqtester` |
| Contact email | bqsqwadtechnologies@bqsqwad.com |
| Privacy policy URL | https://bqsqwadtechnologies.github.io/privacy-policy-/bqiq-tester.html |
| Default language | English (United States) – en-US |
| App or game | App |
| Free or paid | Free (with in-app purchases) |
| Category | Education |
| Tags | Brain games, Education, Trivia, Puzzle |
| Ads | No, the app does not contain ads |
| Target age | 13–15, 16–17, 18 and over |
| Upload key SHA-256 | `0C:26:9D:89:C1:C6:9A:4D:12:DF:24:20:F5:B2:A4:B2:D0:57:C0:BD:13:AE:FB:3A:69:31:C5:77:0D:14:93:8D` |
| Upload key SHA-1 | `6C:70:E9:AE:86:E4:22:AE:CB:D8:9B:1C:4B:30:DF:53:B6:0C:76:3E` |

## Files to upload (all in `store/` or from the Release workflow)
| What | File |
| --- | --- |
| App icon 512×512 | `store/icon_512.png` |
| Feature graphic 1024×500 | `store/feature_graphic_1024x500.png` |
| Phone screenshots | `store/screenshots/*.png` (1233×2505) or your own |
| Google Play app bundle | `BQIQ-Tester-…-google-play.aab` |
| Amazon Appstore APK | `BQIQ-Tester-…-amazon-appstore.apk` |

## Signing (already done)
An upload key was created and stored as encrypted GitHub secrets (`BQIQ_KEYSTORE_BASE64`, `BQIQ_KEYSTORE_PASSWORD`, `BQIQ_KEY_ALIAS`, `BQIQ_KEY_PASSWORD`). Its passwords are not shown anywhere.
- Google Play: keep **Play App Signing** on (default). Google holds the final signing key; if the upload key is ever lost, request an upload key reset in Play Console → Test and release → App integrity.
- Amazon: Amazon re-signs the APK with its own key.

## Build the release
GitHub → **Actions** → **Release (Google Play + Amazon Appstore)** → **Run workflow** → enter the version (e.g. `1.0.0`). It produces a signed `.aab` for Google Play and a signed `.apk` for Amazon under **Releases** and the run's Artifacts. Each run increases the version code automatically.

---

## Google Play Console

### 1. Create app
Home → **Create app**: name *BQIQ Tester*, language *English (United States)*, *App*, *Free*, tick both declarations → Create app.

### 2. App content (Policy → App content)
| Section | Answer |
| --- | --- |
| Privacy policy | https://bqsqwadtechnologies.github.io/privacy-policy-/bqiq-tester.html |
| App access | All functionality is available without special access |
| Ads | No, my app does not contain ads |
| Content rating | Category: *All other app types* (or Reference/Education). Violence: No. Sexual content: No. Profanity: No. Controlled substances: No. Gambling: No. **Users can interact/exchange content: Yes** (community comments). Shares location: No. Digital purchases: **Yes**. Expected rating: Everyone / PEGI 3 / 12+ depending on region |
| Target audience | 13–15, 16–17, 18+. Appeals to children: No |
| News app | No |
| COVID-19 tracing | No |
| Data safety | see below |
| Government app | No |
| Financial features | My app doesn't provide any financial features |
| Health | No health features |

### 3. Data safety form
- Does your app collect or share any required user data types? **Yes**
- Is all user data encrypted in transit? **Yes**
- Do you provide a way for users to request data deletion? **Yes** (in-app "Delete all my data" and by email)
- Data types:
  - **Personal info → Name**: Collected, not shared. Optional. Purpose: *App functionality*. (Display name on comments.)
  - **App activity → Other user-generated content**: Collected, not shared. Optional. Purpose: *App functionality*. (Comments and ratings.)
  - **Financial info → Purchase history**: Collected, not shared. Required. Purpose: *App functionality*. (Store confirms unlock purchases.)
- Processed ephemerally: No. Everything else: **Not collected**.

### 4. Store listing (Grow users → Store presence → Main store listing)
- **App name:** BQIQ Tester
- **Short description (80):** Test your IQ, EQ, memory & mindset. Get your score and a plan to grow.
- **Full description:**

How brilliant is your mind? BQIQ Tester by BQ Sqwad Technologies goes beyond a simple IQ quiz with ten beautifully designed assessments:

• Core IQ Test – numerical, verbal, logic, pattern and spatial reasoning
• Emotional Intelligence – real-life scenarios about empathy and self-control
• Mindset & Mental Strength – growth mindset, resilience and focus
• Self-Belief & Capability – confidence and sense of purpose
• Memory & Focus – memorise-then-answer challenges
• Critical Thinking – spot fallacies, weigh evidence, reason about odds
• Creativity & Problem Solving – lateral-thinking brain-benders
• Leadership Potential – vision, influence and responsibility
• Stress & Calm – how you stay calm, take control and recharge
• Decision Making – judgement, risk and speed in real-life choices

After each test, unlock your result to see your score, ranking, strengths breakdown and a personal 7-day growth plan. Retake tests to track your progress on a beautiful chart, join the community and share your score with friends.

✔ New questions every attempt
✔ Daily brain challenge and brain tip of the day
✔ Progress tracking for every test
✔ No account needed

BQIQ Tester is designed for self-reflection, learning and entertainment. It is not a clinical or professional assessment.

© BQ Sqwad Technologies. All rights reserved.

- **App icon / feature graphic / screenshots:** files listed above.
- **Contact details (Store settings):** email bqsqwadtechnologies@bqsqwad.com. Website optional: https://bqsqwadtechnologies.github.io/privacy-policy-/
- **App category:** Education. Tags: Brain games, Education, Trivia.

### 5. In-app products (Monetize with Play → Products → One-time products / In-app products)
Upload a first build (Internal testing) before products can be created. Create these 10 products, each **Active**, price **US$1.00** (let Play convert to other currencies):

| Product ID | Name | Description | Price |
| --- | --- | --- | --- |
| `unlock_iq` | Unlock Core IQ Test Result | Unlock your full Core IQ Test score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_eq` | Unlock Emotional Intelligence Result | Unlock your full Emotional Intelligence score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_mindset` | Unlock Mindset & Mental Strength Result | Unlock your full Mindset & Mental Strength score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_selfbelief` | Unlock Self-Belief & Capability Result | Unlock your full Self-Belief & Capability score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_memory` | Unlock Memory & Focus Result | Unlock your full Memory & Focus score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_critical` | Unlock Critical Thinking Result | Unlock your full Critical Thinking score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_creativity` | Unlock Creativity & Problem Solving Result | Unlock your full Creativity & Problem Solving score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_leadership` | Unlock Leadership Potential Result | Unlock your full Leadership Potential score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_stress` | Unlock Stress & Calm Result | Unlock your full Stress & Calm score, strengths breakdown and 7-day growth plan. | US$1.00 |
| `unlock_decisions` | Unlock Decision Making Result | Unlock your full Decision Making score, strengths breakdown and 7-day growth plan. | US$1.00 |

The product IDs must match exactly. Each purchase is consumed, so users pay $1 every time they unlock a new result.

### 6. Testing and release
1. Settings → **License testing**: add your Gmail so you can test purchases without being charged.
2. Test and release → **Internal testing** → Create new release → upload the `.aab` → Save → Review → Roll out. Add testers' emails.
3. New personal developer accounts must run **Closed testing with at least 12 testers for 14 days** before Production access.
4. Production → Create new release → upload `.aab` → Release notes: "First release of BQIQ Tester." → Review → Start rollout.

---

## Amazon Appstore (developer.amazon.com)

1. **Apps & Services → My Apps → Add New App → Android**. Title: *BQIQ Tester*. Category: *Education* (sub: *Test Guides* or *Reference*). Customer support email: bqsqwadtechnologies@bqsqwad.com. Privacy policy URL as above.
2. **App authentication key:** in the app's *Upload Your App File* page, download `AppstoreAuthenticationKey.pem`. Add it as GitHub secret **`BQIQ_AMAZON_KEY_PEM`** (paste the whole file content), then run the Release workflow again. In-app purchases on Amazon need this key.
3. **Upload Your App File:** upload `BQIQ-Tester-…-amazon-appstore.apk`. Device support: phones and tablets (Fire tablets supported, minimum Android 7.0). Language: English. Export compliance: tick. DRM: No.
4. **Target audience:** 13+. **Content rating questionnaire:** same answers as Google (no violence, no sexual content, user-generated content: Yes, in-app purchases: Yes). Collects personal information: Yes (optional name and comments). Advertising: No. Location: No.
5. **Appstore details:** same short and full descriptions as Google Play. Icons: 512×512 (`store/icon_512.png`) and 114×114 (resize the same icon). Screenshots: 3–10 from `store/screenshots/`. Feature graphic optional.
6. **In-App Items → Add Single IAP → Consumable**, for each row of the Google table above: SKU = product ID (e.g. `unlock_iq`), title, description, price US$1.00, small icon 114×114 and large icon 512×512 (use the app icon). Submit each item.
7. **Pricing:** Free. Availability: all countries. Submit the app.

To test on a device before publishing, install Amazon **App Tester** and the debug Amazon build (`assembleAmazonDebug`).
