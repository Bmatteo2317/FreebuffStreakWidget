# Freebuff Streak - widget Android

App Android minimale con un widget per la schermata Home.
Il widget mostra la tua streak di Freebuff.

Il numero vive sul telefono (nessuna rete, nessun token, nessun account).

## Come ottenere l'APK

1. Apri la pagina delle release:
   https://github.com/Bmatteo2317/FreebuffStreakWidget/releases/tag/apk-latest
2. Scarica il file `app-debug.apk` sul telefono.
3. Apri il file scaricato.
4. Se Android lo chiede, abilita "Installa da origini sconosciute" per il browser o il gestore file usato.
5. Installa l'app.

## Come usare il widget

1. Apri l'app "Freebuff Streak" una volta.
2. Tocca "Fatto oggi" per registrare il primo giorno.
3. Tieni premuto su uno spazio vuoto della schermata Home.
4. Tocca "Widget" (o "Widget e scorciatoie").
5. Cerca "Freebuff Streak" e trascinalo sulla schermata Home.
6. Tocca il widget per aprire l'app.

## Come funziona la streak

- Tocca "Fatto oggi" una volta al giorno.
- Se ieri era fatto, la streak aumenta di 1.
- Se oggi è già fatto, il pulsante non cambia il numero.
- Se passa più di un giorno, la streak torna a 0.
- Il widget mostra il numero se l'ultimo giorno è oggi o ieri (con la scritta "fai oggi").
- Altrimenti mostra 0.
- Il record si aggiorna da solo.
- WorkManager aggiorna il widget ogni 15 minuti.

## Limiti

- Android aggiorna i widget al massimo ogni 15 minuti.
- L'app non è su Google Play: va installata dall'APK.
