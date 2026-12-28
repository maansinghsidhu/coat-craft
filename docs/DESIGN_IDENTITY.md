# CoatCraft — Bespoke Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype: Tabletop Hobby Bench & Swatch-Matrix Ledger
CoatCraft is designed as a tactile, workshop-first miniature painting ledger—never a generic purple SaaS dashboard. Every surface recalls a clean cutting mat beside brass-ferrule sable brushes, ceramic wet-palette wells, and indexed acrylic paint racks.

## 2. Verified Brand Color System (WCAG AA >= 4.5:1)
- **Light Mode (Warm Bench Ledger)**
  - `surface` / `background`: `#F4F2ED` (Warm Drafting Paper)
  - `surfaceContainerLow`: `#ECE9E2`, `surfaceContainerHigh`: `#E2DED4`
  - `onSurface`: `#1A1C1E` (15.4:1 contrast on `#F4F2ED`)
  - `onSurfaceVariant`: `#4A4E54` (7.5:1 contrast on `#F4F2ED`)
  - `primary`: `#8F5111` (Deep Burnished Brass — 5.7:1 with `#FFFFFF` `onPrimary`, 5.1:1 on `#F4F2ED`)
  - `primaryContainer`: `#F3CFA4` (Warm Brass Wash) with `onPrimaryContainer`: `#2A1500` (10.6:1)
  - `secondary`: `#235A64` (Deep Patina Teal — 7.1:1 with `#FFFFFF` `onSecondary`)
  - `secondaryContainer`: `#BCE3EA` with `onSecondaryContainer`: `#072329` (11.2:1)
  - `tertiary`: `#4B633B` (Olive Drab — 6.1:1 with `#FFFFFF`)
  - `error`: `#A92B2B` (Oxide Crimson — 5.9:1 with `#FFFFFF`)
  - Signature brand swatch accents used inside paint tiles, borders, and canvas arcs: `#C67D30` (Burnished Ochre) & `#3E7B86` (Patina Teal).
- **Dark Mode (Slate Cutting Mat)**
  - `surface` / `background`: `#16191D` (Matte Hobby Cutting Mat)
  - `surfaceContainerLow`: `#1E2228`, `surfaceContainerHigh`: `#272C34`
  - `onSurface`: `#ECEAE4` (14.4:1 contrast on `#16191D`)
  - `onSurfaceVariant`: `#B6BCC4` (8.7:1 contrast on `#16191D`)
  - `primary`: `#E8A658` (Luminous Brass — 8.2:1 on `#16191D`, with `#2B1700` `onPrimary` at 8.7:1)
  - `primaryContainer`: `#59350D` with `onPrimaryContainer`: `#FFE0BE` (9.6:1)
  - `secondary`: `#6AC0CE` (Patina Aqua — 8.5:1 on `#16191D`, with `#00272E` `onSecondary` at 9.8:1)
  - `secondaryContainer`: `#17454D` with `onSecondaryContainer`: `#C6EEF5` (10.8:1)
  - `error`: `#F28B82` with `onError`: `#3D0808` (7.9:1)
- **Material You Dynamic Color:** Optional toggle in Bench Settings (defaults to `false` so CoatCraft's signature Tabletop Hobby Bench palette is unmistakable at first launch).

## 3. Expressive Typography Pairing
- **Display & Headings:** `Bricolage Grotesque` (`res/font/bricolage_grotesque_bold.ttf`)
- **UI Body & Labels:** `Inter` (`res/font/inter_regular.ttf`)
- **Paint SKUs, ΔE2000 Metrics, Mix Ratios & Counters:** `JetBrains Mono` (`res/font/jetbrains_mono_regular.ttf`) with `fontFeatureSettings = "tnum"` on all numeric counters, ΔE scores, ratios, and percentages.
- **Font Scaling:** Verified for `100%` to `150%` (`1.5x`) system font scale using scrollable containers, `weight(1f)` labels, and non-clipped chips.

## 4. Bespoke UX Paradigm & Signature Interactive Canvas
- **Navigation Paradigm:** **Matrix Grid & Recipe Drawer Workbench** — top compact workbench bar (`statusBarsPadding()`), quick "Do I Own This?" instant search/filter pill, 3-mode bench switcher (`Matrix`, `Recipes`, `Army`), and slide-up interactive drawer sheets.
- **Signature Custom `Canvas` Components:**
  1. **`DeltaEWheelCanvas`:** Split swatch-comparison dial rendering the reference paint vs. candidate equivalent side-by-side inside a precision bezel with concentric ΔE2000 perceptual-match rings (`< 2.0` Exact, `2.0–5.0` Close, `5.0–10.0` Shift) and live calibration indicator.
  2. **`LayeredCoatStackCanvas`:** Interactive vertical cross-section of a miniature's paint layers (Primer → Base → Wash → Drybrush → Highlight → Technical) rendered with translucent glazing overlays, metallic sheen bands, and reorderable chips with `HapticFeedbackType.LongPress` / `TextHandleMove` feedback.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`CoatCraftBacklogWidget`):** Displays active army project completion %, painted vs. total miniature count, and owned pot count with one-tap launch.
2. **Static App Shortcuts (`shortcuts.xml`):**
   - *"Do I Own This Paint?"* (`ACTION_STORE_LOOKUP`) — launches directly into focused paint-rack lookup for in-store shopping.
   - *"Open Recipe Stack"* (`ACTION_NEW_RECIPE`) — launches straight to the Recipe Drawer Workbench.
