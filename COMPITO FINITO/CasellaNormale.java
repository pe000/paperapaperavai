// CasellaNormale.java
import java.awt.Color;

/** Casella normale della tavola: arrivare su di essa non ha
 *  effetti collaterali e il turno del giocatore che ci arriva e'
 *  finito.
 */
public class CasellaNormale extends Casella
{
  /** Costruisce una casella normale bianca di indice dato.
   *  @param indice indice della casella */
  public CasellaNormale(int indice)
  {  super(indice, Color.white);  }

  /** Costruisce una casella normale di indice e colore dati.
   *  @param indice indice della casella
   *  @param colore colore della casella */
  public CasellaNormale(int indice, Color colore)
  {  super(indice, colore);  }

  /** Una casella normale non ha effetto.
   *  @param ultimoDado non usato
   *  @return 0 */
  public int effetto(int ultimoDado) { return 0; }

  /** Su una casella normale il turno e' finito.
   *  @return vero */
  public boolean turnoFinito() { return true; }

  /** @return descrizione della casella normale */
  public String descrizione()
  {  return "Casella "+indice+": normale, niente di speciale.";  }
}
