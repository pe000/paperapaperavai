import java.util.HashSet;
import java.util.Set;

/**
 * Rilevatore di cicli (versione semplificata, separata dal motore).
 *
 * Durante un turno un giocatore puo' essere spinto da casella in
 * casella dagli effetti (AVANTI, INDIETRO, RADDOPPIA, RITIRA...).
 * Se la tavola fosse fatta male potrebbe succedere un ciclo infinito
 * (per esempio: casella 10 AVANTI 8 e casella 18 INDIETRO 8, oppure
 * un rimbalzo dal traguardo che riporta su una casella RADDOPPIA gia'
 * visitata con lo stesso dado).
 *
 * Questa classe tiene traccia degli stati gia' visti in un turno,
 * dove uno stato e' la coppia (casella, valore del dado). Se uno
 * stato si ripete, siamo in un ciclo: il metodo registra() ritorna
 * false e il motore deve fermare gli effetti del turno.
 *
 * Uso:
 *   ControlloCicli cicli = new ControlloCicli();
 *   cicli.reset();                       // a ogni nuovo tiro di dado
 *   if (!cicli.registra(casella, dado))   // true = stato nuovo, false = ciclo!
 *     ...ferma gli effetti...
 */
public class ControlloCicli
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
