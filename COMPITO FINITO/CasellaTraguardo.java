// CasellaTraguardo.java — chi ci arriva ha vinto
import java.awt.Color;

public class CasellaTraguardo extends Casella
{
  public CasellaTraguardo(int indice)
  {  super(indice, Color.green);  }

  public int effetto(int ultimoDado) { return 0; }
  public boolean turnoFinito() { return false; }

  public String descrizione()
  {  return "Casella "+indice+": il TRAGUARDO, chi ci arriva ha vinto!";  }
}
