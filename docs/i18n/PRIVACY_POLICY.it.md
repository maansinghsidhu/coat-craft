# Politica sulla Privacy — CoatCraft

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**ID Pacchetto:** `com.northfield.coatcraft`

## 1. Privacy Local-First
CoatCraft funziona al 100% offline senza richiedere la creazione di un account. Il tuo inventario di colori, gli esadecimali calibrati dei campioni, le ricette a strati e i conteggi delle squadre dell'esercito sono memorizzati localmente sul tuo dispositivo tramite Android Room e DataStore.

## 2. Sincronizzazione Cloud Opzionale e Accesso Google (Pro)
Se scegli di effettuare l'accesso con Google all'interno delle Impostazioni del Banco, CoatCraft utilizza Google Credential Manager e Firebase Authentication isolata per tenant (`fleet-03-maani` / `coat-craft-mu7s7`) esclusivamente per associare il tuo backup al tuo ID account e memorizzare i record del tuo banco in Cloud Firestore (`coat-craft`). Puoi disconnettere l'account o interrompere la sincronizzazione in qualsiasi momento.

## 3. Fotocamera Opzionale e Consulente IA Gemini (Pro)
CoatCraft richiede il permesso `android.permission.CAMERA` solo quando tocchi **Scatta foto** all'interno del Consulente Colori opzionale Gemini 2.5 Flash per analizzare una rastrelliera di colori o una foto di riferimento per miniature. Le foto vengono elaborate esclusivamente su tua esplicita azione e non vengono mai raccolte in background o utilizzate per scopi pubblicitari.

## 4. Google Play Billing
Gli abbonamenti e gli sblocchi Pro una tantum vengono elaborati in modo sicuro da Google Play Billing. Northfield Software LTD non raccoglie né memorizza i numeri di carte di pagamento.

## 5. Contatti e Cancellazione dei Dati
Per richiedere la cancellazione dei record sincronizzati sul cloud opzionale o per domande sulla privacy, contatta **maanindersinghsidhu@gmail.com** (`Northfield Software LTD, 89 Queens Head Road, Birmingham, UK`).
