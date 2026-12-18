# CODICE_SEMPLIFICATO

Versione semplificata e leggibile del progetto "gioco dell'oca".
I file originali della consegna in `ESE_JAVA_2026/` e il codice
già presente in `COMPITO FINITO/` **non sono stati modificati**.

Questa cartella contiene:

- la **replica integrale di `ESE_JAVA_2026/`** (sorgenti java,
  javadoc html, css, tavole `.txt`, testo `.pdf`), con una sola
  modifica: in `AnimazioneOca.java` la riga `new NOMEDELLACLASSE(...)`
  è diventata `new GiocoOca(...)`, con un commento che lo segnala;
- i file semplificati del motore: `Casella.java`, `Giocatore.java`
  e `GiocoOca.java` (usa `LeggiOca` della consegna così com'è).

## Cosa cambia rispetto a COMPITO FINITO

- `Casella.java`: un'unica classe con un `enum Tipo` al posto di 9
  file (Casella, CasellaSpeciale, CasellaNormale, ...). Colore,
  effetto e descrizione sono gestiti in un unico `switch`, e la
  factory `creaDaParola(...)` mappa le parole chiave del file ai
  tipi (aggiungere un tipo = una riga in più nella factory).
- `GiocoOca.java`: stessa interfaccia `MotoreOca` della consegna,
  con un unico metodo `controlla()` per gli indici e un unico
  `traguardo()` per l'ultima casella. Come da consegna, si assume
  che la tavola sia ben fatta: nessun controllo sui cicli infiniti.
  La lettura della tavola avviene con `LeggiOca` della consegna.

## Come si compila e si esegue

Tutti i `.java` di questa cartella si compilano insieme:

```
javac CODICE_SEMPLIFICATO/*.java
java AnimazioneOca CODICE_SEMPLIFICATO/oca19.txt Mario Luigi
```
