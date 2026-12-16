import java.awt.Color;

/** Giocatore del gioco dell'oca: ha un nome, un colore per il
 *  segnalino e una posizione, cioe' l'indice della casella che
 *  occupa correntemente.
 */
public class Giocatore
{
  /** Nome del giocatore. */
  private String nome;

  /** Colore del segnalino del giocatore. */
  private Color colore;

  /** Indice della casella occupata correntemente (0..N+1). */
  private int posizione;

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

  /** Ritorna il nome del giocatore.
   *  @return nome del giocatore */
  public String nome() { return nome; }

  /** Ritorna il colore del segnalino del giocatore.
   *  @return colore del giocatore */
  public Color colore() { return colore; }

  /** Ritorna l'indice della casella occupata correntemente.
   *  @return indice della casella del giocatore */
  public int posizione() { return posizione; }

  /** Sposta il giocatore nella casella di indice dato.
   *  @param posizione nuovo indice di casella del giocatore */
  public void setPosizione(int posizione) { this.posizione = posizione; }
}
