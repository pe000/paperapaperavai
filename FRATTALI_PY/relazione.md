## Progetto Python

### La Sintassi del frattale

La soluzione del problema Ã¨ essenzialmente di natura sintattica e semantica, la parte geometrica era giÃ  risolta dai due programmi ausiliari di plotting. Ogni simbolo presente negli assiomi, nelle regole di espansione e la scelta dell'angolo ha un significato inequivocabile che determina il passo successivo. L'aspetto ricorsivo puÃ² essere colto a prescindere dalla figura che disegna, poichÃ© l'espansione consiste nella sostituzione di simboli con stringhe contenenti i medesimi simboli che, a loro volta, sono oggetto di sostituzione determinando l'evoluzione della stringa fino al crash del calcolatore, a prescindere dalle sue prestazioni. Volendo essere pragmatici, da un punto di vista grafico, una soluzione sarebbe uno pseudo-plot, ovvero lo svuotamento nella RAM di ciÃ² che non appare piÃ¹ sullo schermo e una regola di troncamento della stringa da sinistra.

Sebbene il problema potesse essere risolto con una funzione ricorsiva che rifletteva la struttura della figura da disegnare, abbiamo scelto l'iterazione che presenta un notevole vantaggio computazionale.

### La scelta iterativa

La scelta dell'iterazione presenta un vantaggio computazionale: a ogni passo la nuova stringa si costruisce con un ciclo di costo lineare nella lunghezza corrente, senza chiamate ricorsive. Il costo totale Ã¨ quindi $O(N \cdot |S_N|)$ e non dipende dal *recursion limit* di Python. Per $N=6$ il frattale di Peano arriva a 5,6 milioni di simboli: una sostituzione ricorsiva "per carattere" avrebbe profonditÃ  pari alla lunghezza della stringa e andrebbe in stack overflow, mentre il ciclo la gestisce senza problemi. La ricorsione resta equivalente in potere espressivo, ma qui Ã¨ solo piÃ¹ costosa in termini di spazio e tempo.

### Architettura a due fasi

Il programma separa espansione (`espandi`, stringa â stringa) e interpretazione (`disegna`, stringa â punti). Ã la stessa pipe della consegna: la fase `str` scrive la stringa su file, la fase `pnt` ne fa il plot con `plot_curve.py`. Le regole con chiavi multi-carattere (`X` in broccolo, `X`/`Y` in hilbert) sono gestite cercando a ogni passo la chiave piÃ¹ lunga â quello che potremmo chiamare un sintagma valido nel linguaggio dei frattali:

```python
sorted(..., key=len, reverse=True)
```

La sostituzione finale (`X â A--A` ecc.) Ã¨ una sola passata (`sostituisci_finale`), con `regole.get(c, c)` che lascia invariati i simboli senza regola.

### Scelte fatte

- Abbiamo scelto di non usare oggetti/classi, i dizionari sono piÃ¹ efficienti per le regole di sostituzione.
- **Dizionario `FRATTALI` come tabella dati**: `(angolo, assioma, regole, finale)`; aggiungere un frattale Ã¨ una riga, non codice.
- **Convenzione dei segni**: `+` = orario = Î¸ che diminuisce in cartesiane (y verso l'alto), scelta per far combaciare i `.pnt` con le figure del testo (Peano scende verso y negative, snowflake con gobbe verso l'esterno).
- **Annotazioni di tipo** (`var: tipo`, `def f(...) -> tipo`) su funzioni e variabili: sono solo metadati, verificate con `py_compile` e output `.pnt` byte-identici prima/dopo.
- **Solo i 7 frattali delle figure della consegna** (fig. 2â8: koch, drago, broccolo + variante broccolo_aperto, gosper, sierpinski, hilbert + variante hilbert_diretto, peano), con la sintassi degli assiomi esattamente come nelle immagini.
- **Verifica**: tutti i frattali plottati solo con `plot_curve.py` (identico all'allegato) e confrontati pannello per pannello con le fig. 2â8 della dispensa.

### Valutazione della complessitÃ 

Sia $L_N = |S_N|$ la lunghezza della stringa dopo N espansioni. Ogni regola produce almeno 2 simboli per simbolo sostituito, quindi $L_N = \Theta(r^N)$ con $r \ge 2$ (koch $r=4$, gosper $r=7$, peano $r=9$).

- `espandi`: l'iterazione i-esima scandisce $L_i$ simboli e ne costruisce $L_{i+1}$; a ogni posizione il match delle chiavi costa O(K), K = numero di chiavi (â¤ 3). Costo totale $\Theta(\sum_{i=0}^{N} L_i) = \Theta(L_N)$ (somma geometrica) â **lineare nella dimensione dell'output** (nel worst bound $O(N \cdot L_N)$). Memoria $O(L_N)$.
- `sostituisci_finale`: una passata, $O(L_N)$.
- `disegna`: una passata sulla stringa, $O(L_N)$ tempo, $O(P)$ memoria con P = numero di punti (P â¤ L_N).

In funzione di N la complessitÃ  Ã¨ esponenziale, $L_N = \Theta(r^N)$, ma Ã¨ inevitabile: l'output stesso (stringa e curva) ha quella dimensione. L'algoritmo Ã¨ quindi ottimo: **lineare nell'output, O(1) extra** oltre all'output. Esempio: peano N=6 â 5,6Â·10â¶ simboli e 3,2Â·10â¶ punti in ~1 s.
