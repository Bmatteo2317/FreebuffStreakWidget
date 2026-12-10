# Freebuff Streak - widget Android

App Android minimale che aggiunge un widget alla schermata Home.
Il widget mostra la tua streak di Freebuff e la aggiorna ogni 15 minuti.

## Come compilarla

1. Apri questa cartella con **Android Studio** (versione recente).
2. Aspetta il sync di Gradle (scarica le dipendenze).
3. Menu Build -> Build Bundle(s) / APK(s) -> Build APK(s).
4. Android Studio crea l'APK in `app/build/outputs/apk/debug/`.
5. Copia l'APK sul telefono (email, cavo, Drive) e aprilo per installarlo.
   - Se Android chiede, abilita "Installa da origini sconosciute" per il browser o il gestore file usato.

## Come aggiungere il widget

1. Apri l'app una volta (mostra un messaggio e si chiude).
2. Tieni premuto su uno spazio vuoto della schermata Home.
3. Tocca "Widget" (o "Widget e scorciatoie").
4. Cerca "Freebuff Streak" e trascinalo sulla schermata Home.

## Nota importante: il token

Il widget legge `https://streakfreebuff.vercel.app/api/streak`.
Senza un token l'API risponde con un errore e il widget mostra 0.

Per farlo funzionare:

1. Apri il sito Freebuff e copia il tuo token (oppure usa quello salvato nel browser).
2. Vai su Vercel -> progetto Streak_Freebuff -> Settings -> Environment Variables.
3. Aggiungi `FREEBUFF_TOKEN` con il valore del token.
4. Redistribuisci (Deployments -> Redeploy).

Dopo questo passo il widget mostra il numero vero.

## Limiti

- Il telefono deve avere connessione internet per aggiornare.
- Android aggiorna i widget al massimo ogni 15 minuti.
- Questa app non è su Google Play: va installata dall'APK.
