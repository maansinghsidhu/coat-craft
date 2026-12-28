# CoatCraft — Rastreador de Tintas para Miniaturas e Bancada ΔE2000

**CoatCraft** (`com.northfield.coatcraft`) é um inventário offline de tintas para miniaturas, comparador de equivalências entre marcas CIE ΔE2000, criador de receitas em camadas e rastreador de backlog de exército construído com Kotlin, Jetpack Compose e Material 3.

## Destaques
- **Comparador CIE ΔE2000 offline entre marcas:** Equivalências perceptuais instantâneas entre **Citadel**, **Vallejo**, **Army Painter Fanatic/Speedpaint**, **AK 3rd Gen** e **Pro Acryl**, com calibração manual de amostras hex.
- **Bancada com matriz em grade e receitas:** Rastreie potes Cheios / Baixos / Vazios / na Wishlist, monte pilhas de camadas do primer à luz e exporte listas de compras e CSVs seguros.
- **Rastreador de exército e widget Glance:** Rastreie contagens de modelos Primed, com Base, Sombreados e Finalizados por esquadrão com um Widget de tela inicial e atalho *"Tenho esta?"*.
- **CoatCraft Pro (Google Play Billing v8):** Desbloqueia o importador de expositores por foto do Gemini 2.5 Flash e assessor de esquemas, sincronização opcional na nuvem com Google + Firestore, fórmulas de mistura, Guias PDF ilustrados e ZIPs de backup completos.

## Privacidade e Arquitetura
- **Núcleo 100% offline:** Sem anúncios, sem login obrigatório e persistência local Room + DataStore completa.
- **Compilar a partir do código-fonte:**
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- **Política de Privacidade:** [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md)
