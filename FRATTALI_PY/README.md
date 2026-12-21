# FRATTALI_PY

Programma Python per generare curve frattali (L-system) dell'esercitazione Python 2026.

## Uso

```
python3 frattale.py <nome_frattale> <N> <str|pnt> <file> [<str|pnt> <file> ...]
```

- `nome_frattale`: una delle chiavi del dizionario `FRATTALI` in `frattale.py` (`koch`, `drago`, `broccolo`, `broccolo_aperto`, `gosper`, `sierpinski`, `hilbert`, `peano`)
- `N`: numero di iterazioni (espansioni); con `N=0` si ottiene la curva iniziale
- `str <file>`: scrive l'angolo di riferimento in gradi sulla prima riga e la stringa di simboli dopo N espansioni sulla seconda riga
- `pnt <file>`: scrive i punti della curva (formato `x<TAB>y` per riga)

Senza argomenti stampa le istruzioni. Dopo `N` sono ammessi 2 oppure 4 argomenti: una coppia `str`/`pnt` + file, oppure entrambe le specifiche `str` e `pnt` insieme.

## Visualizzare la curva

```
python3 frattale.py koch 5 pnt neve.txt
python3 plot_curve.py neve.txt
```

## Regola per i test

Per testare i frattali si deve usare **solo** `plot_curve.py`:

```
python3 plot_curve.py <file.pnt>
```

`plot_curve.py` ÃÂ¨ il file allegato alla consegna e deve rimanere **identico** a quello
allegato (non modificarlo): ÃÂ¨ il criterio con cui si verifica che l'output `pnt`
di `frattale.py` sia corretto. Non usare altri script di plot.
