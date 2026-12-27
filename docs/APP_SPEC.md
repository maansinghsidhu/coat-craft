# CoatCraft (`coat-craft`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #60 of 150 (Wave 2 · Position #30/30)
- **Package ID:** `com.northfield.coatcraft`
- **Google Play Title (`<= 30` chars):** `CoatCraft: Mini Paint Tracker`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `coat-craft-mu7s7`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `coat-craft`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#coat-craft`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Cross-brand miniature paint inventory, ΔE2000 equivalent matcher, layered recipe cards & army tracker.
- **Competitor Gap Verified:** paintRack, BrushForge, and PaintVault draw repeated Play Store & Reddit complaints for barcode scan failures on new paint ranges, inaccurate manufacturer hex swatches with no manual calibration override, and tight free-tier caps on saved recipes and hobby projects.
- **Primary ASO Keyword:** `miniature paint tracker app`
- **Secondary ASO Keywords:** `citadel vallejo paint converter`, `wargaming hobby paint inventory`, `miniature painting recipe tracker`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Matrix Grid & Recipe Drawer Workbench**
- **Design Archetype:** Tabletop Hobby Bench & Swatch-Matrix Ledger
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F2ED` · Dark Surface: `#16191D`
  - Primary Accent: `#C67D30` · Secondary Accent: `#3E7B86`
- **Typography Pairing:** Bricolage Grotesque (Display) + Inter (Body) + JetBrains Mono (Paint Codes & Ratios) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Split swatch-comparison Delta-E wheel + interactive vertical layered-coat stack (drag-reorderable primer/base/wash/glaze chips)
- **Native Android Superpower:** Glance Home Screen Army-Backlog Progress Widget & App Shortcut for instant in-store "Do I Own This Paint?" lookup
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline CIE ΔE2000 perceptual color-distance matcher across Citadel, Vallejo, Army Painter Fanatic/Speedpaint, AK 3rd Gen, and Pro Acryl; pot stock state machine (Full/Low/Empty/Wishlist); multi-step primer→base→wash→drybrush→highlight recipe DAG; and squad model-count progress rollups.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline cross-brand paint database with ΔE2000 equivalent finder & manual swatch calibration (zero login)
- Unlimited paint pot inventory tracking (Owned, Low, Wishlist) with quick shop-list filter
- Complete Layered Recipe Card builder (Primer, Base, Shade, Highlight, Technical) for active army project
- Batch unit progress counter & shareable text/CSV paint shopping list and recipe cards

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`coatcraft_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`coatcraft_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`coatcraft_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash Rack-Photo Paint Importer & Owned-Inventory Scheme Generator
- Cloud backup & cross-device bench/store sync via Google Sign-In & Firestore
- Print/shareable illustrated PDF Army Painting Guide & complete inventory CSV/JSON backup ZIP
- Multi-army pile-of-shame velocity analytics, custom mix-ratio formulas, and brand-to-brand conversion matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Paint-Scheme & Pot-Shelf Importer: identifies paint brands/names from a photo of a hobbyist's paint rack or suggests step-by-step tabletop paint recipes from a reference miniature photo using only paints already marked Owned in inventory.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`paint_inventory`, `custom_swatches`, `paint_recipes`, `army_projects`, `unit_batches`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-coatcraft-crossbrand-match.yaml`
- `.maestro/02-coatcraft-recipe-stack.yaml`
- `.maestro/03-coatcraft-army-batch-progress.yaml`
