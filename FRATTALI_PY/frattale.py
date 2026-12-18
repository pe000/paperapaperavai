#!/usr/bin/env python3
"""
Generatore di curve frattali (grammatica L-system).

Uso:
  python frattale.py <nome_frattale> <N> <string|pnt> <file_output>

  <nome_frattale>  chiave del dizionario FRATTALI qui sotto
  <N>              numero di iterazioni (espansioni)
  string <file>    scrive la stringa di simboli dopo N espansioni
  pnt <file>       scrive i punti della curva (formato pnt: x<TAB>y per riga),
                   visualizzabile con plot_curve.py / gnuplot / PlotCurve.java

Senza argomenti stampa le istruzioni.

Convenzione dei segni: '+' ruota a destra (orario), '-' a sinistra,
come nel testo. Il file pnt usa coordinate cartesiane (y verso l'alto);
i visualizzatori forniti (plot_curve.py, PlotCurve.java) disegnano con
y verso il basso, quindi a schermo la curva appare con la stessa
orientazione delle figure del testo.
"""

import sys
import math

# nome frattale -> (angolo in gradi, assioma, regole, sostituzione_finale)
# regole: dizionario che puo' avere chiavi multi-carattere (match più lungo)
# sostituzione_finale: dizionario applicato una sola volta dopo le N espansioni
# (angolo, curva iniziale e regole degli esempi: dal testo dell'esercitazione)
FRATTALI = {
    "koch":         (60, "+A++A++A", {"A": "A-A++A-A"}, {}),                # fiocco di neve di Koch
    "koch_aperta":  (60, "A",         {"A": "A-A++A-A"}, {}),                # curva di Koch aperta
    "drago":        (45, "A-C-B",     {"A": "A-C-BB",
                                       "B": "A+C+BC",
                                       "C": "C"}, {}),                       # dragone (C non si espande)
    "albero":       (45, "X",         {"X": "+BXXB+B", "B": "BB"},           # albero binario:
                                      {"X": "A--A"}),                        #   dopo N espansioni X -> A--A
    "gosper":       (60, "A",         {"A": "A-B--B+A++AA+B",
                                       "B": "+A-BB--B-A++A+B"}, {}),         # flusso di Gosper
    "sierpinski":   (120, "A-B-A",    {"A": "AA",
                                       "B": "B-A+B+A-B"}, {}),               # contorno del gasket di Sierpinski
    "hilbert":      (90, "Y",         {"X": "+Y+CX",
                                       "C": "XC+Y+Y",
                                       "Y": "-X-CY+C+YC-X"}, {}),            # curva di Hilbert (convenzione X/Y del testo)
    "peano":        (90, "A+C+B-C-A", {"A+C+B-C-A": "A+C+B-C-A"+"CB-C-A+C+B"+"C"+"A+C+B-C-A"+"B",
                                       "B-C-A+C+B": "CA+C+B-C-A"+"CB-C-A+C+B"+"C",
                                       "C": "C"}, {}),                       # curva di Peano (regole multi-carattere)
}


def espandi(stringa, regole, n):
    """Espande la stringa n volte: sostituzione parallela delle regole.

    Le regole possono avere chiavi multi-carattere: a ogni passo si
    cerca la chiave più lunga che matcha in posizione corrente.
    """
    chiavi = sorted(regole.keys(), key=len, reverse=True)
    for _ in range(n):
        nuova = []
        i = 0
        while i < len(stringa):
            for k in chiavi:
                if stringa.startswith(k, i):
                    nuova.append(regole[k])
                    i += len(k)
                    break
            else:
                nuova.append(stringa[i])  # nessun match: copia il carattere
                i += 1
        stringa = "".join(nuova)
    return stringa


def sostituisci_finale(stringa, regole):
    """Applica una sostituzione di simboli (una passata, senza ricorsione)."""
    if not regole:
        return stringa
    return "".join(regole.get(c, c) for c in stringa)


def disegna(stringa, angolo_gradi):
    """Interpreta la stringa con una tartaruga e ritorna la lista dei punti (x, y).

    + gira a destra dell'angolo, - a sinistra, una lettera maiuscola
    disegna un segmento unitario nella direzione corrente.
    """
    angolo = math.radians(angolo_gradi)
    x, y = 0.0, 0.0          # punto iniziale
    theta = 0.0              # direzione iniziale: asse x
    punti = [(x, y)]
    for c in stringa:
        if c == '+':
            theta += angolo
        elif c == '-':
            theta -= angolo
        else:                # lettera: segmento unitario nella direzione corrente
            x += math.cos(theta)
            y += math.sin(theta)
            punti.append((x, y))
    return punti


def stampa_istruzioni():
    print("Uso: python frattale.py <nome_frattale> <N> <string|pnt> <file_output>")
    print("Frattali disponibili: " + ", ".join(sorted(FRATTALI)))
    print("  N = numero di iterazioni")
    print("  string <file> = scrive la stringa di simboli dopo N espansioni")
    print("  pnt <file>    = scrive i punti della curva (x<TAB>y per riga)")


def main():
    if len(sys.argv) != 5:
        stampa_istruzioni()
        sys.exit(1)

    nome, n_str, spec, file_out = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]

    if nome not in FRATTALI:
        print("Errore: frattale sconosciuto:", nome)
        stampa_istruzioni()
        sys.exit(1)
    try:
        n = int(n_str)
    except ValueError:
        print("Errore: N deve essere un intero, non:", n_str)
        sys.exit(1)
    if n < 0:
        print("Errore: N deve essere non negativo")
        sys.exit(1)
    if spec not in ("string", "pnt"):
        print("Errore: la specifica di output deve essere 'string' oppure 'pnt'")
        stampa_istruzioni()
        sys.exit(1)

    angolo, assioma, regole, finale = FRATTALI[nome]
    curva = espandi(assioma, regole, n)
    curva = sostituisci_finale(curva, finale)

    with open(file_out, "w") as f:
        if spec == "string":
            f.write(curva + "\n")
            print(f"Scritta stringa di {len(curva)} simboli in {file_out}")
        else:  # pnt
            punti = disegna(curva, angolo)
            for x, y in punti:
                f.write(f"{x}\t{y}\n")
            print(f"Scritti {len(punti)} punti in {file_out}")


if __name__ == "__main__":
    main()
