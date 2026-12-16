import java.awt.Color;

/** Questa interfaccia elenca tutte le funzioni necessarie
 *  a far funzionare il gioco dell'oca, usate dalla classe
 *  Animazione Oca.
 */
public interface MotoreOca
{
  /** Ritorna un numero casuale da 1 a 6.
   *  @return valore casuale da 1 a 6 */
  public int tiraDado();
  
  /** Ritorna il nome del giocatore dato il suo indice.
   *  @param indice l'indice del giocatore deve 0 oppure 1
   *  @return nome del giocatore */
  public String nomeGiocatore(int indice);
    
  /** Ritorna l'indice, 0 oppure 1, del giocatore corrente.
   *  A inizio gioco deve ritornare 0.
   *  @return indice del giocatore corrente
   */
  public int turno(); 

  /** Ritorna il numero di caselle del gioco, senza contare
   *  partenza e traguardo.
   *  @return numero di caselle */
  public int numeroCaselle();

  /** Ritorna il colore della casella di indice dato:
   *  indice 0 e' la casella di partenza,
   *  indice numeroCaselle()+1 e' la casella di arrivo (traguardo)
   *  indici 1...numeroCaselle() sono le caselle del gioco.
   *  I colori delle caselle devono essere abbastanza chiari perche'
   *  il numero della casella viene scritto sopra in nero.
   *  @param indice l'indice della casella deve
             essere tra 0 e numeroCaselle()+1
   *  @return colore della casella 
   */
  public Color coloreCasella(int indice);
  
  /** Ritorna il colore del giocatore di indice dato.
   *  I colori dei giocatori devono essere abbastanza scuri perche'
   *  il numero del giocatore viene scritto sopra in bianco.
   *  @param indice l'indice del giocatore deve 0 oppure 1
   *  @return colore per il segnalino del giocatore.
   */
  public Color coloreGiocatore(int indice);
  
  /** Ritorna l'indice della casella dove si trova il giocatore di 
   *  indice dato.
   *  @param indice l'indice del giocatore deve 0 oppure 1
   *  @return indice della casella su cui si trova il giocatore
   */
  public int casellaGiocatore(int indice);

  /** Cambia il giocatore corrente.
   *  Chiamando turno() subito prima e subito dopo aver chiamato
   *  questa funzione, si deve ottenere un risultato diverso. */
  public void cambiaTurno();

  /** Ritorna se il giocatore corrente ha finito il suo turno. 
   *  Importante: non deve cambiare il turno, per quello c'e'
   *  la funzione cambiaTurno.
   *  @return true se e solo se il giocatore ha finito il turno. */
  public boolean fineTurno();
      
  /** Ritorna true se e solo il gioco e' finito, cioe'
   *  uno dei due giocatori ha vinto.
   *  @return true se e solo se il gioco e' finito */
  public boolean fineGioco();
  
  /** Ritorna l'indice, 0 oppure 1, del giocatore che ha vinto.
   *  Se nessuno ha vinto puo' ritornare un valore fittizio, per esempio
   *  -999. Questa funzione verra' chiamata solo in caso di gioco finito,
   *  quando un vincitore deve esserci.
     @return indice del giocatore che ha vinto */
  public int vincitore();
  
  /** Calcola lo sostamento che deve fare il giocatore corrente nel caso
   *  in cui gli venga chiesto di avanzare di quantita caselle.
   *  Nota: quantita puo' essere un numero negativo e allora sara' un 
   *  arretramento.  Nel caso in cui quantita e' un numero positivo,
   *  con lo spostamento il giocatore potrebbe superare il traguardo e 
   *  percio' dover rimbalzare indietro.
   *  @param  quantita  numero di caselle da avanzare (puo' essere
   *          negativo e allora si trattera' di arretrare)
   *  @return lo spostamento che bisogna compiere per avanzare
   *          di quantita caselle */
  public Spostamento calcolaSpostamento(int quantita);

  /** 
   *  Muove il giocatore corrente e lo mette nella casella di indice
   *  destinazione.
   *  @param  destinazione indice della casella destinazione
   */
  public void eseguiSpostamento(int destinazione);
  
  /** Ritorna una descrizione della casella dove si trova il giocatore 
   *  corrente. La descrizione deve informare riguardo all'effetto
   *  della casella. Puo' essere fantasiosa a piacere (per esempio nel caso
   *  di tipo RITIRA puo' essere "tira di nuovo il dado" o 
   *  "ma guarda che fortuna puoi tirare di nuovo", ecc.).
   *  @return descrizione della casella */
  public String guardaCasella();
  
  /** Ritorna la quantita di ulteriori caselle di cui il giocatore
   *  corrente deve avanzare per effetto della casella in cui si trova.
   *  In casella AVANTI o INDIETRO ritorna il corrispondente numero
   *  con il segno + se avanti e - se indietro.
   *  In casella RADDOPPIA ritorna il valore dell'ultimo dado tirato
   *  (con il quale e' arrivato su questa casella).
   *  In casella RITIRA o TRAGUARDO ritorna convenzionalmente 0.
   *  In casella PARTENZA o NORMALE ritorna 0, ma il giocatore corrente
   *  ha finito il suo turno (subito dopo, chiamare fineTurno() dara' true).
   *  Per tutti gli altri tipi di caselle, il giocatore corrente non ha
   *  finito il turno (subito dopo, chiamare fineTurno() dara' false).
   *  @return numero di ulteriori caselle da avanzare per effetto
   *          della casella corrente
   */
  public int effettoCasella();
}