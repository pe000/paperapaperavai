/** Descrive lo spostamento che deve compiere un giocatore. 
 *  Classe necessaria perche' una funzione in java non puo'
 *  ritornare piu' di un risultato.
 *  Spostamento avanti semplice: avanti>0 e indietro==0.
 *  Spostamento avanti con rimbalzo: avanti>0 e indietro>0.
 *  Spostamento indietro: avanti==0 e indietro>0.
 */
public class Spostamento
{
  /** Numero di caselle da muovere in avanti. */
  public int avanti;
  
  /** Numero di caselle da muovere indietro. */
  public int indietro;
  
  /** Numero della casella di arrivo. */
  public int arrivo;

  /** Costruttore di default, l'oggetto viene creato con i
   *  tre attributi zero. */
  public Spostamento() {}  
  
  /** Ritorna una rappresentazione dello spostamento. */
  public String toString()
  {
    String s = "";
    if (avanti==0 && indietro==0)
      s = "non si muove ";
    if (avanti==0)
      s = "muove solo indietro di "+indietro+" caselle ";
    else if (indietro==0)
      s = "muove solo avanti di "+avanti+" caselle ";
    else // avanti indietro diversi da 0
      s = "muove avanti di "+avanti+" e poi indietro di "+indietro+" caselle ";
    return s + " e arriva alla casella "+arrivo;
  }
}
