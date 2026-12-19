# FRATTALI_PY

Programma Python per generare curve frattali (L-system) dell'esercitazione Python 2026.

## Uso

```
python3 frattale.py <nome_frattale> <N> <str|pnt> <file> [<str|pnt> <file> ...]
```

- `nome_frattale`: una delle chiavi del dizionario `FRATTALI` in `frattale.py` (`koch`, `koch_aperta`, `drago`, `albero`, `gosper`, `sierpinski`, `hilbert`, `peano`)
- `N`: numero di iterazioni (espansioni); con `N=0` si ottiene la curva iniziale
- `str <file>`: scrive l'angolo di riferimento in gradi sulla prima riga e la stringa di simboli dopo N espansioni sulla seconda riga
- `pnt <file>`: scrive i punti della curva (formato `x<TAB>y` per riga)

Senza argomenti stampa le istruzioni. Dopo `N` sono ammesse una o più coppie `str`/`pnt` + file di output.

## Visualizzare la curva

```
python3 frattale.py koch 5 pnt neve.txt
python3 plot_curve.py neve.txt     # visualizzatore matplotlib fornito con la consegna
```

`plot_curve.py` è il file fornito con l'esercitazione (invariato).
