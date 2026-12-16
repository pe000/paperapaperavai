// CasellaRaddoppia.java
import java.awt.Color;

public class CasellaRaddoppia extends CasellaSpeciale
{
  public CasellaRaddoppia(int indice)
  {  super(indice, Color.yellow, PAROLA_RADDOPPIA, 0);  }

  public int effetto(int ultimoDado) { return ultimoDado; }

  public String descrizione()
  {  return "Casella "+indice+": RADDOPPIA! Raddoppia il dado e avanza ancora.";  }
}
