# Relazione Tecnica â Progetto Python: Generazione di Curve Frattali (L-System)

## 1. Fondamenti Teorici: i Sistemi D0L

La soluzione del problema si fonda sulla teoria dei Sistemi L (Lindenmayer Systems), in
particolare sulla sottoclasse dei sistemi **D0L** (Deterministic, context-free, Lindenmayer).
Formalmente, un sistema D0L Ã¨ una tripla $G = (\Sigma, \omega, P)$ dove:

- $\Sigma$ Ã¨ l'alfabeto (es. $A, B, C, X, Y, +, -$);
- $\omega \in \Sigma^+$ Ã¨ l'assioma (la stringa iniziale);
- $P$ Ã¨ un insieme di produzioni deterministiche della forma $a \to \beta$, con $a \in \Sigma$ e $\beta \in \Sigma^+$.

L'evoluzione del sistema Ã¨ un omomorfismo $h : \Sigma^* \to \Sigma^*$ applicato **in parallelo**
a ogni carattere. Nel nostro programma, a questo si aggiunge sometimes un **omomorfismo finale**
(es. per broccolo e hilbert), applicato una sola volta al termine delle $N$ espansioni, per mappare
i simboli non terminali nelle stringhe di disegno effettive.

## 2. Architettura del Software e Pipeline di Elaborazione

Il programma Ã¨ strutturato secondo una rigorosa separazione delle responsabilitÃ  (pipeline a due fasi),
separando la natura sintattica e semantica del problema:

- **Fase Sintattica** (`espandi` e `sostituisci_finale`): genera la stringa di comandi.
- **Fase Semantica** (`disegna`): interpreta la stringa tramite la "geometria della tartaruga"
  (Turtle Geometry), traducendo i simboli in coordinate cartesiane.

### Gestione delle Regole Multi-Carattere

Un requisito critico per plottare correttamente frattali come il broccolo  Per
evitare ambiguitÃ  e sovrapposizioni, l'algoritmo di espansione applica una strategia
**Longest-Match-First**: le chiavi del dizionario delle regole vengono ordinate per lunghezza
decrescente (`sorted(..., key=len, reverse=True)`). A ogni passo il parser cerca la chiave piÃ¹
lunga che matcha la posizione corrente, garantendo che sotto-stringhe complesse vengano
riconosciute come un'unica entitÃ  prima che i loro singoli caratteri vengano valutati.

## 3. La Scelta Iterativa vs. Ricorsiva

Sebbene la natura auto-simile dei frattali suggerisca intuitivamente un approccio ricorsivo, abbiamo
optato per un'espansione iterativa. Le ragioni sono sia teoriche che pratiche:

- **Limite dello stack di chiamata (recursion limit)**: Python impone un limite (default 1000). Una
  funzione ricorsiva che espande la stringa "carattere per carattere" avrebbe profonditÃ  pari alla
  lunghezza della stringa: per $N=6$ in Peano la stringa supera i 5 milioni di caratteri â
  `RecursionError` immediato.
- **ComplessitÃ  spaziale dello stack**: anche ignorando il limite, la ricorsione richiederebbe
  $O(L_N)$ frame sullo stack, consumando memoria in modo inefficiente.
- **Efficienza nella concatenazione**: l'approccio iterativo costruisce la nuova stringa accumulando
  i risultati in una lista (`nuova.append(...)`) con un'unica `join` a fine iterazione: costo
  $O(L_i)$ per l'iterazione $i$-esima, evitando il degrado quadratico $O(L_i^2)$ della
  concatenazione iterativa di stringhe (`s1 += s2`).

L'iterazione mantiene il controllo sullo stato, azzerando l'overhead delle chiamate di funzione e
garantendo l'esecuzione anche per $N$ elevati.

## 4. Geometria della Tartaruga e Convenzione dei Segni (il Plotting)

Per plottare tutti i grafici rispettando l'orientamento delle figure del testo (PDF) va risolta
un'ambiguitÃ  convenzionale tra matematica cartesiana standard e letteratura sugli L-system.

**Il problema**: nel testo, `+` indica rotazione a destra (senso orario), `-` a sinistra
(antiorario). Nel piano cartesiano standard (asse $y$ verso l'alto) perÃ² il senso antiorario Ã¨
quello positivo per gli angoli.

**La soluzione**: in `disegna` il senso orario (`+`) Ã¨ mappato a una *diminuzione* di $\theta$,
l'antiÂ­orario (`-`) a un aumento:

```python
if c == '+':   theta -= angolo   # orario in cartesiane y-up
elif c == '-': theta += angolo   # antiorario in cartesiane y-up
```

Questa convenzione, unita al fatto che `plot_curve.py` (fornito dal docente) traccia con asse $y$
verso l'alto, garantisce che i file `.pnt` producano curve con l'orientamento spaziale esatto delle
figure del testo (fiocco di Koch che sporge verso l'esterno, Hilbert nel quadrante corretto).

## 5. Analisi della ComplessitÃ  Computazionale

Sia $N$ il numero di iterazioni e $r$ il fattore di espansione (branching factor). PoichÃ© ogni
regola produce almeno 2 simboli per simbolo ($r \ge 2$), la lunghezza all'iterazione $i$ Ã¨
$L_i = \Theta(r^i)$ e la lunghezza finale Ã¨ $L_N = \Theta(r^N)$.

### 5.1 ComplessitÃ  temporale

Sia $T(N)$ il tempo totale di `espandi` per $N$ iterazioni. Al passo $i$ il ciclo scorre una stringa
di lunghezza $L_i$; il match delle chiavi costa $O(K)$ con $K$ = numero di chiavi (costante,
$K \le 3$), e il lookup nel dizionario Ã¨ $O(1)$ nel caso medio. Quindi:

$$T(N) = \sum_{i=0}^{N} c \cdot L_i = c \sum_{i=0}^{N} \Theta(r^i)$$

Ã una serie geometrica di ragione $r > 1$, dominata dall'ultimo termine:
$\sum_{i=0}^{N} r^i = \frac{r^{N+1}-1}{r-1} = \Theta(r^N)$, pertanto $T(N) = \Theta(L_N)$.

*Correzione rispetto a stime precedenti*: il bound $O(N \cdot L_N)$ Ã¨ corretto ma non stretto (loose);
il bound stretto Ã¨ $\Theta(L_N)$. L'algoritmo Ã¨ **ottimo rispetto alla dimensione dell'output**: tempo
lineare nel numero di simboli da generare.

`disegna` richiede un singolo passaggio sulla stringa finale: tempo $\Theta(L_N)$.

### 5.2 ComplessitÃ  spaziale

- **Fase di espansione**: a ogni iterazione teniamo la stringa corrente $S_i$ e costruiamo
  $S_{i+1}$: spazio massimo $O(L_i) + O(L_{i+1}) = O(L_{i+1})$; al termine $O(L_N)$.
- **Fase di disegno**: `disegna` memorizza i punti in una lista; il numero di punti $P \le L_N$
  (i caratteri `+`/`-` non generano punti), quindi spazio $O(P) \subseteq O(L_N)$.

### 5.3 Considerazioni finali sulla complessitÃ 

In funzione di $N$ la complessitÃ  Ã¨ esponenziale, $\Theta(r^N)$. Tuttavia, come evidenziato dalla
teoria della complessitÃ  (distinzione tra complessitÃ  dell'algoritmo e complessitÃ  intrinseca del
problema), questo non Ã¨ un difetto: l'output stesso (stringa e lista di punti) ha dimensione
$\Theta(r^N)$, e non si puÃ² generare output in tempo minore della sua dimensione. L'algoritmo Ã¨
quindi asintoticamente ottimo, con fattore di costo costante minimo.

## 6. Validazione e Testing

Il testing rispetta rigorosamente il criterio di valutazione: l'output `.pnt` di `frattale.py` Ã¨
validato **esclusivamente** tramite `plot_curve.py` fornito dal docente, senza modificarlo. I test
hanno coperto:

- casi base ($N=0$, restituzione dell'assioma);
- gestione dei file multipli in output (coppie `str`/`pnt`);
- confronto visivo e numerico dei punti per le curve space-filling (Hilbert, Peano) e per le curve
  con regole multi-carattere (broccolo), confermando chiusura/apertura corretta delle figure e
  assenza di artefatti geometrici.

## 7. Analisi Sperimentale (librerie standard: timeit, cProfile, sys.getsizeof)

Per validare empiricamente l'analisi teorica della sezione 5 sono state usate le librerie standard,
che isolano il codice dal rumore del sistema operativo:

- **timeit** (1.000.000 ripetizioni): `regole.get(c, c)` = **0,077 s** vs
  `regole[c] if c in regole else c` = **0,093 s** â la scelta di `dict.get` in `sostituisci_finale`
  Ã¨ anche lievemente piÃ¹ veloce, oltre che piÃ¹ leggibile.
- **sys.getsizeof** sulla stringa espansa di peano: $L_N$ = 9, 93, 849, 7653, 68889, 620013, 5580129
  a $N = 0..6$, con `sizeof â L_N + 41 byte` e $L_N/9^N \to 10{,}5$ (costante) â crescita
  **esponenziale in N con base r â 9** e picco di memoria $\Theta(L_N)$, non $O(N \cdot L_N)$:
  il ciclo di `espandi` non accumula le stringhe intermedie (a differenza di una ricorsione che le
  terrebbe tutte in pila).
- **cProfile** su `espandi(koch, N=5)`: `espandi` chiamata **esattamente 1 volta** (ncalls=1);
  operazioni interne (`startswith`/`append`/`len`) â 4565 chiamate, proporzionali a
  $\sum L_i = \Theta(L_N)$; `join` chiamata 5 volte (una per passata) â conferma $T(N) = \Theta(L_N)$.

### 7.1 cProfile su tutte le funzioni, per ogni frattale (N=4)

Tempi propri (tottime, s) della pipeline `espandi â sostituisci_finale â disegna`:

| frattale | L_N | espandi | sostituisci_finale | disegna | punti |
|---|---:|---:|---:|---:|---:|
| koch | 2392 | 0.0010 | 0.0000 | 0.0010 | 1025 |
| drago | 125 | 0.0000 | 0.0000 | 0.0000 | 64 |
| broccolo | 632 | 0.0010 | 0.0000 | 0.0000 | 385 |
| gosper | 5601 | 0.0010 | 0.0000 | 0.0030 | 2402 |
| sierpinski | 405 | 0.0000 | 0.0000 | 0.0000 | 244 |
| hilbert | 2045 | 0.0010 | 0.0000 | 0.0010 | 1024 |
| peano | 68889 | 0.0150 | 0.0000 | 0.0530 | 39366 |

Ogni funzione scala con $L_N$ (peano domina, come previsto da $\Theta(L_N)$); `sostituisci_finale`
Ã¨ trascurabile (una passata, e vuota per chi non ha finale).

### 7.2 timeit sui costi relativi delle operazioni atomiche (1M ripetizioni)

`dict.get(c,c)` 0,076 s < `if c in regole` 0,095 s; `list.append` 0,053 s; `startswith` 0,081 s;
la concatenazione `s += x` in ciclo Ã¨ **O(nÂ²)** (2000 caratteri: 0,004 s per 20 run, scala
quadratica) â giustifica la scelta di accumulare con `list.append` + `"".join` in `espandi`.
