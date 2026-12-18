import java.awt.Color;
import java.io.IOException;

/**
 * Motore del gioco dell'oca, versione semplificata (implementa
 * l'interfaccia MotoreOca della consegna, senza modificarla).
 *
 * Il costruttore legge la tavola da file con LeggiOca (la classe
 * della consegna, usata così com'è) e crea le caselle e i due
 * giocatori; da quel momento i metodi dell'interfaccia MotoreOca
 * fanno avanzare il gioco.
 *
 * La consegna assume che la tavola sia ben fatta, cioè senza cicli
 * infiniti di caselle: perciò qui non c'è nessun controllo di
 * ripetizione, il motore è semplice.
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
    // leggo la tavola con la classe della consegna, così com'è
    LeggiOca lecteur = new LeggiOca(nomeFile);
    int n = lecteur.numeroCaselle();
    // 0 partenza, 1..N caselle intermedie (normali di default), N+1 traguardo
    caselle = new Casella[n+2];
    caselle[0] = new Casella(0, Casella.Tipo.PARTENZA, 0);
    for (int i = 1; i <= n; i++)
      caselle[i] = new Casella(i, Casella.Tipo.NORMALE, 0);
    caselle[n+1] = new Casella(n+1, Casella.Tipo.TRAGUARDO, 0);
    // caselle speciali lette da file, tramite la factory di Casella
    while (lecteur.ancora())
    {
      int indice = lecteur.quiIndice();
      caselle[indice] = Casella.creaDaParola(indice, lecteur.quiTipo(), lecteur.quiArgomento());
      lecteur.avanti();
    }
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

  /** Lancia IllegalArgumentException se indice non è in 0..limite-1. */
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

  /** @return vero se uno dei due giocatori è sul traguardo */
  public boolean fineGioco()
  {
    return casellaGiocatore(0) == traguardo()
        || casellaGiocatore(1) == traguardo();
  }

  /** @return indice del giocatore sul traguardo, oppure -999 se
   *          nessuno ha ancora vinto */
  public int vincitore()
  {
    for (int i = 0; i < 2; i++)
      if (casellaGiocatore(i) == traguardo())
        return i;
    return -999;
  }

  // ----- movimento ------------------------------------------------------

  /** Calcola (senza eseguirlo) lo spostamento del giocatore corrente
   *  di un certo numero di caselle: positivo in avanti, negativo indietro.
   *  Se avanzando si supera il traguardo, il giocatore rimbalza
   *  indietro dal traguardo; non si può però arretrare prima
   *  della partenza.
   *  @param quantita numero di caselle (con segno) di cui muoversi
   *  @return lo spostamento calcolato */
  public Spostamento calcolaSpostamento(int quantita)
  {
    Spostamento s = new Spostamento();
    int pos = giocatori[turno].posizione();
    int trag = traguardo();

    if (quantita >= 0) // avanti (o fermo), con eventuale rimbalzo dal traguardo
    {
      int dest = pos + quantita;
      int rimbalzo = Math.max(0, dest - trag);  // passi che superano il traguardo
      s.avanti = quantita - rimbalzo;          // avanzo solo fino al traguardo
      s.indietro = rimbalzo;                   // poi torno indietro dei passi restanti
      s.arrivo = Math.max(0, dest - 2*rimbalzo); // mai prima della partenza
    }
    else // indietro, mai prima della partenza
    {
      s.avanti = 0;
      s.arrivo = Math.max(0, pos + quantita);
      s.indietro = pos - s.arrivo; // il clamp a 0 accorcia l'arretramento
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

  /** @return quantità (con segno) di ulteriori caselle che il giocatore
   *          corrente deve percorrere per effetto della casella su cui
   *          si trova (la consegna assume che non ci siano cicli infiniti) */
  public int effettoCasella()
  {
    return casellaCorrente().effetto(ultimoDado);
  }
}
