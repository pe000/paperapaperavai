import java.awt.Color;

/** Casella della tavola di gioco. Le caselle sono denotate da un
 *  indice: 0 e' la partenza, 1...N le caselle intermedie, N+1 e'
 *  il traguardo. Ogni casella ha un colore e un effetto sul
 *  giocatore che ci arriva; le sottoclassi definiscono i vari tipi
 *  di casella.
 */
public abstract class Casella
{
  /** Indice della casella. */
  protected int indice;

  /** Colore della casella. */
  protected Color colore;

  /** Costruisce la casella con indice e colore dati.
   *  @param indice indice della casella
   *  @param colore colore della casella */
  public Casella(int indice, Color colore)
  {
    this.indice = indice;
    this.colore = colore;
  }

  /** Ritorna l'indice della casella.
   *  @return indice della casella */
  public int indice() { return indice; }

  /** Ritorna il colore della casella.
   *  @return colore della casella */
  public Color colore() { return colore; }

  /** Ritorna la quantita' di ulteriori caselle (con segno) di cui
   *  il giocatore che arriva su questa casella deve muoversi per
   *  effetto della casella stessa.
   *  @param ultimoDado valore dell'ultimo dado tirato (usato solo
   *         dalla casella di tipo RADDOPPIA)
   *  @return quantita' di caselle dell'effetto, positiva se avanti,
   *          negativa se indietro, 0 se la casella non comporta
   *          ulteriori spostamenti */
  public abstract int effetto(int ultimoDado);

  /** Ritorna vero se e solo se il turno del giocatore che arriva
   *  su questa casella e' finito (caselle NORMALE e PARTENZA).
   *  @return vero se il turno finisce arrivando su questa casella */
  public abstract boolean turnoFinito();

  /** Ritorna una descrizione della casella che informa riguardo
   *  al suo effetto.
   *  @return descrizione della casella */
  public abstract String descrizione();
}
