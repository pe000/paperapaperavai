// CasellaIndietro.java
import java.awt.Color;

public class CasellaIndietro extends CasellaSpeciale
{
  public CasellaIndietro(int indice, int s)
  {  super(indice, Color.pink, PAROLA_INDIETRO, s);  }

  public int effetto(int ultimoDado) { return -argomento; }

  public String descrizione()
  {  return "Casella "+indice+": INDIETRO! Torna indietro di "+argomento+" caselle.";  }
}
