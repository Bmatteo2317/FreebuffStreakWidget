# Freebuff Streak - widget Android

App Android con widget per la schermata Home.
Gestisce quattro streak giornaliere: Freebuff, Palestra, Play Games, Push.

La streak Freebuff viene letta da sola dal tuo account Freebuff (come faceva l'app web).
La streak Push viene letta da sola dall'app Push-up (i giorni in cui hai fatto almeno una flessione).
Palestra e Play Games si segnano a mano con "Fatto oggi".
I dati restano sul telefono.

## Collegare Freebuff (una volta sola)

1. Apri l'app e tocca "Collega Freebuff" nella card Freebuff.
2. Si apre il browser sulla pagina di accesso di Freebuff. Conferma l'accesso.
3. Torna nell'app: la streak compare da sola.

Da quel momento la streak Freebuff si aggiorna da sola:
- all'apertura dell'app;
- ogni 15 minuti in background;
- quando tocchi "Aggiorna" nella card Freebuff.

Per Freebuff l'app parla solo con `freebuff.com` (accesso) e `www.codebuff.com` (dati streak).
Il token di accesso resta sul telefono. Non serve inserire numeri a mano.
Se l'accesso scade, la card mostra "Collega Freebuff" e basta rifare il collegamento.

## Collegare Push-up

Push-up non chiede un accesso: l'app legge i giorni dal tuo Push-up Tracker.

1. Apri l'app Push-up (https://push-up-sigma.vercel.app) sul telefono.
2. Se l'avevi già usata, aspetta qualche secondo: gli allenamenti salvati sul telefono vanno online da soli.
3. Nell'app delle streak tocca "Aggiorna" nella card Push.

Da quel momento la streak Push si aggiorna da sola:
- all'apertura dell'app;
- ogni 15 minuti in background;
- quando tocchi "Aggiorna" nella card Push.

La streak Push conta i giorni con almeno una flessione, quelli segnati nel sito e quelli arrivati dal watch.
L'app parla anche con `push-up-sigma.vercel.app` (solo lettura dei giorni fatti).
Se la card dice "Nessun allenamento online", apri l'app Push-up, tocca "Salva" dopo una serie e poi "Aggiorna".

## Come ottenere l'APK

1. Apri la pagina delle release:
   https://github.com/Bmatteo2317/FreebuffStreakWidget/releases/tag/apk-latest
2. Scarica il file `app-debug.apk` sul telefono.
3. Apri il file scaricato.
4. Se Android lo chiede, abilita "Installa da origini sconosciute".
5. Installa l'app.

## Come usare

1. Apri l'app.
2. Collega Freebuff (una volta sola) e controlla la card Push (vedi sopra).
3. Per Palestra e Play Games tocca "Fatto oggi".
4. Tieni premuto sulla schermata Home → Widget → scegli uno dei widget:
   - Freebuff Streak
   - Palestra Streak
   - Play Games Streak
   - Push Streak
   - Tutte le streak (Freebuff, Palestra, Play Games, Push in una riga)
5. Trascina il widget sulla schermata Home.
6. Tocca il widget per aprire l'app.

## Icona dell'app

L'icona cambia in base alla giornata:

- Icona normale (fiore arancione su fondo scuro): oggi non hai ancora segnato nessuna streak.
- Icona "fatta" (spunta bianca su cerchio verde): oggi hai segnato almeno una streak.

Quando segni "Fatto oggi" o arriva una streak automatica, l'icona diventa quella "fatta".
Il giorno dopo torna normale se non segni nessuna streak.
Il cambio icona passa dal launcher del telefono: può servire qualche secondo.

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

- Android aggiorna i widget, la streak Freebuff e la streak Push al massimo ogni 15 minuti.
- Palestra e Play Games non hanno un servizio esterno: restano manuali.
- Se non apri mai l'app Push-up, gli allenamenti restano solo nel browser del telefono e la card Push non li vede.
- Senza internet la streak Freebuff mostra l'ultimo dato letto.
- L'app non è su Google Play: va installata dall'APK.
