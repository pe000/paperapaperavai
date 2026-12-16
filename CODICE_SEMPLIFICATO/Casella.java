import java.awt.Color;

/**
 * Casella della tavola di gioco (versione semplificata).
 *
 * Invece di una gerarchia di 9 classi (una per tipo), qui tutti i
 * tipi di casella sono descritti dall'enum Tipo: il tipo decide
 * colore, effetto e descrizione. Per aggiungere un nuovo tipo di
 * casella basta aggiungere una voce all'enum e gestirla nello
 * switch dei metodi effetto() e descrizione().
 *
 * Indici: 0 = partenza, 1..N = caselle intermedie, N+1 = traguardo.
 */
public class Casella implements ParoleChiave
{
  /** I possibili tipi di casella. */
  public enum Tipo { PARTENZA, NORMALE, AVANTI, INDIETRO, RADDOPPIA, RITIRA, TRAGUARDO }

  /** Factory: crea la casella speciale descritta da una parola chiave
   *  del file di input (una delle costanti di ParoleChiave).
   *  Per aggiungere un nuovo tipo di casella basta aggiungere una voce
   *  all'enum Tipo e un caso qui.
   *  @param indice indice della casella
   *  @param parola parola chiave del tipo (PAROLA_AVANTI, ...)
   *  @param argomento argomento letto dal file (solo AVANTI/INDIETRO)
   *  @return la casella corrispondente
   *  @throws IllegalArgumentException se la parola non e' una parola chiave valida */
  public static Casella creaDaParola(int indice, String parola, int argomento)
  {
    if (parola.equals(PAROLA_AVANTI))         return new Casella(indice, Tipo.AVANTI, argomento);
    if (parola.equals(PAROLA_INDIETRO))       return new Casella(indice, Tipo.INDIETRO, argomento);
    if (parola.equals(PAROLA_RITIRA))         return new Casella(indice, Tipo.RITIRA, 0);
    if (parola.equals(PAROLA_RADDOPPIA))     return new Casella(indice, Tipo.RADDOPPIA, 0);
    throw new IllegalArgumentException("Tipo di casella non valido: "+parola);
  }

  /** Indice della casella. */
  private final int indice;

  /** Tipo della casella. */
  private final Tipo tipo;

  /** Argomento della casella: usato solo dai tipi AVANTI e INDIETRO
   *  (numero di caselle di cui avanzare o arretrare), negli altri
   *  tipi vale 0. */
  private final int argomento;

  /** Colore della casella, scelto in base al tipo. */
  private final Color colore;

  /** Costruisce una casella di indice e tipo dati.
   *  @param indice indice della casella (0..N+1)
   *  @param tipo tipo della casella
   *  @param argomento numero di caselle dell'effetto (solo per AVANTI
   *         e INDIETRO, altrimenti 0) */
  public Casella(int indice, Tipo tipo, int argomento)
  {
    this.indice = indice;
    this.tipo = tipo;
    this.argomento = argomento;
    this.colore = coloreDelTipo(tipo);
  }

  /** Ritorna il colore associato al tipo di casella. */
  private static Color coloreDelTipo(Tipo tipo)
  {
    switch (tipo)
    {
      case PARTENZA:   return Color.lightGray;
      case AVANTI:     return Color.cyan;
      case INDIETRO:   return Color.pink;
      case RADDOPPIA: return Color.yellow;
      case RITIRA:     return Color.orange;
      case TRAGUARDO:  return Color.green;
      default:         return Color.white; // NORMALE
    }
  }

  /** @return indice della casella */
  public int indice() { return indice; }

  /** @return tipo della casella */
  public Tipo tipo() { return tipo; }

  /** @return colore della casella */
  public Color colore() { return colore; }

  /** Effetto della casella: numero di ulteriori caselle (con segno)
   *  di cui si deve muovere il giocatore che ci arriva.
   *  @param ultimoDado valore dell'ultimo dado tirato (usato solo
   *         dal tipo RADDOPPIA)
   *  @return caselle in avanti (positivo), indietro (negativo)
   *          o 0 se la casella non comporta ulteriori spostamenti */
  public int effetto(int ultimoDado)
  {
    switch (tipo)
    {
      case AVANTI:     return argomento;      // avanza ancora
      case INDIETRO:   return -argomento;     // torna indietro
      case RADDOPPIA:  return ultimoDado;      // avanza di nuovo quanto il dado
      default:         return 0;             // NORMALE, PARTENZA, RITIRA, TRAGUARDO
    }
  }

  /** @return vero se il turno finisce arrivando su questa casella
   *          (solo caselle NORMALE e PARTENZA) */
  public boolean turnoFinito()
  {
    return tipo == Tipo.NORMALE || tipo == Tipo.PARTENZA;
  }

  /** @return descrizione testuale della casella e del suo effetto */
  public String descrizione()
  {
    String effetto;
    switch (tipo)
    {
      case PARTENZA:   effetto = "la partenza, qui tutto ha inizio!"; break;
      case AVANTI:     effetto = "AVANTI! Avanza ancora di "+argomento+" caselle."; break;
      case INDIETRO:   effetto = "INDIETRO! Torna indietro di "+argomento+" caselle."; break;
      case RADDOPPIA: effetto = "RADDOPPIA! Raddoppia il dado e avanza ancora."; break;
      case RITIRA:     effetto = "RITIRA! Che fortuna, tira di nuovo il dado."; break;
      case TRAGUARDO:  effetto = "il TRAGUARDO, chi ci arriva ha vinto!"; break;
      default:         effetto = "normale, niente di speciale.";
    }
    return "Casella "+indice+": "+effetto;
  }
}
