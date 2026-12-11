# Freebuff Streak - widget Android

App Android con widget per la schermata Home.
Gestisce tre streak giornaliere: Freebuff, Palestra, Play Games.

Il numero vive sul telefono (nessuna rete, nessun token, nessun account).

## Come ottenere l'APK

1. Apri la pagina delle release:
   https://github.com/Bmatteo2317/FreebuffStreakWidget/releases/tag/apk-latest
2. Scarica il file `app-debug.apk` sul telefono.
3. Apri il file scaricato.
4. Se Android lo chiede, abilita "Installa da origini sconosciute".
5. Installa l'app.

## Come usare

1. Apri l'app.
2. Per ogni streak tocca "Fatto oggi".
3. Tieni premuto sulla schermata Home → Widget → scegli uno dei widget:
   - Freebuff Streak
   - Palestra Streak
   - Play Games Streak
   - Tutte le streak
4. Trascina il widget sulla schermata Home.
5. Tocca il widget per aprire l'app.

## Promemoria

Ogni streak ha un interruttore "Promemoria" e un orario.
Se quel giorno non è segnato, il telefono manda una notifica locale.
Il permesso delle notifiche viene chiesto solo quando accendi il primo interruttore.

## Come funziona la streak

- Tocca "Fatto oggi" una volta al giorno.
- Se ieri era fatto, la streak sale di 1.
- Se passa più di un giorno, la streak torna a 0 ("streak persa, riparti oggi").
- Il widget mostra il numero se l'ultimo giorno è oggi o ieri (con "fai oggi"), altrimenti 0.
- Puoi cambiare il nome di una streak con "Modifica".
- WorkManager aggiorna i widget ogni 15 minuti.

## Limiti

- Android aggiorna i widget al massimo ogni 15 minuti.
- L'app non è su Google Play: va installata dall'APK.
