# CoatCraft — Rastreador de Pinturas para Miniaturas y Banco ΔE2000

**CoatCraft** (`com.northfield.coatcraft`) es un inventario de pintura para miniaturas offline, comparador de equivalencias entre marcas CIE ΔE2000, creador de recetas por capas y rastreador de backlog de ejército construido con Kotlin, Jetpack Compose y Material 3.

## Destacados
- **Comparador CIE ΔE2000 offline entre marcas:** Equivalencias perceptuales instantáneas entre **Citadel**, **Vallejo**, **Army Painter Fanatic/Speedpaint**, **AK 3rd Gen** y **Pro Acryl**, con calibración manual de muestras hex.
- **Banco con matriz en cuadrícula y recetas:** Rastrea botes Llenos / Bajos / Vacíos / en Deseos, construye pilas de capas desde la imprimación hasta la luz y exporta listas de compras y CSVs seguros.
- **Rastreador de ejército y widget Glance:** Rastrea recuentos de modelos Imprimados, con Capa base, Sombreados y Terminados por escuadra con un Widget de pantalla de inicio y acceso directo *"¿Tengo esta?"*.
- **CoatCraft Pro (Google Play Billing v8):** Desbloquea el importador de estantes por foto de Gemini 2.5 Flash y asesor de esquemas, sincronización opcional en la nube con Google + Firestore, fórmulas de mezcla, Guías PDF ilustradas y ZIPs de respaldo completos.

## Privacidad y Arquitectura
- **Núcleo 100% offline:** Sin anuncios, sin inicio de sesión obligatorio y persistencia local Room + DataStore completa.
- **Compilar desde el código fuente:**
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- **Política de Privacidad:** [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md)
