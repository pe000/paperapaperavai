# !/usr/bin/env python3

"""
Generatore di curve frattali (grammatica L-system).

Uso:
  python frattale.py <nome_frattale> <N> <str|pnt> <file> [<str|pnt> <file> ...]

  <nome_frattale>  chiave del dizionario FRATTALI qui sotto
  
  <N>              numero di iterazioni (espansioni)
  
  str <file>       scrive l'angolo di riferimento in gradi sulla prima riga
                   e la stringa di simboli dopo N espansioni sulla seconda
                   
  pnt <file>       scrive i punti della curva (formato pnt: x<TAB>y per riga),
                   visualizzabile con plot_curve.py / gnuplot / PlotCurve.java

Senza argomenti stampa le istruzioni.
Dopo <N> sono ammesse una o piÃÂ¹ coppie <str|pnt> <file>.

Convenzione dei segni: '+' ruota a destra (senso orario), '-' a sinistra,
come nel testo. In coordinate cartesiane (y verso l'alto) il senso orario
corrisponde a theta che diminuisce di ciclo in ciclo, quindi nel file pnt le curve 
hanno la stessa orientazione dei dati delle figure del testo.
"""

import sys
import math

# nome frattale -> (angolo in gradi, assioma, regole, sostituzione_finale)
# regole: dizionario che puo' avere chiavi multi-carattere (match piÃÂ¹ lungo)
# sostituzione_finale: dizionario applicato una sola volta dopo le N espansioni
# (angolo, curva iniziale e regole)

FRATTALI: dict[str, tuple[int, str, dict[str, str], dict[str, str]]] = {
    "koch": (60, "+A++A++A++A+", {"A": "A-A++A-A"}, {}),

    "drago": (45, "A-C-B", {
        "A": "A-C-B",
        "B": "A+C+B",
        "C": "C"
    }, {}),

    # versione "lunga" del testo: assioma XXXX = A--AA--AA--AA--A (quadrato,
    # figura 4); la curva risulta chiusa (frattale chiuso)
    # BROCCOLO
    "albero": (45, "XXXX", {
        "X": "+BXXB+",
        "B": "BB"
    }, {"X": "A--A"}),

    # variante "corta" della fig. 4: assioma X (forma classica dell'albero, curva aperta)
    "albero_aperto": (45, "X", {
        "X": "+BXXB+",
        "B": "BB"
    }, {"X": "A--A"}),

    "gosper": (60, "A", {
        "A": "A-B--B+A++AA+B-",
        "B": "+A-BB--B-A++A+B"
    }, {}),

    "sierpinski": (120, "A-B-A", {
        "A": "AA",
        "B": "B-A+B+A-B"
    }, {}),

    # notazione X/Y del testo: alla fine X -> A+B+A, Y -> A-B-A
    "hilbert": (90, "Y", {
        "X": "+Y+CX-C-XC+Y+",
        "Y": "-X-CY+C+YC-X-",
        "C": "C"
    }, {"X": "A+B+A", "Y": "A-B-A"}),

    # variante diretta della fig. 6: regole multi-carattere su A+B+A / A-B-A
    "hilbert_diretto": (90, "A-B-A", {
        "A+B+A": "+A-B-A+CA+B+A-C-A+B+AC+A-B-A+",
        "A-B-A": "-A+B+A-CA-B-A+C+A-B-AC-A+B+A-",
        "C": "C"
    }, {}),
  
    # anche peano Ã¨ uno spacefiller, ma si espande in un rettangolo con le stesse proporzioni tra i lati
    "peano": (90, "A+C+B-C-A", {
        "A": "A+C+B-C-A" + "C" + "B-C-A+C+B" + "C" + "A+C+B-C-A",
        "B": "B-C-A+C+B" + "C" + "A+C+B-C-A" + "C" + "B-C-A+C+B",
        "C": "C"
    }, {}),
}


def espandi(stringa: str, regole: dict[str, str], n: int) -> str:
    """
    Espande la stringa n volte in base alle regole, per generare
    le istruzioni da stampare.
    Le regole possono avere chiavi multi-carattere: a ogni passo si
    cerca la chiave piÃÂ¹ lunga uguale in posizione corrente.
    """
    chiavi: list[str] = sorted(regole.keys(), key=len, reverse=True)
    for _ in range(n):
        nuova: list[str] = []
        i: int = 0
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


def sostituisci_finale(stringa: str, regole: dict[str, str]) -> str:
    """
    Applica una sostituzione di simboli (una passata, senza ricorsione).
    """
    if not regole:
        return stringa
    return "".join(regole.get(c, c) for c in stringa)


def disegna(stringa: str, angolo_gradi: float) -> list[tuple[float, float]]:
    """
    Interpreta la stringa con una tartaruga e ritorna la lista dei punti (x, y).
    + gira a destra dell'angolo, - a sinistra, una lettera maiuscola
    disegna un segmento unitario nella direzione corrente.
    """
    angolo: float = math.radians(angolo_gradi)
    x: float = 0.0
    y: float = 0.0
    theta: float = 0.0
    punti: list[tuple[float, float]] = [(x, y)]
    for c in stringa:
        if c == '+':      # destra = orario: in cartesiane y-su theta diminuisce
            theta -= angolo
        elif c == '-':    # sinistra = antiorario
            theta += angolo
        else:
            x += math.cos(theta)
            y += math.sin(theta)
            punti.append((x, y))
    return punti


def stampa_istruzioni() -> None:
    print("Uso: python frattale.py <nome_frattale> <N> <str|pnt> <file> [<str|pnt> <file> ...]")
    print("Frattali disponibili: " + ", ".join(sorted(FRATTALI)))
    print("  N = numero di iterazioni (N=0: curva iniziale)")
    print("  str <file> = prima riga: angolo di riferimento in gradi;")
    print("               seconda riga: stringa di simboli dopo N espansioni")
    print("  pnt <file> = punti della curva, uno per riga, coordinate x<TAB>y separate da tabulazione")

def main() -> None:
    if len(sys.argv) < 2:
        stampa_istruzioni()
        sys.exit(1)

    nome: str = sys.argv[1]
    if nome not in FRATTALI:
        print("Errore: frattale sconosciuto:", nome)
        stampa_istruzioni()
        sys.exit(1)

    if len(sys.argv) < 3:
        stampa_istruzioni()
        sys.exit(1)
    n_str: str = sys.argv[2]
    try:
        n: int = int(n_str)
    except ValueError:
        print("Errore: N deve essere un intero, non:", n_str)
        sys.exit(1)
    if n < 0:
        print("Errore: N deve essere non negativo")
        sys.exit(1)

    # dopo <N>: una o piu' coppie <str|pnt> <file>
    specifiche: list[str] = sys.argv[3:]
    if len(specifiche) < 2 or len(specifiche) % 2 != 0:
        print("Errore: dopo <N> servono una o piu' coppie <str|pnt> <file>")
        stampa_istruzioni()
        sys.exit(1)
    coppie: list[tuple[str, str]] = []
    for i in range(0, len(specifiche), 2):
        spec: str = specifiche[i]
        file_out: str = specifiche[i + 1]
        if spec not in ("str", "pnt"):
            print("Errore: la specifica di output deve essere 'str' oppure 'pnt', non:", spec)
            stampa_istruzioni()
            sys.exit(1)
        coppie.append((spec, file_out))

    angolo, assioma, regole, finale = FRATTALI[nome]  # int, str, dict[str, str], dict[str, str]
    curva: str = espandi(assioma, regole, n)
    curva = sostituisci_finale(curva, finale)

    for spec, file_out in coppie:
        with open(file_out, "w") as f:
            if spec == "str":
                f.write(f"{angolo}\n{curva}\n")
                print(f"Scritta stringa di {len(curva)} simboli (angolo {angolo} gradi) in {file_out}")
            else:
                punti: list[tuple[float, float]] = disegna(curva, angolo)
                for x, y in punti:
                    f.write(f"{x}\t{y}\n")
                print(f"Scritti {len(punti)} punti in {file_out}")


if __name__ == "__main__":
    main()
