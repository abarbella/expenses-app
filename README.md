# Expenses — Minimalist Pixel Expense Tracker (Android)

App Android nativa (Kotlin + Jetpack Compose + SQLite locale) progettata per il tracking spese offline, con estetica dark monocromatica pixel-matrix e precaricata con le 13 spese di dicembre 2026 (€ 165,58).

## Funzionalità
- **Schermata Expenses**: totale di oggi, totale mensile, elenco spese raggruppato per giorno con totali giornalieri e divisori puntinati. Tocca una spesa per modificarla o eliminarla.
- **Schermata Add**: tastierino numerico integrato, 6 categorie (`FOOD`, `SHOP`, `TRAVEL`, `BILLS`, `FUN`, `OTHER`), nota opzionale, selettore `TODAY / YESTERDAY` (tieni premuto `YESTERDAY` per scegliere una data precedente).
- **Schermata Month**: navigazione tra i mesi, totale speso, grafico a barre giornaliero interattivo, ripartizione per categoria, budget mensile opzionale ed esportazione CSV.
- **100% Locale**: tutti i dati restano salvati solo sul telefono in SQLite (`Kept on this phone only.`).

## Build APK con GitHub Actions
1. Carica il contenuto di questo progetto in una repository GitHub (anche privata).
2. Apri la scheda **Actions** su GitHub.
3. Attendi il completamento del workflow **Build Android APK** (oppure avvialo manualmente con **Run workflow**).
4. Scarica l'artifact **Expenses-APK**, estrai `app-debug.apk` e installalo sul telefono Android.
