# CODICE_SEMPLIFICATO

Versione semplificata e leggibile del progetto "gioco dell'oca".
I file originali della consegna in `ESE_JAVA_2026/` e il codice
gia' presente in `COMPITO FINITO/` **non sono stati modificati**.

Questa cartella contiene:

- la **replica integrale di `ESE_JAVA_2026/`** (sorgenti java,
  javadoc html, css, tavole `.txt`, testo `.pdf`), con una sola
  modifica: in `AnimazioneOca.java` la riga `new NOMEDELLACLASSE(...)`
  e' diventata `new GiocoOca(...)`, con un commento che lo segnala;
- i file semplificati del motore: `Casella.java`, `Giocatore.java`,
  `LeggiTavola.java`, `GiocoOca.java` e `ControlloCicli.java`.

## Cosa cambia rispetto a COMPITO FINITO

- `Casella.java`: un'unica classe con un `enum Tipo` al posto di 9
  file (Casella, CasellaSpeciale, CasellaNormale, ...). Colore,
  effetto e descrizione sono gestiti in un unico `switch`, e la
  factory `creaDaParola(...)` mappa le parole chiave del file ai
  tipi (aggiungere un tipo = una riga in più nella factory).
- `LeggiTavola.java`: lettura del file in un solo metodo statico che
  ritorna direttamente l'array delle caselle, al posto della classe
  interna `Terna` e dello scorrimento distruttivo
  `ancora()/quiIndice()/avanti()` di `LeggiOca`.
- `ProtezioneCicli.java` + `ControlloCicli.java`: **protezione opzionale**
  contro i cicli infiniti (un "di piu'", non essenziale). La consegna
  assume che la tavola non abbia cicli, e `GiocoOca` di default non
  usa nessuna protezione: funziona lo stesso anche se
  `ControlloCicli.java` viene eliminato. Per attivarla basta:
  `g.setProtezioneCicli(new ControlloCicli());` — tiene l'insieme
  degli stati (casella, dado) gia' visti nel turno e ferma il turno
  se uno si ripete (per esempio AVANTI 8 / INDIETRO 8, o il rimbalzo
  dal traguardo su una casella RADDOPPIA gia' visitata).
- `GiocoOca.java`: stessa interfaccia `MotoreOca` della consegna,
  con un unico metodo `controlla()` per gli indici e un unico
  `traguardo()` per l'ultima casella.

## Come si compila e si esegue

Tutti i `.java` di questa cartella si compilano insieme:

```
javac CODICE_SEMPLIFICATO/*.java
java AnimazioneOca CODICE_SEMPLIFICATO/oca19.txt Mario Luigi
```
