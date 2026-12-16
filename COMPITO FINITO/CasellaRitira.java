// CasellaRitira.java
import java.awt.Color;

public class CasellaRitira extends CasellaSpeciale
{
  public CasellaRitira(int indice)
  {  super(indice, Color.orange, PAROLA_RITIRA, 0);  }

  public int effetto(int ultimoDado) { return 0; }

  public String descrizione()
  {  return "Casella "+indice+": RITIRA! Che fortuna, tira di nuovo il dado.";  }
}
