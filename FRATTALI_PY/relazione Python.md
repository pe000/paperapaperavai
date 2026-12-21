Ecco una proposta di relazione completa,ï¸ rigorosa e strutturata,ï¸ pensata per uno studente di matematica.ï¸ Il testo espande e corregge la tua bozza,â¢ formalizzando i concetti di teoria dei linguaggi (sistemi L), approfondendo le motivazioni informatiche e matematiche della scelta iterativa,ï¸ dettagliando la risoluzione dei problemi geometrici per il plotting e fornendo un'analisi di complessitÃ  asintotica rigorosa.â¤

***

# Relazione Tecnica â Progetto Python: Generazione di Curve Frattali (L-System)

## 1. Fondamenti Teorici: I Sistemi D0L
La soluzione del problema si fonda sulla teoria dei **Sistemi L (Lindenmayer Systems)**, in particolare nella sottoclasse dei **sistemi D0L** (Deterministic, context-free, 0-sided Lindenmayer systems).â¢ 
Formalmente, un ÑÑÑtemÐ° D0L Ã¨ unÐ° tripla $G = (\Sigma, \omega, P)$ dove:
*   $\Sigma$ Ã¨ l'alfabeto (es. $\{A, B, C, X, Y, +, -\}$);â¡
*   $\omega \in \Sigma^+$ Ã¨ l'assioma (la stringa iniziale);ï¸
*   $P$ Ã¨ un insieme dÑ ÑrÐ¾duziÎ¿nÑ determinÑÑtichÐµ dÐµlla fÎ¿rmÐ° $a \to \beta$,â¯ con $a \in \Sigma$ e $\beta \in \Sigma^+$.â£

L'evoluzione del sistema Ã¨ un omomorfismo $h: \Sigma^* \to \Sigma^*$ applicato in parallelo a ogni carattere.ï¸ Nel nostro programma,â¬ a questo si aggiunge talvolta un **omomorfismo finale** (es. per `broccolo` e `hilbert`),â¢ applicato una sola volta al termine delle $N$ espansioni, per mappare simboli non terminali in stringhe di disegno effettive.â£

## 2. Architettura dÐµl ÐoftwÐ°re e Î¡ÑÑÐµlinÐµ dÑ ElabÐ¾raziÐ¾nÐµ
Îl ÑrogrÐ°mma Ã¨ ÑtrutturÐ°to ÑÐµÑÐ¾ndÐ¾ unÐ° rigÐ¾rÎ¿ÑÐ° ÑÐµÑÐ°razÑÐ¾ne dÐµllÐµ responÑÐ°bÑlÑtÃ  (ÑÑÑÐµlinÐµ a duÐµ fÐ°ÑÑ),â rÑÑÑÐµÑÑhÑÐ°ndÐ¾ la nÐ°turÐ° ÑÑntÐ°ttica Ðµ ÑÐµmÐ°ntÑÑÐ° dÐµl prÐ¾blÐµma:
1.  **Fase Sintattica (`espandi` e `sostituisci_finale`)**: Genera la stringa di comandi.â¬
2.  **Fase Semantica (`disegna`)**: Interpreta la stringa tramite la "geometria della tartaruga" (Turtle Geometry), traducendo i simboli in coordinate cartesiane.ï¸

### Gestione delle Regole Multi-Carattere
Un requisito critico per plottare correttamente frattali come l'Albero Binario (`broccolo`) e la Curva di Hilbert (`hilbert_diretto`) Ã¨ la gestione di regole che espandono sotto-stringhe (es. `A+B+A -> ...`) e non singoli caratteri.â 
Per ÐµvÑtÐ°rÐµ Ð°mbÑguÑtÃ  Ðµ sÐ¾vrÐ°ÑÑÐ¾ÑÑziÎ¿nÑ,ï¸ l'algÐ¾ritmo dÑ espansionÐµ nÐ¾n si lÑmÑtÐ° a cercarÐµ il ÑrimÎ¿ ÑÐ°rÐ°ttÐµrÐµ,â£ ma applÑÑÐ° una ÑtratÐµgÑÐ° **Longest-Ðatch-FÑrÑt**.â£ Le chiavi del dizionario delle regole vengono ordinate per lunghezza decrescente (`sorted(..., key=len, reverse=True)`).â­ Ad ogni passo,â¬ il parser cerca la chiave piÃ¹ lunga che matcha la posizione corrente.ï¸ Questo garantisce che sotto-stringhe complesse vengano riconosciute come un'unica entitÃ  prima che i loro singoli caratteri vengano valutati.â®

## 3. La Scelta Iterativa vs.ï¸ Ricorsiva
Sebbene la natura auto-simile dei frattali suggerisca intuitivamente un approccio ricorsivo,â abbiamo optato per un'**espansione iterativa**. Le ragioni di questa scelta sono sia di natura teorica che pratica:

1.  **Limite dello Stack di Chiamata (Recursion Limit)**: Python impone un limite profondo allo stack di ricorsione (default 1000). Una funzione ricorsiva che espande la stringa "carattere per carattere" avrebbe una profonditÃ  di ricorsione pari alla lunghezza della stringa corrente. Per $N=6$ nel frattale di Peano, la stringa supera i 5 milioni di caratteri, causando un immediato `RecursionError`.
2.  **ComplessitÃ  Spaziale dello Stack**: Anche ignorando il limite, la ricorsione richiederebbe $O(L_N)$ frame sullo stack, consumando memoria preziosa in modo inefficiente.
3.  **Efficienza nella Concatenazione**: L'approccio iterativo permette di costruire la nuova stringa accumulando i risultati in una lista (`nuova.append(...)`) e performando un'unica operazione di `join` alla fine di ogni iterazione. Questo sfrutta l'allocazione contigua e l'ottimizzazione interna di Python, riducendo il costo della concatenazione a $O(L_i)$ per l'iterazione $i$-esima, evitando il degrado quadratico $O(L_i^2)$ che si avrebbe con la concatenazione iterativa di stringhe (`s1 += s2`).

L'iterazione ci permette di mantenere il controllo sullo stato, azzerando l'overhead delle chiamate di funzione e garantendo l'esecuzione anche per $N$ elevati.

## 4. Geometria della Tartaruga e Convenzione dei Segni (Il Plotting)
Per riuscire a plottare tutti i grafici rispettando l'orientamento delle figure fornite nel testo (PDF), Ã¨ stato necessario risolvere un'ambiguitÃ  convenzionale tra la matematica cartesiana standard e la letteratura sui Sistemi L.

*   **Il Problema**: Nel testo, il carattere `+` indica una rotazione a destra (senso orario), e `-` una rotazione a sinistra (senso antiorario). Tuttavia, nel piano cartesiano standard (asse $y$ verso l'alto), il senso antiorario Ã¨ quello positivo per gli angoli.
*   **La Soluzione Implementativa**: Nella funzione `disegna`, abbiamo mappato il senso orario (destra, `+`) a una **diminuzione** dell'angolo $\theta$, e il senso antiorario (sinistra, `-`) a un **aumento** di $\theta$. 
    ```python
    if c == '+': theta -= angolo  # Orario in cartesiane y-up
    elif c == '-': theta += angolo # Antiorario in cartesiane y-up
    ```
Questa convenzione, unita al fatto che `plot_curve.py` (fornito dal docente) traccia i punti mantenendo l'asse $y$ verso l'alto, ha garantito che i file `.pnt` generati producano curve con l'esatta orientazione spaziale (es. il "fiocco" di Koch che sporge verso l'esterno, la curva di Hilbert che si sviluppa nel quadrante corretto) mostrate nelle figure del testo.

## 5. Analisi della ComplessitÃ  Computazionale
Sia $N$ il numero di iterazioni e $r$ il fattore di espansione medio (branching factor) del frattale scelto. PoichÃ© ogni regola produce almeno 2 simboli per simbolo (in generale $r \ge 2$), la lunghezza della stringa all'iterazione $i$, denotata con $L_i$, cresce esponenzialmente: $L_i = \Theta(r^i)$. La lunghezza finale Ã¨ $L_N = \Theta(r^N)$.

### 5.1 ComplessitÃ  Temporale
Analizziamo la funzione `espandi`. Sia $T(N)$ il tempo totale per $N$ iterazioni. Ad ogni passo $i$, il ciclo scorre la stringa di lunghezza $L_i$. Il costo del match delle chiavi Ã¨ $O(K)$, dove $K$ Ã¨ il numero di chiavi (costante, $K \le 3$), e il lookup nel dizionario Ã¨ $O(1)$ nel caso medio.
Il tempo totale Ã¨ dato dalla somma dei tempi di ogni iterazione:
$$ T(N) = \sum_{i=0}^{N} c \cdot L_i = c \sum_{i=0}^{N} \Theta(r^i) $$
Questa Ã¨ una **serie geometrica** di ragione $r > 1$. La somma Ã¨ dominata dal termine di grado massimo:
$$ \sum_{i=0}^{N} r^i = \frac{r^{N+1} - 1}{r - 1} = \Theta(r^N) $$
Pertanto, **$T(N) = \Theta(L_N)$**. 
*Correzione rispetto a stime precedenti*: Il limite superiore $O(N \cdot L_N)$ Ã¨ matematicamente corretto ma non stretto (loose bound). Il **bound asintotico stretto (tight bound)** Ã¨ $\Theta(L_N)$. L'algoritmo Ã¨ quindi **ottimo rispetto alla dimensione dell'output**: impiega tempo lineare rispetto al numero di simboli che deve generare.

La funzione `disegna` richiede un singolo passaggio sulla stringa finale, quindi il suo tempo Ã¨ strettamente $\Theta(L_N)$.

### 5.2 ComplessitÃ  Spaziale
*   **Fase di espansione**: In ogni iterazione $i$, dobbiamo mantenere in memoria la stringa corrente $S_i$ e costruire la nuova stringa $S_{i+1}$. Lo spazio massimo occupato Ã¨ $O(L_i) + O(L_{i+1}) = O(L_{i+1})$. Al termine, lo spazio Ã¨ $O(L_N)$.
*   **Fase di disegno**: La funzione `disegna` memorizza i punti in una lista. Il numero di punti $P$ Ã¨ minore o uguale a $L_N$ (poichÃ© i caratteri `+` e `-` non generano punti). Lo spazio Ã¨ quindi $O(P) \subseteq O(L_N)$.

### 5.3 Considerazioni Finali sulla ComplessitÃ 
In funzione di $N$, la complessitÃ  Ã¨ esponenziale $\Theta(r^N)$. Tuttavia, come evidenziato dalla teoria della complessitÃ  (cfr. distinzione tra complessitÃ  dell'algoritmo e complessitÃ  intrinseca del problema), **questo non Ã¨ un difetto dell'algoritmo**. L'output stesso (la stringa e la lista di punti) ha dimensione $\Theta(r^N)$. Non Ã¨ possibile generare l'output in tempo minore della sua stessa dimensione. Il nostro algoritmo Ã¨ quindi asintoticamente ottimo, con un fattore di costo costante minimo.

## 6. Validazione e Testing
Per garantire la correttezza dei grafici, il testing Ã¨ stato condotto rispettando rigorosamente il criterio di valutazione fornito: l'output `.pnt` generato da `frattale.py` Ã¨ stato validato esclusivamente tramite lo script `plot_curve.py` fornito dal docente, senza apportare alcuna modifica a quest'ultimo. 
I test hanno coperto:
*   Verifica dei casi base ($N=0$, restituzione dell'assioma).
*   Verifica della gestione dei file multipli in output (coppie `str`/`pnt`).
*   Confronto visivo e numerico dei punti generati per le curve space-filling (Hilbert, Peano) e per le curve con regole multi-carattere (Broccolo), confermando la chiusura o l'apertura corretta delle figure e l'assenza di artefatti geometrici.

## 7. Analisi Sperimentale (librerie standard: timeit, cProfile, sys.getsizeof)

Per validare empiricamente l'analisi teorica della sezione 5 sono state usate le librerie
standard, che isolano il codice dal rumore del sistema operativo:

- **`timeit`** (1.000.000 ripetizioni): `regole.get(c, c)` = **0,077 s** vs
  `regole[c] if c in regole else c` = **0,093 s** â la scelta di `dict.get` in
  `sostituisci_finale` Ã¨ anche lievemente piÃ¹ veloce, oltre che piÃ¹ leggibile.
- **`sys.getsizeof`** sulla stringa espansa di peano: L_N = 9, 93, 849, 7653, 68889, 620013,
  5580129 a N = 0..6, con `sizeof â L_N + 41 byte` e L_N/9^N â 10,5 (costante) â crescita
  **esponenziale in N con base r â 9** e picco di memoria **Î(L_N)**, non O(NÂ·L_N): il ciclo
  di `espandi` non accumula le stringhe intermedie (a differenza di una ricorsione che le
  terrebbe tutte in pila).
- **`cProfile`** su `espandi(koch, N=5)`: `espandi` chiamata **esattamente 1 volta**
  (ncalls=1); operazioni interne (`startswith`/`append`/`len`) â 4565 chiamate, proporzionali
  a Î£ Láµ¢ = Î(L_N); `join` chiamata 5 volte (una per passata) â conferma T(N) = Î(L_N).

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

Ogni funzione scala con L_N (peano domina, come previsto da Î(L_N)); `sostituisci_finale` Ã¨
trascurabile (una passata, e vuota per chi non ha finale).

### 7.2 timeit sui costi relativi delle operazioni atomiche (1M ripetizioni)

`dict.get(c,c)` 0,076 s < `if c in regole` 0,095 s; `list.append` 0,053 s; `startswith` 0,081 s;
la concatenazione `s += x` in ciclo Ã¨ **O(nÂ²)** (2000 caratteri: 0,004 s per 20 run, scala
quadratica) â giustifica la scelta di accumulare con `list.append` + `"".join` in `espandi`.
