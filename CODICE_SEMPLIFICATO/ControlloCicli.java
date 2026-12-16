import java.util.HashSet;
import java.util.Set;

/**
 * Implementazione opzionale di ProtezioneCicli (un "di piu'", non
 * essenziali per il funzionamento del programma).
 *
 * Tiene l'insieme degli stati (casella, dado) gia' visti nel turno
 * corrente: se uno stato si ripete siamo in un ciclo infinito (per
 * esempio AVANTI 8 / INDIETRO 8, oppure il rimbalzo dal traguardo che
 * riporta su una casella RADDOPPIA gia' visitata con lo stesso dado)
 * e il metodo registra() ritorna false, fermando gli effetti.
 *
 * Per usarla (opzionale):
 *   GiocoOca g = new GiocoOca("oca19.txt", "Mario", "Luigi");
 *   g.setProtezioneCicli(new ControlloCicli());
 * Senza questa riga il gioco si comporta come previsto dalla consegna.
 */
public class ControlloCicli implements ProtezioneCicli
{
  /** Insieme degli stati (casella, dado) gia' visti nel turno corrente. */
  private final Set<Long> statiVisti = new HashSet<Long>();

  /** Svuota la memoria: da chiamare ogni volta che si tira il dado. */
  public void reset()
  {
    statiVisti.clear();
  }

  /** Registra lo stato (casella, dado) e dice se e' nuovo.
   *  @param casella indice della casella corrente
   *  @param dado valore del dado corrente
   *  @return true se lo stato non era mai stato visto (ok, procedi),
   *          false se e' gia' stato visto (ciclo rilevato: fermati) */
  public boolean registra(int casella, int dado)
  {
    // codifico la coppia in un unico long: casella nei bit alti, dado in quelli bassi
    long stato = ((long) casella << 32) | (dado & 0xffffffffL);
    return statiVisti.add(stato); // add ritorna false se l'elemento esisteva gia'
  }
}
