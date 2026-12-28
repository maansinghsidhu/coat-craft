# CoatCraft — Miniature Paint Tracker & ΔE2000 Workbench

**CoatCraft** (`com.northfield.coatcraft`) is an offline-first miniature painting inventory, CIE ΔE2000 cross-brand paint equivalent matcher, layered recipe stack builder, and army backlog tracker built with Kotlin, Jetpack Compose, and Material 3.

## Highlights
- **Offline CIE ΔE2000 Cross-Brand Matcher:** Instant perceptual equivalents across **Citadel**, **Vallejo**, **Army Painter Fanatic/Speedpaint**, **AK 3rd Gen**, and **Pro Acryl**, with manual hex swatch calibration.
- **Matrix Grid & Recipe Drawer Workbench:** Track Full / Low / Empty / Wishlist paint pots, build primer-to-highlight coat stacks with visual strata preview, and export shareable shopping lists & formula-safe CSVs.
- **Army Backlog Tracker & Glance Widget:** Track Primed, Basecoated, Shaded, and Finished model counts per squad with a live Home Screen Glance Widget and *"Do I Own This?"* App Shortcut.
- **CoatCraft Pro (Google Play Billing v8):** Unlocks Gemini 2.5 Flash rack-photo importer & owned-paint scheme advisor, optional Google + Firestore cloud sync, mix ratio formulas, illustrated PDF Army Painting Guides, and full CSV/JSON backup ZIPs.

## Privacy & Architecture
- **100% Offline Core:** Zero ads, zero forced login, and full local Room + DataStore persistence.
- **Build from Source:**
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- **Privacy Policy:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
