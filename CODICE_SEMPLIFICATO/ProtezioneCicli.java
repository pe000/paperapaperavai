/**
 * Strategia opzionale di protezione dai cicli infiniti (estensione
 * del programma, NON essenziale per il suo funzionamento).
 *
 * La consegna assume che la tavola sia ben fatta, cioe' che non
 * esistano cicli infiniti di caselle (per esempio AVANTI 8 /
 * INDIETRO 8 che si rimandano indietro, o un rimbalzo dal traguardo
 * su una casella RADDOPPIA gia' visitata con lo stesso dado).
 * Il motore GiocoOca funziona tranquillamente senza questa protezione:
 * basta non attaccargliela.
 *
 * Per attivarla basta innestare una implementazione di questa
 * interfaccia nel motore:
 *   GiocoOca g = new GiocoOca("oca19.txt", "Mario", "Luigi");
 *   g.setProtezioneCicli(new ControlloCicli()); // opzionale, un "di piu'"
 *
 * L'implementazione concreta e' in ControlloCicli.java: se quel file
 * viene eliminato, GiocoOca continua a compilare e funzionare lo stesso.
 */
public interface ProtezioneCicli
{
  /** Svuota la memoria degli stati visti: da chiamare a ogni nuovo tiro. */
  public void reset();

  /** Registra lo stato (casella, dado) corrente.
   *  @param casella indice della casella corrente
   *  @param dado valore del dado corrente
   *  @return true se lo stato e' nuovo (procedi), false se e' un
   *          ciclo gia' visto (ferma gli effetti del turno) */
  public boolean registra(int casella, int dado);
}
