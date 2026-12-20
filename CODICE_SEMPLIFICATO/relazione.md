# Relazione â Progetto Java (CODICE_SEMPLIFICATO, Gioco dell'Oca)

## Scelte implementative

Nel codice di partenza (`COMPITO FINITO`) il modello a caselle usa 9 file con gerarchia di
ereditarietÃ  (`Casella`, `CasellaSpeciale`, `CasellaNormale`, `CasellaAvanti`,
`CasellaIndietro`, `CasellaRaddoppia`, `CasellaRitira`, `CasellaPartenza`, `CasellaTraguardo`):
poco leggibile e costoso da estendere (un tipo nuovo = una classe nuova).

Nella versione semplificata:

- **`Casella.java` unica classe** con `enum Tipo` e un unico `switch` per colore, effetto e
  descrizione; la factory `creaDaParola(...)` mappa le parole chiave del file ai tipi
  (un tipo nuovo = una riga in piÃ¹ nella factory).
- **`GiocoOca.java`** implementa `MotoreOca` con un solo metodo di controllo indici
  (`controlla`) e un solo `traguardo()`; la tavola Ã¨ un array di `Casella`.
- **Riusato, non riscritto**: `LeggiOca`, `ParoleChiave`, `Spostamento`, `TavolaOca` restano
  quelli della consegna; in `AnimazioneOca` cambia una sola riga
  (`new NOMEDELLACLASSE(...)` â `new GiocoOca(...)`), segnalata con un commento.
- **Assunzione mantenuta**: tavola "ben fatta" (niente controllo sui cicli infiniti), come
  richiesto dal testo.

## Cosa fa ogni classe

File **semplificati** (scritti da noi):

- **`Casella.java`** â una casella della tavola: indice (0=partenza, 1..N, N+1=traguardo), `enum Tipo`
  (PARTENZA, NORMALE, AVANTI, INDIETRO, RADDOPPIA, RITIRA, TRAGUARDO), argomento (per AVANTI/INDIETRO),
  colore. La factory `creaDaParola(indice, parola, argomento)` costruisce la casella speciale dal file;
  `effetto()` e `descrizione()` sono due `switch` sul tipo. Un tipo nuovo = una voce di enum + un caso di switch.
- **`Giocatore.java`** â il giocatore: nome, colore del segnalino, `posizione` (indice casella corrente),
  con getter e `setPosizione`.
- **`GiocoOca.java`** â il **motore**: implementa `MotoreOca`. Il costruttore legge la tavola con `LeggiOca`
  e riempe un `Casella[]` (normali di default, speciali dalla factory) piÃ¹ i due `Giocatore` in partenza.
  Poi: `tiraDado()` (memorizza `ultimoDado`), `calcolaSpostamento(q)` (avanti/indietro con rimbalzo al
  traguardo, restituisce uno `Spostamento`), `eseguiSpostamento(dest)`, `guardaCasella()`, `effettoCasella()`,
  `fineTurno()`, `cambiaTurno()`, `fineGioco()`, `vincitore()`, piÃ¹ le query su caselle/giocatori/turno.

File **della consegna, riusati senza modifiche** (salvo la riga in AnimazioneOca):

- **`MotoreOca.java`** â interfaccia (il contratto col GUI): i metodi che il motore deve implementare.
- **`ParoleChiave.java`** â interfaccia con le costanti stringa delle parole chiave del file (`CASELLE OCA`, `AVANTI`, â¦, `FINE`).
- **`LeggiOca.java`** â legge e controlla il file della tavola, poi lo scorre: `numeroCaselle()`, `ancora()`, `quiIndice()`, `quiTipo()`, `quiArgomento()`, `avanti()`.
- **`Spostamento.java`** â oggetto con tre int pubblici `avanti`, `indietro`, `arrivo` (una funzione Java non puÃ² tornare 3 valori).
- **`TavolaOca.java`** â disegna la tavola di gioco nella finestra.
- **`AnimazioneOca.java`** â GUI e `main`: gestisce i bottoni delle 4 fasi e chiama il motore; unica modifica: `gioco = new GiocoOca(nomeFile, nomeG1, nomeG2)`.

## Valutazione della complessitÃ  (notazione delle dispense)

Input: N = numero di caselle della tavola, S = numero di caselle speciali lette da file.

- **Lettura della tavola** (`LeggiOca`, riusata): T = O(N + S), S(n) = O(N) per l'array delle caselle.
- **Un turno di gioco**: `tiraDado` O(1); `calcolaSpostamento` O(1) (rimbalzo al traguardo in
  O(1)); `eseguiSpostamento` O(1); `guardaCasella`/`effettoCasella` O(1) (switch sul tipo).
  La catena di effetti di caselle speciali Ã¨ O(1) per casella speciale raggiunta; con la
  tavola ben fatto (assunto) non ci sono cicli, quindi il turno termina.
- **Intera partita**: al piÃ¹ O(N) spostamenti netti verso il traguardo piÃ¹ le caselle
  speciali incontrate â T(partita) = O(N + S) nel caso peggiore, S(partita) = O(N).

Tutte le operazioni sono O(1) o O(N): **complessitÃ  polinomiale (lineare) in N**,
spazio lineare. La semplificazione non ha cambiato la complessitÃ  asintotica rispetto alla
versione a 9 classi: cambia solo la costante (meno oggetti, meno dispatch dinamico), a favore
della leggibilitÃ .

## Considerazioni sull'estensibilitÃ 

Ridurre 9 classi a 1 classe + `enum` + `switch` **non rende piÃ¹ difficile** inventare nuovi
effetti: basta aggiungere una voce all'`enum Tipo`, un caso negli `switch` di `effetto()`/
`descrizione()`/colore e una riga nella factory `creaDaParola` â tutto nello stesso file,
senza toccare la logica del motore. Ã piÃ¹ facile che creare una nuova classe in una gerarchia.

Il prezzo, in generale, Ã¨ il *open-closed principle*: con lo `switch` si **modifica codice
esistente** (ogni metodo che fa switch sul tipo), mentre con il polimorfismo una nuova classe
sovrascrive i metodi e non si tocca nulla di esistente. Con un insieme di tipi piccolo e
stabile (come qui: 7 tipi) lo switch Ã¨ vantaggioso (compattezza, nessun dispatch dinamico);
con tanti tipi che cambiano spesso il polimorfismo scala meglio. Da notare che un effetto
nuovo richiede comunque una nuova parola chiave nel formato del file di input, a prescindere
dall'implementazione.

## Verifica

`javac` su tutti i sorgenti (13 classi); partite automatiche complete via `MotoreOca` su
`oca19.txt` e `oca62.txt` con vincitore esattamente al traguardo (N+1); GUI `AnimazioneOca`
avviata senza errori.
