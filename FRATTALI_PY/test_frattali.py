#!/usr/bin/env python3
"""Test automatico per ogni frattale del dizionario FRATTALI.

Uso:  python3 test_frattali.py [N]

Per ogni voce verifica:
  1. N=0 -> la curva ha i punti dell'assioma (primo punto sempre (0,0))
  2. output str: prima riga = angolo, seconda riga = stringa espansa
  3. output pnt: righe "x<TAB>y" con numeri float
  4. numero di punti = numero di simboli che disegnano + 1
  5. chiusura: primo punto == ultimo punto (a meno di errore float 1e-9)
Stampa una tabella riassuntiva e esce con 0 se tutto OK, 1 altrimenti.
"""
import math
import os
import sys
import tempfile

import frattale

TOLL = 1e-9


def test_frattale(nome: str, n: int) -> dict:
    angolo, assioma, regole, finale = frattale.FRATTALI[nome]
    out = {"nome": nome, "angolo": angolo, "ok": True, "errore": ""}

    # 1) espansione e disegno a N
    curva = frattale.sostituisci_finale(frattale.espandi(assioma, regole, n), finale)
    punti = frattale.disegna(curva, angolo)
    out["L_N"] = len(curva)
    out["punti"] = len(punti)
    if punti[0] != (0.0, 0.0):
        out["ok"] = False; out["errore"] = "primo punto != (0,0)"
    if len(punti) != sum(1 for c in curva if c not in "+-") + 1:
        out["ok"] = False; out["errore"] = "numero punti != simboli disegno + 1"
    out["chiuso"] = math.dist(punti[0], punti[-1]) < TOLL

    # 2) N=0: la stringa deve essere l'assioma (dopo eventuale finale)
    c0 = frattale.sostituisci_finale(frattale.espandi(assioma, regole, 0), finale)
    if c0 != frattale.sostituisci_finale(assioma, finale):
        out["ok"] = False; out["errore"] = "N=0 non restituisce l'assioma"

    # 3) output str e pnt su file temporanei, ÑÐµÑÐµÐ· main() a riga di comando
    with tempfile.TemporaryDirectory() as d:
        fs = os.path.join(d, "out.str")
        fp = os.path.join(d, "out.pnt")
        old = sys.argv
        sys.argv = ["frattale.py", nome, str(n), "str", fs, "pnt", fp]
        try:
            frattale.main()
        finally:
            sys.argv = old
        with open(fs) as f:
            righe = f.read().splitlines()
        if len(righe) != 2 or float(righe[0]) != angolo or righe[1] != curva:
            out["ok"] = False; out["errore"] = "formato str errato"
        with open(fp) as f:
            righe_p = f.read().splitlines()
        if len(righe_p) != len(punti):
            out["ok"] = False; out["errore"] = "numero righe pnt errato"
        for riga, (x, y) in zip(righe_p, punti):
            parti = riga.split("\t")
            if len(parti) != 2 or abs(float(parti[0]) - x) > TOLL or abs(float(parti[1]) - y) > TOLL:
                out["ok"] = False; out["errore"] = "formato pnt errato"
                break
    return out


def main() -> None:
    n = int(sys.argv[1]) if len(sys.argv) > 1 else 4
    print(f"{'frattale':<17}{'angolo':>7}{'N':>3}{'L_N':>9}{'punti':>8}  {'chiuso':<7} ok")
    tutto_ok = True
    for nome in sorted(frattale.FRATTALI):
        r = test_frattale(nome, n)
        tutto_ok &= r["ok"]
        print(f"{r['nome']:<17}{r['angolo']:>7}{n:>3}{r['L_N']:>9}{r['punti']:>8}  "
              f"{'SI' if r['chiuso'] else 'no':<7} {'OK' if r['ok'] else 'FAIL: ' + r['errore']}")
    # gestione errori da CLI
    for args, msg in [(["frattale.py"], "istruzioni"), (["frattale.py", "nope", "1", "pnt", "/tmp/x"], "sconosciuto")]:
        old = sys.argv; sys.argv = args
        try:
            frattale.main()
            tutto_ok = False
        except SystemExit as e:
            if e.code != 1:
                tutto_ok = False
        finally:
            sys.argv = old
    print("\nESITO:", "TUTTI OK" if tutto_ok else "FALLITO")
    sys.exit(0 if tutto_ok else 1)


if __name__ == "__main__":
    main()
