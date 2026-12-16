import java.awt.Color;

/**
 * Giocatore del gioco dell'oca (versione semplificata).
 * Ha un nome, un colore per il segnalino e una posizione,
 * cioe' l'indice della casella che occupa correntemente.
 */
public class Giocatore
{
  private final String nome;    // nome del giocatore
  private final Color colore;   // colore del segnalino
  private int posizione;        // indice della casella occupata (0..N+1)

  /** Costruisce il giocatore con nome, colore e posizione iniziale.
   *  @param nome nome del giocatore
   *  @param colore colore del segnalino
   *  @param posizione indice della casella di partenza */
  public Giocatore(String nome, Color colore, int posizione)
  {
    this.nome = nome;
    this.colore = colore;
    this.posizione = posizione;
  }

  /** @return nome del giocatore */
  public String nome() { return nome; }

  /** @return colore del segnalino del giocatore */
  public Color colore() { return colore; }

  /** @return indice della casella occupata correntemente */
  public int posizione() { return posizione; }

  /** Sposta il giocatore nella casella di indice dato.
   *  @param posizione nuovo indice di casella del giocatore */
  public void setPosizione(int posizione) { this.posizione = posizione; }
}
