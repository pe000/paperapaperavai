/** Questa interfaccia contiene come costanti tutte le parole
 * chiave previste nei file di input che descrive le caselle di
 * un gioco dell'oca. Una classe che implementi questa interfaccia ha
 * automaticamente a disposizione tutte le parole chiave.
 */
public interface ParoleChiave
{
  /** Parola chiave che deve stare sulla prima riga del file. */
  String PAROLA_CASELLE = "CASELLE_OCA";
  /** Parola chiave che identifica una casella di tipo AVANTI. */
  String PAROLA_AVANTI = "AVANTI";
  /** Parola chiave che identifica una casella di tipo INDIETRO. */
  String PAROLA_INDIETRO = "INDIETRO";
  /** Parola chiave che identifica una casella di tipo RITIRA. */
  String PAROLA_RITIRA = "RITIRA";
  /** Parola chiave che identifica una casella di tipo RADDOPPIA. */
  String PAROLA_RADDOPPIA = "RADDOPPIA";
  /** Parola chiave che deve stare sull'ultima riga del file. */
  String PAROLA_FINE = "FINE";
}
