import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Legge il file che descrive la tavola di gioco e costruisce
 * direttamente l'array delle caselle (versione semplificata).
 *
 * Ogni riga malformata produce una IOException con il numero di
 * riga e una descrizione chiara del problema (valore non numerico,
 * indice fuori range, argomento mancante o di troppo, tipo sconosciuto,
 * AVANTI/INDIETRO che superano i bordi, FINE mancante...).
 *
 * Formato del file (parole chiave definite in ParoleChiave):
 *   CASELLE_OCA N        prima riga: N = numero di caselle intermedie
 *   i TIPO [S]           caselle speciali: indice i, tipo, argomento S
 *   FINE                 ultima riga
 *
 * Uso: Casella[] caselle = LeggiTavola.leggi("oca19.txt");
 */
public class LeggiTavola implements ParoleChiave
{
  /** Legge il file e ritorna l'array di caselle, di indici da 0
   *  (partenza) a N+1 (traguardo).
   *  @param nomeFile nome del file da cui leggere la tavola
   *  @return array delle caselle della tavola
   *  @throws IOException se il file non esiste, non e' leggibile
   *          o la sua sintassi non e' valida */
  public static Casella[] leggi(String nomeFile) throws IOException
  {
    // leggo tutte le righe del file (senza spazi ai bordi) in una riga sola
    List<String> righe = new ArrayList<String>();
    try
    {
      for (String riga : Files.readAllLines(Paths.get(nomeFile)))
        righe.add(riga.trim());
    }
    catch (java.io.FileNotFoundException e)
    {
      throw new IOException("File della tavola non trovato: "+nomeFile);
    }
    if (righe.isEmpty())
      throw new IOException("File della tavola vuoto: "+nomeFile);

    // prima riga: CASELLE_OCA N
    String[] prima = righe.get(0).split(" +");
    if (prima.length != 2 || !prima[0].equals(PAROLA_CASELLE))
      throw new IOException("Errore riga 1: attesa la parola chiave "+PAROLA_CASELLE+" seguita dal numero di caselle");
    int n = parseIntero(prima[1], 1, "numero di caselle");
    if (n <= 0)
      throw new IOException("Errore riga 1: numero di caselle non valido: "+n);

    // costruisco l'array: partenza, N caselle normali, traguardo
    Casella[] caselle = new Casella[n+2];
    caselle[0] = new Casella(0, Casella.Tipo.PARTENZA, 0);
    for (int i = 1; i <= n; i++)
      caselle[i] = new Casella(i, Casella.Tipo.NORMALE, 0);
    caselle[n+1] = new Casella(n+1, Casella.Tipo.TRAGUARDO, 0);

    // righe centrali: una casella speciale per riga, fino a FINE
    for (int r = 1; r < righe.size(); r++)
    {
      String riga = righe.get(r);
      if (riga.isEmpty())
        continue; // salto le righe vuote
      String[] parti = riga.split(" +");
      if (parti.length == 1 && parti[0].equals(PAROLA_FINE))
        return caselle; // ultima riga: tavola finita
      Casella speciale = leggiCasellaSpeciale(parti, r+1, n);
      caselle[speciale.indice()] = speciale; // sostituisco la casella normale
    }
    throw new IOException("Errore: manca la parola chiave "+PAROLA_FINE+" in fondo al file");
  }

  /** Legge una riga di casella speciale e ritorna la casella corrispondente.
   *  @param parti parole della riga (indice, tipo, [argomento])
   *  @param riga numero di riga nel file, per i messaggi di errore
   *  @param n numero totale di caselle intermedie
   *  @return la casella speciale descritta dalla riga
   *  @throws IOException se la riga non e' valida */
  private static Casella leggiCasellaSpeciale(String[] parti, int riga, int n) throws IOException
  {
    if (parti.length < 2 || parti.length > 3)
      throw new IOException("Errore riga "+riga+": attesi 2 o 3 elementi");

    int indice = parseIntero(parti[0], riga, "indice di casella");
    if (indice < 1 || indice > n)
      throw new IOException("Errore riga "+riga+": indice di casella non valido: "+indice+" (ammessi 1.."+n+")");

    String tipo = parti[1];
    int argomento = 0;

    if (tipo.equals(PAROLA_AVANTI) || tipo.equals(PAROLA_INDIETRO))
    {
      // AVANTI e INDIETRO richiedono l'argomento S > 0
      if (parti.length < 3)
        throw new IOException("Errore riga "+riga+": manca l'argomento per "+tipo);
      argomento = parseIntero(parti[2], riga, "argomento di "+tipo);
      if (argomento < 1)
        throw new IOException("Errore riga "+riga+": argomento non valido: "+argomento);
      if (tipo.equals(PAROLA_AVANTI) && indice+argomento > n)
        throw new IOException("Errore riga "+riga+": AVANTI di "+argomento
            +" dalla casella "+indice+" supera il traguardo");
      if (tipo.equals(PAROLA_INDIETRO) && argomento > indice)
        throw new IOException("Errore riga "+riga+": INDIETRO di "+argomento
            +" dalla casella "+indice+" supera la partenza");
    }
    else if (tipo.equals(PAROLA_RITIRA) || tipo.equals(PAROLA_RADDOPPIA))
    {
      // RITIRA e RADDOPPIA non hanno argomento
      if (parti.length > 2)
        throw new IOException("Errore riga "+riga+": "+tipo+" non vuole argomenti");
    }
    else
      throw new IOException("Errore riga "+riga+": tipo di casella non valido: "+tipo);

    // il tipo e' valido: la factory lo mappa al Casella.Tipo corrispondente
    return Casella.creaDaParola(indice, tipo, argomento);
  }

  /** Converte una stringa in intero; se il valore e' irregolare lancia
   *  IOException con il numero di riga, invece di una NumberFormatException.
   *  @param s la stringa da convertire
   *  @param riga numero di riga del file, per il messaggio di errore
   *  @param cosa descrizione del valore atteso, per il messaggio di errore
   *  @return il numero letto
   *  @throws IOException se la stringa non e' un numero intero valido */
  private static int parseIntero(String s, int riga, String cosa) throws IOException
  {
    try
    {
      return Integer.parseInt(s);
    }
    catch (NumberFormatException e)
    {
      throw new IOException("Errore riga "+riga+": valore non numerico '"+s+"' per "+cosa);
    }
  }
}
