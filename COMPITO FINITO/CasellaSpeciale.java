import java.awt.Color;

/** Casella speciale della tavola di gioco, cioe' con un effetto
 *  collaterale sul giocatore che ci arriva. Ha un tipo (una delle
 *  parole chiave dell'interfaccia ParoleChiave) e, se previsto dal
 *  tipo, un argomento.
 */
public abstract class CasellaSpeciale extends Casella implements ParoleChiave
{
  /** Tipo della casella speciale, una delle parole chiave definite
   *  nell'interfaccia ParoleChiave. */
  protected String tipo;

  /** Argomento della casella speciale, rilevante solo per i tipi
   *  AVANTI e INDIETRO, per gli altri tipi vale 0. */
  protected int argomento;

  /** Costruisce la casella speciale con indice, colore, tipo e
   *  argomento dati.
   *  @param indice indice della casella
   *  @param colore colore della casella
   *  @param tipo tipo della casella speciale
   *  @param argomento argomento della casella speciale (0 se il tipo
   *         non prevede argomento) */
  public CasellaSpeciale(int indice, Color colore, String tipo, int argomento)
  {
    super(indice, colore);
    this.tipo = tipo;
    this.argomento = argomento;
  }

  /** Ritorna il tipo della casella speciale.
   *  @return tipo della casella speciale */
  public String tipo() { return tipo; }

  /** Su una casella speciale il turno del giocatore non e' mai
   *  finito.
   *  @return sempre falso */
  public boolean turnoFinito() { return false; }
}
