# Relazione â Progetto Python (FRATTALI_PY)

## La sintassi del frattale

La soluzione del problema Ã¨ essenzialmente di natura sintattica e semantica, la parte
geometrica era giÃ  risolta dai due programmi ausiliari di plotting. Ogni simbolo presente
negli assiomi, nelle regole di espansione e la scelta dell'angolo ha un significato
inequivocabile che determina il passo successivo. L'aspetto ricorsivo puÃ² essere colto a
prescindere dalla figura che disegna, poichÃ© l'espansione consiste nella sostituzione di
simboli con stringhe contenenti i medesimi simboli che, a loro volta, sono oggetto di
sostituzione: formalmente Ã¨ un sistema D0L (grammatica deterministica, parallela, context-free
nel senso di Lindenmayer) con alfabeto Î£ = {A, B, C, X, Y, +, -}, assioma Ï, produzioni
deterministiche e, per broccolo/hilbert, un omomorfismo finale applicato una volta.

### La scelta iterativa

Sebbene il problema potesse essere risolto con una funzione ricorsiva che rifletteva la
struttura della figura da disegnare, abbiamo scelto l'iterazione, che presenta un netto
vantaggio computazionale (cfr. dispense di teoria, Â§2.2 ricorrenze): a ogni passo la nuova
stringa si costruisce con un ciclo di costo lineare nella lunghezza corrente, senza chiamate
ricorsive. Il costo totale Ã¨ quindi O(N Â· |S_N|) e non dipende dal *recursion limit* di Python.
Per N=6 il frattale di Peano arriva a 5,6 milioni di simboli: una sostituzione ricorsiva
"per carattere" avrebbe profonditÃ  pari alla lunghezza della stringa e andrebbe in stack
overflow, mentre il ciclo la gestisce senza problemi.

### Architettura a due fasi

Il programma separa espansione (`espandi`, stringa â stringa) e interpretazione (`disegna`,
stringa â punti). Ã la stessa pipe della consegna: la fase `str` scrive la stringa su file,
la fase `pnt` ne fa il plot con `plot_curve.py`. Le regole con chiavi multi-carattere
(`X` in broccolo, `X`/`Y` in hilbert, `A+B+A`/`A-B-A` in hilbert_diretto) sono gestite cercando
a ogni passo la chiave piÃ¹ lunga che matcha:

```python
sorted(..., key=len, reverse=True)
```

La sostituzione finale (`X â A--A`, `X/Y â AÂ±BÂ±A`) Ã¨ una sola passata non ricorsiva
(`sostituisci_finale`, con `regole.get(c, c)` che lascia invariati i simboli senza regola).

### Scelte fatte

- Solo i frattali delle figure della consegna (fig. 2â8) piÃ¹ le varianti previste dal testo
  (broccolo_aperto, hilbert_diretto), con la sintassi degli assiomi esattamente come nelle immagini.
- Dizionario `FRATTALI` come tabella dati `(angolo, assioma, regole, finale)`: aggiungere un
  frattale Ã¨ una riga, non codice. Nessuna classe: i dizionari (hash) danno lookup O(1) nel caso medio.
- Convenzione dei segni: `+` = orario = Î¸ che diminuisce in cartesiane, per far combaciare i
  `.pnt` con le figure del testo.
- Annotazioni di tipo (`var: tipo`, `def f(...) -> tipo`): solo metadati, output `.pnt`
  byte-identici prima/dopo.
- Verifica: plot solo con `plot_curve.py` (identico all'allegato), confronto pannello per
  pannello con le fig. 2â8.

## Valutazione della complessitÃ  (notazione delle dispense)

Prendiamo come dimensione dell'input il numero N di espansioni e poniamo L_N = |S_N|.
Ogni regola produce almeno 2 simboli per simbolo, quindi L_{i+1} â¤ rÂ·L_i con r â¥ 2
(koch r=4, gosper r=7, peano r=9): L_N = Î(r^N).

- **`espandi`**: ricorrenza T(i) = cÂ·L_i + T(iâ1), con L_i = Î(r^i) â T(N) = Î(Î£ L_i) = Î(L_N)
  (somma geometrica). **Tempo: Î(L_N)**, cioÃ¨ lineare nella dimensione dell'output
  (nel worst bound O(NÂ·L_N)). Per posizione il match delle chiavi costa O(K), K = numero di
  chiavi (â¤ 3), e il lookup nel dizionario Ã¨ O(1) nel caso medio (hash). **Spazio: S(N) = O(L_N)**
  (stringa corrente + nuova).
- **`sostituisci_finale`**: una passata, T = O(L_N), S = O(L_N).
- **`disegna`**: una passata, T = O(L_N); **spazio S = O(P)**, P = numero di punti (P â¤ L_N).

**Osservazione chiave** (cfr. dispense: polinomiale vs esponenziale): in funzione di N la
complessitÃ  Ã¨ esponenziale, Î(r^N), ma non Ã¨ un difetto dell'algoritmo: l'output stesso
(stringa e curva) ha dimensione Î(r^N). Il nostro algoritmo Ã¨ **ottimo: lineare nell'output**,
con fattore di costo costante. Esempio: peano N=6 â 5,6Â·10â¶ simboli e 3,2Â·10â¶ punti in ~1 s.
