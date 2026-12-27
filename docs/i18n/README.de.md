# CoatCraft — Miniaturenfarben-Tracker & ΔE2000 Werkbank

**CoatCraft** (`com.northfield.coatcraft`) ist eine offline-fähige Inventar-App für Miniaturenfarben, ein CIE ΔE2000 markenübergreifender Farbabgleicher, ein Ersteller von Schichtrezepten und ein Armee-Backlog-Tracker, entwickelt mit Kotlin, Jetpack Compose und Material 3.

## Highlights
- **Offline CIE ΔE2000 markenübergreifender Abgleicher:** Sofortige perzeptuelle Äquivalente zwischen **Citadel**, **Vallejo**, **Army Painter Fanatic/Speedpaint**, **AK 3rd Gen** und **Pro Acryl** mit manueller Hex-Farbmuster-Kalibrierung.
- **Matrix-Raster & Rezept-Werkbank:** Verfolge volle / wenige / leere / Wunschlisten-Farbtöpfe, baue Schicht-Stacks von Grundierung bis Akzent und exportiere Einkaufslisten & CSVs.
- **Armee-Backlog-Tracker & Glance Widget:** Verfolge grundierte, basierte, schattierte und fertige Modellanzahlen pro Trupp mit einem Startbildschirm-Widget und der Verknüpfung *"Besitze ich?"*.
- **CoatCraft Pro (Google Play Billing v8):** Schaltet den Gemini 2.5 Flash Regalfoto-Importer & Schema-Berater, optionalen Google + Firestore Cloud-Sync, Mischformeln, bebilderte PDF-Armeeanleitungen und vollständige Backup-ZIPs frei.

## Datenschutz & Architektur
- **100% Offline-Kern:** Keine Werbung, kein Anmeldezwang und vollständige lokale Room + DataStore Persistenz.
- **Aus Quelltext bauen:**
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- **Datenschutzerklärung:** [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md)
