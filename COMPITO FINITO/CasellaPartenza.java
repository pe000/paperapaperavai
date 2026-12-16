// CasellaPartenza.java — ai fini del gioco come una normale
import java.awt.Color;

public class CasellaPartenza extends CasellaNormale
{
  public CasellaPartenza(int indice)
  {  super(indice, Color.lightGray);  }

  public String descrizione()
  {  return "Casella "+indice+": la partenza, qui tutto ha inizio!";  }
}
