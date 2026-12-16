import java.io.*;
import java.util.*;

/**
 * Questa classe legge un file contenente la tavola di un gioco
 * dell'oca facendo i necessari controlli sintattici.
 * Memorizza il numero totale di caselle (escludendo partenza e 
 * arrivo) e una lista di terne che descrivono le caselle speciali. 
 * E' poi possibile farsi restituire il numero di caselle e le
 * informazioni sulle caselle speciali.
*/
public class LeggiOca implements ParoleChiave
{
  /** Se questo e' vero vengono fatte stampe durante l'esecuzione. */
  public static boolean STAMPA = false; 

  /** Rappresenta le informazioni lette da file
   *  per una casella speciale.
   */
  private class Terna 
  {
    /** Indice della casella speciale. */
    public int indice;
    /** Tipo della casella speciale, rappresentato da una
     *  delle costanti stringe in ParoleChiave. */
    public String tipo;
    /** Argomento della casella speciale, se il tipo non
     *  prevede argomento, sara' convenzionalmente 0. */ 
    public int argomento;
  }

  /** Classe di eccezioni nate leggendo il file di input,
   *  se la sintassi non e' conforme a quella di un file che
   *  descrive una tavola da gioco dell'oca. */
  public class OcaException extends IOException
  {
    /** Costruisce l'eccezione con dentro il messaggio relativo
     * alla riga di input data.
     * @param  linea numero di riga del file
     * @param msg messaggio che descrive il problema ricontrato
     */
    public OcaException(int linea, String msg) 
    {  super("Errore nel file di input, linea "+linea+": "+msg);  }    
  }
  
  private int totale; // numero di caselle letto
  private LinkedList<Terna> speciali; // caselle speciali lette
  
  /** Il costruttore prende in argomento il file da cui leggere il gioco.
   *  Legge e memorizza il numero totale di caselle e, per ogni
   *  casella speciale, il suo numero tipo e argomento.
   *  Se il tipo della casella non prevede argomento, per convenzione
   *  ci sara' un valore 0 (da ignorare poi).
   *  @param nomeFile nome del file da leggere
   *  @throws IOException se ci sono problemi tecnici a leggere il file
   *          oppure se il file non ha la sintassi attesa
   */
  public LeggiOca(String nomeFile) throws IOException
  {
    leggimi(nomeFile);
  }

  private void leggimi(String nomeFile) throws IOException
  {
    BufferedReader in = new BufferedReader(new FileReader(nomeFile));
    speciali = new LinkedList<Terna>();

    String s = null;
    String[] parti;
    int riga = 0; // riga corrente sul file

    // numero di caselle
    parti = in.readLine().split(" +");
    riga++;
    if (parti.length!=2 || !parti[0].equals(PAROLA_CASELLE))
       throw new OcaException(riga, "Manca parola chiave "+PAROLA_CASELLE);
    totale = Integer.parseInt(parti[1]);
    if (totale<=0)
       throw new OcaException(riga, "Numero di caselle non valido: "+totale);

    if (STAMPA) System.out.println("Letto numero "+totale+" di caselle");
    
    // caselle
    Terna t;
    while (true)
    {
      t = new Terna();
      parti = in.readLine().trim().split(" +");
      riga++;
      // riga vuota
      if (parti.length==0)  continue; // la salto
      // fine della lista di caselle speciali
      if ((parti.length==1) && parti[0].equals(PAROLA_FINE)) break; // fine
      // se arrivo qui la riga deve contenere
      // indice_casella tipo_casella [param_casella]
      if (parti.length<2 || parti.length>3)
         throw new OcaException(riga, "Numero di elementi non valido");
      // indice
      t.indice = Integer.parseInt(parti[0]);
      if (t.indice<1 || t.indice>totale)
          throw new OcaException(riga, "Indice di casella non valido: "+t.indice);
      // tipo
      t.tipo = parti[1];
      if (STAMPA) System.out.println("Leggo casella speciale "+t.indice+", tipo "+t.tipo);
      t.argomento = 0;
      // tipi senza argomento
      if (t.tipo.equals(PAROLA_RADDOPPIA) || t.tipo.equals(PAROLA_RITIRA))
      {
         if (parti.length>2)
            throw new OcaException(riga, "Troppi elementi sulla riga"+
              " per la casella n."+t.indice+" "+t.tipo+", erano attesi 2");
      }
      // tipi con argomento
      else if (t.tipo.equals(PAROLA_AVANTI) || t.tipo.equals(PAROLA_INDIETRO))
      {
         if (parti.length<3)
            throw new OcaException(riga, "Troppi pochi elementi sulla riga"+
              " per la casella n."+t.indice+" "+t.tipo+", erano attesi 3");
         t.argomento = Integer.parseInt(parti[2]);
         if (t.argomento<1)
            throw new OcaException(riga, "Spostamento non valido: "+
              " per la casella n."+t.indice+" "+t.tipo+": "+
               t.argomento+ "(deve essere positivo)");
         if (t.tipo.equals(PAROLA_AVANTI) && t.indice+t.argomento>totale)
            throw new OcaException(riga, "Spostamento troppo grande"+
               " per la casella n."+t.indice+" "+t.tipo+
               ", supera il traguardo: "+t.argomento);
         if (t.tipo.equals(PAROLA_INDIETRO) && t.argomento>t.indice)
            throw new OcaException(riga, "Spostamento troppo grande"+
               " per la casella n."+t.indice+" "+t.tipo+
               ", supera la partenza: "+t.argomento);
         //if (STAMPA) System.out.println("Letto argomento "+t.argomento+" per la casella");
      }
      else // tipo di casella non previsto
        throw new OcaException(riga, "Tipo di casella non valido: "+t.tipo);
      speciali.addLast(t);
    }
    if (STAMPA) System.out.println("Finito di leggere");
  }

  /** Ritorna il numero totale di caselle del gioco letto.
   *  @return numero di caselle del gioco
   *          (senza contare partenza e traguardo) */
  public int numeroCaselle() { return totale; }

  /** Ritorna l'indice della casella speciale corrente durante
   *  lo scorrimento.
   *  @return indice della casella speciale corrente */
  public int quiIndice()    { return speciali.getFirst().indice; }  

  /** Ritorna il tipo della casella speciale corrente durante
   *  lo scorrimento. Il tipo e' una delle parole chiave definite
   *  nell'interfaccia ParoleChiave.
   *  @return tipo di casella speciale corrente */
  public String quiTipo()   { return speciali.getFirst().tipo; }
  
  /** Ritorna l'argomento della casella speciale corrente durante
   *  lo scorrimento. L'argomento e' rilevante solo per i tipi di
   *  caselle AVANTI E INDIETRO. 
   *  @return per casella AVANTI o INDIETRO sara' il numero letto
   *          dal file, per gli altri tipi di caselle sara' 0 */
  public int quiArgomento() { return speciali.getFirst().argomento; }

  /** Scorrendo la lista di caselle speciali, va alla prossima
   *  casella speciale letta.
   *  Nota bene: lo scorrimento distrugge la lista, per cui puo'
   *  essere fatto una sola volta.
   */
  public void avanti()
  {
     if (!speciali.isEmpty()) speciali.removeFirst();
  }

  /** Ritorna se ci sono ancora altre caselle da scorrere
   *  dopo quella corrente.
   *  @return vero se e solo se
   *          dopo quella corrente ci sono altre caselle */
  public boolean ancora() {  return !speciali.isEmpty(); } 
     
}