import java.awt.Color;
import java.io.IOException;

/** Motore del gioco dell'oca: implementa l'interfaccia MotoreOca.
 *  Il costruttore legge la tavola da gioco da file (tramite la
 *  classe LeggiOca) e crea le caselle e i due giocatori. Da quel
 *  momento le funzioni dell'interfaccia MotoreOca fanno avanzare
 *  il gioco.
 */
public class GiocoOca implements MotoreOca, ParoleChiave
{
  /** Caselle della tavola, di indici da 0 (partenza) a N+1
   *  (traguardo). */
  private Casella[] caselle;

  /** I due giocatori. */
  private Giocatore[] giocatori;

  /** Indice (0 oppure 1) del giocatore a cui tocca giocare. */
  private int turno;

  /** Valore dell'ultimo dado tirato. */
  private int ultimoDado;

  /** Ultima casella RADDOPPIA su cui è stato applicato l'effetto
   *  con il dado corrente, oppure -1 se non ce n'è stata una. */
  private int ultimaCasellaRaddoppia = -1;

  /** Valore del dado con cui è stato applicato quel RADDOPPIA. */
  private int ultimoDadoRaddoppia = -1;

  /** Eccezione lanciata dal motore quando una sua funzione viene
   *  chiamata con argomenti non validi (indice di casella o di
   *  giocatore fuori range, destinazione di spostamento non valida,
   *  nome di giocatore nullo). E' una RuntimeException, percio' non
   *  va dichiarata nelle clausole throws. */
  public class EccezioneGioco extends RuntimeException
  {
    /** Costruisce l'eccezione con dentro il messaggio dato.
     *  @param msg messaggio che descrive il problema */
    public EccezioneGioco(String msg) { super(msg); }
  }

  /** Costruisce il motore del gioco leggendo la tavola dal file
   *  dato e creando i due giocatori coi nomi dati, entrambi
   *  inizialmente nella casella di partenza.
   *  @param nomeFile nome del file da cui leggere la tavola da gioco
   *  @param nomeG1 nome del primo giocatore
   *  @param nomeG2 nome del secondo giocatore
   *  @throws IOException se ci sono problemi tecnici a leggere il
   *          file, se il file non ha la sintassi attesa o i suoi
   *          dati numerici non sono validi, oppure se il numero di
   *          caselle e' troppo grande per essere allocato (tutti
   *          questi errori vengono segnalati come IOException)
   *  @throws EccezioneGioco se uno dei nomi dei giocatori e' nullo */
  public GiocoOca(String nomeFile, String nomeG1, String nomeG2) throws IOException
  {
    if (nomeFile==null)
      throw new IOException("Nome del file della tavola nullo");
    if (nomeG1==null || nomeG2==null)
      throw new EccezioneGioco("Nome di un giocatore nullo");
    LeggiOca L;
    try
    {  L = new LeggiOca(nomeFile);  }
    catch (IOException e)
    {  throw e;  }
    catch (RuntimeException e) // per esempio NumberFormatException sui dati numerici
    {  throw new IOException("Tavola da gioco non valida: "+e.getMessage(), e);  }
    int N = L.numeroCaselle();
    try
    {
      // caselle: 0 partenza, 1...N intermedie (di default normali),
      // N+1 traguardo
      caselle = new Casella[N+2];
      caselle[0] = new CasellaPartenza(0);
      for (int i=1; i<=N; i++)
        caselle[i] = new CasellaNormale(i);
      caselle[N+1] = new CasellaTraguardo(N+1);
      // caselle speciali lette da file
      while (L.ancora())
      {
        int indice = L.quiIndice();
        String tipo = L.quiTipo();
        int argomento = L.quiArgomento();
        if (tipo.equals(PAROLA_AVANTI))
          caselle[indice] = new CasellaAvanti(indice, argomento);
        else if (tipo.equals(PAROLA_INDIETRO))
          caselle[indice] = new CasellaIndietro(indice, argomento);
        else if (tipo.equals(PAROLA_RADDOPPIA))
          caselle[indice] = new CasellaRaddoppia(indice);
        else if (tipo.equals(PAROLA_RITIRA))
          caselle[indice] = new CasellaRitira(indice);
        L.avanti();
      }
    }
    catch (OutOfMemoryError e) // N troppo grande per la memoria disponibile
    {  throw new IOException("Numero di caselle troppo grande: "+N, e);  }
    catch (RuntimeException e) // per esempio N+2 che va in overflow
    {  throw new IOException("Numero di caselle non valido: "+N+": "+e.getMessage(), e);  }
    // giocatori, entrambi sulla partenza
    giocatori = new Giocatore[2];
    giocatori[0] = new Giocatore(nomeG1, Color.red, 0);
    giocatori[1] = new Giocatore(nomeG2, Color.blue, 0);
    turno = 0;
    ultimoDado = 0;
  }

  /** Tira il dado e memorizza il risultato come ultimo dado.
   *  Azzera anche la memoria anti-ciclo del RADDOPPIA, perche'
   *  da qui inizia un nuovo tiro.
   *  @return un numero casuale da 1 a 6 */
  public int tiraDado()
  {
    ultimoDado = 1 + (int)(Math.random()*6);
    ultimaCasellaRaddoppia = -1;
    ultimoDadoRaddoppia = -1;
    return ultimoDado;
  }

  /** @return numero di caselle del gioco, senza partenza e traguardo */
  public int numeroCaselle() { return caselle.length - 2; }

  /** Controlla che indice sia un indice di casella valido (da 0 a
   *  N+1), altrimenti lancia EccezioneGioco.
   *  @param indice indice di casella da controllare */
  private void controllaCasella(int indice)
  {
    if (indice<0 || indice>=caselle.length)
      throw new EccezioneGioco("Indice di casella non valido: "+indice
        +" (valori ammessi: 0.."+(caselle.length-1)+")");
  }

  /** Controlla che indice sia un indice di giocatore valido (0 o 1),
   *  altrimenti lancia EccezioneGioco.
   *  @param indice indice di giocatore da controllare */
  private void controllaGiocatore(int indice)
  {
    if (indice<0 || indice>=giocatori.length)
      throw new EccezioneGioco("Indice di giocatore non valido: "+indice
        +" (valori ammessi: 0.."+(giocatori.length-1)+")");
  }

  /** @param indice indice della casella (da 0 a N+1)
   *  @return colore della casella di indice indice
   *  @throws EccezioneGioco se indice non e' un indice di casella valido */
  public Color coloreCasella(int indice)
  {
    controllaCasella(indice);
    return caselle[indice].colore();
  }

  /** @param indice indice del giocatore (0 oppure 1)
   *  @return colore del segnalino del giocatore
   *  @throws EccezioneGioco se indice non e' un indice di giocatore valido */
  public Color coloreGiocatore(int indice)
  {
    controllaGiocatore(indice);
    return giocatori[indice].colore();
  }

  /** @param indice indice del giocatore (0 oppure 1)
   *  @return nome del giocatore
   *  @throws EccezioneGioco se indice non e' un indice di giocatore valido */
  public String nomeGiocatore(int indice)
  {
    controllaGiocatore(indice);
    return giocatori[indice].nome();
  }

  /** @param indice indice del giocatore (0 oppure 1)
   *  @return indice della casella dove si trova il giocatore
   *  @throws EccezioneGioco se indice non e' un indice di giocatore valido */
  public int casellaGiocatore(int indice)
  {
    controllaGiocatore(indice);
    return giocatori[indice].posizione();
  }

  /** @return indice (0 oppure 1) del giocatore corrente */
  public int turno() { return turno; }

  /** Cambia il giocatore corrente. */
  public void cambiaTurno() { turno = 1 - turno; }

  /** Casella su cui si trova correntemente il giocatore corrente. */
  private Casella casellaCorrente()
  {  return caselle[giocatori[turno].posizione()];  }

  /** @return vero se e solo se il giocatore corrente ha finito il
   *          suo turno, cioe' si trova su una casella NORMALE o
   *          sulla PARTENZA */
  public boolean fineTurno() { return casellaCorrente().turnoFinito(); }

  /** @return vero se e solo se uno dei due giocatori e' sul
   *          traguardo */
  public boolean fineGioco()
  {
    int traguardo = caselle.length - 1;
    return giocatori[0].posizione()==traguardo
        || giocatori[1].posizione()==traguardo;
  }

  /** @return indice del giocatore sul traguardo, oppure -999 se
   *          (ancora) nessuno ha vinto */
  public int vincitore()
  {
    int traguardo = caselle.length - 1;
    for (int i=0; i<2; i++)
      if (giocatori[i].posizione()==traguardo)
        return i;
    return -999;
  }

  /** Calcola (senza eseguirlo) lo spostamento del giocatore
   *  corrente di quantita' caselle in avanti (quantita' positiva)
   *  o indietro (quantita' negativa). Se avanzando si supera il
   *  traguardo, lo spostamento prevede il rimbalzo indietro dal
   *  traguardo.
   *  @param quantita numero di caselle (con segno) di cui muoversi
   *  @return lo spostamento calcolato */
  public Spostamento calcolaSpostamento(int quantita)
  {
    Spostamento s = new Spostamento();
    int pos = giocatori[turno].posizione();
    int traguardo = caselle.length - 1;
    if (quantita >= 0)
    {
      int dest = pos + quantita;
      if (dest <= traguardo) // arrivo semplice, anche sul traguardo
      {
        s.avanti = quantita;
        s.indietro = 0;
        s.arrivo = dest;
      }
      else // supera il traguardo: rimbalza indietro
      {
        s.avanti = traguardo - pos;
        s.indietro = dest - traguardo;
        s.arrivo = traguardo - s.indietro;
        if (s.arrivo < 0) // non si puo' arretrare prima della partenza
        {
          s.indietro = traguardo;
          s.arrivo = 0;
        }
      }
    }
    else // arretramento
    {
      s.avanti = 0;
      s.indietro = -quantita;
      s.arrivo = pos + quantita;
      if (s.arrivo < 0) // non si puo' andare prima della partenza
      {
        s.indietro = pos;
        s.arrivo = 0;
      }
    }
    return s;
  }

  /** Muove il giocatore corrente nella casella di indice
   *  destinazione.
   *  @param destinazione indice della casella di destinazione
   *  @throws EccezioneGioco se destinazione non e' un indice di
   *          casella valido */
  public void eseguiSpostamento(int destinazione)
  {
    controllaCasella(destinazione);
    giocatori[turno].setPosizione(destinazione);
  }

  /** @return descrizione della casella su cui si trova il giocatore
   *          corrente, con il suo effetto */
  public String guardaCasella()
  {  return casellaCorrente().descrizione();  }

  /** @return quantita' (con segno) di ulteriori caselle che il
   *          giocatore corrente deve percorrere per effetto della
   *          casella su cui si trova */
  public int effettoCasella()
  {
    Casella c = casellaCorrente();
    // Anti-ciclo: se il giocatore torna sulla stessa casella
    // RADDOPPIA con lo stesso dado con cui ci era gia' arrivato,
    // non riapplicare l'effetto (tipico del rimbalzo dal traguardo).
    if (c instanceof CasellaRaddoppia
        && c.indice() == ultimaCasellaRaddoppia
        && ultimoDado == ultimoDadoRaddoppia)
    {
      ultimaCasellaRaddoppia = -1;
      ultimoDadoRaddoppia = -1;
      return 0;
    }
    int eff = c.effetto(ultimoDado);
    if (c instanceof CasellaRaddoppia)
    {
      ultimaCasellaRaddoppia = c.indice();
      ultimoDadoRaddoppia = ultimoDado;
    }
    return eff;
  }
}
