import java.awt.Color;
import java.io.IOException;

/**
 * Motore del gioco dell'oca, versione semplificata (implementa
 * l'interfaccia MotoreOca della consegna, senza modificarla).
 *
 * Il costruttore legge la tavola da file (con LeggiTavola) e crea
 * le caselle e i due giocatori; da quel momento i metodi
 * dell'interfaccia MotoreOca fanno avanzare il gioco.
 *
 * La consegna assume che la tavola sia ben fatta, cioe' senza cicli
 * infiniti di caselle: percio' qui non c'e' nessun controllo di
 * ripetizione, il motore e' semplice.
 */
public class GiocoOca implements MotoreOca
{
  /** Caselle della tavola, indici da 0 (partenza) a N+1 (traguardo). */
  private Casella[] caselle;

  /** I due giocatori. */
  private Giocatore[] giocatori;

  /** Indice (0 oppure 1) del giocatore a cui tocca giocare. */
  private int turno;

  /** Valore dell'ultimo dado tirato. */
  private int ultimoDado;

  /** Costruisce il motore leggendo la tavola dal file dato e creando
   *  i due giocatori coi nomi dati, entrambi nella casella di partenza.
   *  @param nomeFile nome del file da cui leggere la tavola
   *  @param nomeG1 nome del primo giocatore
   *  @param nomeG2 nome del secondo giocatore
   *  @throws IOException se ci sono problemi a leggere il file della tavola */
  public GiocoOca(String nomeFile, String nomeG1, String nomeG2) throws IOException
  {
    caselle = LeggiTavola.leggi(nomeFile); // 0 partenza, 1..N, N+1 traguardo
    giocatori = new Giocatore[2];
    giocatori[0] = new Giocatore(nomeG1, Color.red, 0);
    giocatori[1] = new Giocatore(nomeG2, Color.blue, 0);
    turno = 0;
    ultimoDado = 0;
  }

  // ----- dado e turno -------------------------------------------------

  /** Tira il dado e memorizza il risultato come ultimo dado.
   *  @return un numero casuale da 1 a 6 */
  public int tiraDado()
  {
    ultimoDado = 1 + (int)(Math.random()*6);
    return ultimoDado;
  }

  /** @return indice (0 oppure 1) del giocatore corrente */
  public int turno() { return turno; }

  /** Cambia il giocatore corrente. */
  public void cambiaTurno() { turno = 1 - turno; }

  // ----- informazioni su caselle e giocatori --------------------------

  /** @return numero di caselle del gioco, senza partenza e traguardo */
  public int numeroCaselle() { return caselle.length - 2; }

  /** @return indice della casella del traguardo (l'ultima dell'array) */
  private int traguardo() { return caselle.length - 1; }

  /** @return casella su cui si trova il giocatore corrente */
  private Casella casellaCorrente() { return caselle[giocatori[turno].posizione()]; }

  public Color coloreCasella(int indice)
  {
    controlla(indice, caselle.length, "casella");
    return caselle[indice].colore();
  }

  public Color coloreGiocatore(int indice)
  {
    controlla(indice, giocatori.length, "giocatore");
    return giocatori[indice].colore();
  }

  public String nomeGiocatore(int indice)
  {
    controlla(indice, giocatori.length, "giocatore");
    return giocatori[indice].nome();
  }

  public int casellaGiocatore(int indice)
  {
    controlla(indice, giocatori.length, "giocatore");
    return giocatori[indice].posizione();
  }

  /** Lancia IllegalArgumentException se indice non e' in 0..limite-1. */
  private void controlla(int indice, int limite, String cosa)
  {
    if (indice < 0 || indice >= limite)
      throw new IllegalArgumentException("Indice di "+cosa+" non valido: "+indice
          +" (valori ammessi: 0.."+(limite-1)+")");
  }

  // ----- stato del gioco ----------------------------------------------

  /** @return vero se il giocatore corrente ha finito il turno
   *          (si trova su una casella NORMALE o sulla PARTENZA) */
  public boolean fineTurno() { return casellaCorrente().turnoFinito(); }

  /** @return vero se uno dei due giocatori e' sul traguardo */
  public boolean fineGioco()
  {
    return giocatori[0].posizione() == traguardo()
        || giocatori[1].posizione() == traguardo();
  }

  /** @return indice del giocatore sul traguardo, oppure -999 se
   *          nessuno ha ancora vinto */
  public int vincitore()
  {
    for (int i = 0; i < 2; i++)
      if (giocatori[i].posizione() == traguardo())
        return i;
    return -999;
  }

  // ----- movimento ------------------------------------------------------

  /** Calcola (senza eseguirlo) lo spostamento del giocatore corrente
   *  di un certo numero di caselle: positivo in avanti, negativo indietro.
   *  Se avanzando si supera il traguardo, il giocatore rimbalza
   *  indietro dal traguardo; non si puo' pero' arretrare prima
   *  della partenza.
   *  @param risultatoTiro numero di caselle (con segno) di cui muoversi:
   *          di solito e' il risultato del tiro del dado, ma puo' essere
   *          anche la quantita' dell'effetto di una casella speciale
   *          (per RADDOPPIA coincide col dado, per INDIETRO e' negativa)
   *  @return lo spostamento calcolato */
  public Spostamento calcolaSpostamento(int risultatoTiro)
  {
    Spostamento s = new Spostamento();
    int pos = giocatori[turno].posizione();
    int trag = traguardo();

    if (risultatoTiro >= 0) // avanti (o fermo)
    {
      int dest = pos + risultatoTiro;
      if (dest <= trag) // arrivo semplice, anche esattamente sul traguardo
      {
        s.avanti = risultatoTiro;
        s.indietro = 0;
        s.arrivo = dest;
      }
      else // supera il traguardo: rimbalza indietro
      {
        s.avanti = trag - pos;
        s.indietro = dest - trag;
        s.arrivo = trag - s.indietro;
        if (s.arrivo < 0) // non si puo' arretrare prima della partenza
        {
          s.indietro = trag;
          s.arrivo = 0;
        }
      }
    }
    else // indietro
    {
      s.avanti = 0;
      s.indietro = -risultatoTiro;
      s.arrivo = pos + risultatoTiro;
      if (s.arrivo < 0) // non si puo' andare prima della partenza
      {
        s.indietro = pos;
        s.arrivo = 0;
      }
    }
    return s;
  }

  /** Muove il giocatore corrente nella casella di indice destinazione.
   *  @param destinazione indice della casella di destinazione */
  public void eseguiSpostamento(int destinazione)
  {
    controlla(destinazione, caselle.length, "casella");
    giocatori[turno].setPosizione(destinazione);
  }

  // ----- effetto della casella -----------------------------------------

  /** @return descrizione della casella su cui si trova il giocatore
   *          corrente, con il suo effetto */
  public String guardaCasella() { return casellaCorrente().descrizione(); }

  /** @return quantita' (con segno) di ulteriori caselle che il giocatore
   *          corrente deve percorrere per effetto della casella su cui
   *          si trova (la consegna assume che non ci siano cicli infiniti) */
  public int effettoCasella()
  {
    return casellaCorrente().effetto(ultimoDado);
  }
}
