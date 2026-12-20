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

## Verifica

`javac` su tutti i sorgenti (13 classi); partite automatiche complete via `MotoreOca` su
`oca19.txt` e `oca62.txt` con vincitore esattamente al traguardo (N+1); GUI `AnimazioneOca`
avviata senza errori.
