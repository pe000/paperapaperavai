// CasellaAvanti.java
import java.awt.Color;

public class CasellaAvanti extends CasellaSpeciale
{
  public CasellaAvanti(int indice, int s)
  {  super(indice, Color.cyan, PAROLA_AVANTI, s);  }

  public int effetto(int ultimoDado) { return argomento; }

  public String descrizione()
  {  return "Casella "+indice+": AVANTI! Avanza ancora di "+argomento+" caselle.";  }
}
