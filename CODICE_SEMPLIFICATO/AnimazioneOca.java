import java.awt.*; 
import java.awt.event.*; 
import javax.swing.*;
import javax.swing.border.*;
import java.io.*;

/** Visualizzatore per il gioco dell'oca. */
public class AnimazioneOca extends JFrame implements ActionListener
{    
  /** Se questo e' vero vengono fatte stampe durante l'esecuzione. */
  public static boolean STAMPA = false; 
  
  /** Pannello col disegno della tavola da gioco. */
  protected TavolaOca tavola;

  /** Array con 2 posti per i due giocatori. Serve per mostrare
   *  la descrizione di quanto accaduto nell'ultima mossa. */
  protected JTextField[] messaggi;

  /** Array con 2 posti con i bottoni per avanzare il gioco. */
  protected JButton[][] gioca;

  /** Array con 2 posti per mostrare i nomi dei due giocatori. */
  protected JLabel[] nome;

  /** Bottone per terminare il programma. */
  protected JButton termina;

  /** Motore del gioco. */
  protected MotoreOca gioco;

  /** Indice, 0 oppure 1, del giocatore corrente.
   *  In ogni momento equivale a gioco.turno() ma lo teniamo
   *  in una variabile per comodita'. */
  protected int giocatore; 

  /** Fase di gioco corrente. */
  protected int fase = 0;

  /** Ultimo movimento del giocatore corrente. Ottenuto dall'ultima
   * chiamata a gioco.calcolaSpostamento(...). */
  protected Spostamento movimento;
        
  /** Tempo da aspettare nella funzione "aspetta" (millisecondi). */
  public static int aspettare = 500; //1000;

  /** Va alla prossima fase di gioco aggiustando di conseguenza
     le abilitazioni dei bottoni. */
  private void prossimaFase()
  {
    gioca[giocatore][fase++].setEnabled(false);
    gioca[giocatore][fase].setEnabled(true);
  }
  
  /** Va alla fase di gioco f aggiustando di conseguenza
     le abilitazioni dei bottoni. */
  private void mettiFase(int f)
  {
    disabilitaBottoniGioco();
    fase = f;
    gioca[giocatore][fase].setEnabled(true);
  }

  /** Disabilita tutti i bottoni relativi al gioco, solo il
     bottone per terminare il programma resta abilitato. */
  private void disabilitaBottoniGioco()
  {
    for (int i=0; i<4; i++) 
    {
      gioca[0][i].setEnabled(false);
      gioca[1][i].setEnabled(false);
    }
  }
  
  /** Se il gioco e' attivo, mostra il messaggio nella finestra,
   *  altrimenti lo mostra sullo standard output. 
   * @param e l'eccezione avvenuta
   */
  public void trattaEccezione(Exception e)
  {
    String msg;
    msg = "Errore: "+e.getClass().getName()+": "+e.getMessage();
    msg = msg + "\nFine del gioco\nVuoi vedere i dettagli dell'eccezione?";
    disabilitaBottoniGioco();
    int k = JOptionPane.showConfirmDialog(null, msg, "Errore", JOptionPane.YES_NO_OPTION);
    if (k==JOptionPane.YES_OPTION) e.printStackTrace();
    System.exit(1);
  }
    
  /** Aspetta un numero di millisecondi pari ad aspettare. */
  public void aspetta()
  {
    try
    {  Thread.sleep(aspettare);  }
    catch(InterruptedException exc)
    {  trattaEccezione(exc);  }
  }
  
  /** Inizializza la finestra grafica del gioco,
   * funzione ausiliaria chiamata dal costruttore. */
  private void init()
  {
    int i, j;

    // Crea la tavola con le caselle
    if (STAMPA)
    {
       System.out.println("Sto per creare la tavola da gioco");
       System.out.println("Usero' le funzioni numeroCaselle, coloreCasella, coloreGiocatore");
    }
    Color[] colori = new Color[gioco.numeroCaselle()+2];
    for (i=0; i<gioco.numeroCaselle()+2; i++)
      colori[i] = gioco.coloreCasella(i);    
    tavola = new TavolaOca(gioco.numeroCaselle()+2, 50, colori, 
       gioco.coloreGiocatore(0), gioco.coloreGiocatore(1));
    if (STAMPA)
    {
       System.out.println("Ho creato la tavola da gioco");
    }

    // Layout grafico
    JPanel aux;
    setLayout(new BorderLayout());
    aux = new JPanel(new FlowLayout());
    aux.add(tavola);
    add(BorderLayout.CENTER, aux);
    messaggi = new JTextField[2];
    nome = new JLabel[2];
    gioca = new JButton[2][];
    for (i=0; i<2; i++)
    {
      gioca[i] = new JButton[4];
      aux = new JPanel(new GridLayout(4,1));
      aux.setBorder(new LineBorder( tavola.coloreGiocatore(i) ));
      messaggi[i] = new JTextField(80); // larghezza in caratteri
      messaggi[i].setEditable(false);
      gioca[i][0] = new JButton("Tira dado");
      gioca[i][1] = new JButton("Sposta giocatore");
      gioca[i][2] = new JButton("Vedi casella di arrivo");
      gioca[i][3] = new JButton("Esegui effetto della casella");
      nome[i] = new JLabel(gioco.nomeGiocatore(i));
      aux.add(nome[i]);
      aux.add(messaggi[i]);
      JPanel auxaux = new JPanel(new GridLayout(1,2));
      for (j=0; j<4; j++)
      {
         auxaux.add(gioca[i][j]);
         gioca[i][j].addActionListener(this);
      }
      aux.add(auxaux);
      if (i==1) add(BorderLayout.SOUTH, aux);
      else add(BorderLayout.NORTH, aux);
    }

    // Bottone per terminare
    termina = new JButton("Esci");
    aux = new JPanel(new FlowLayout());
    JPanel temp = new JPanel(new GridLayout(4,1));
    temp.add(termina);
    temp.add(new JLabel());
    aux.add(temp);
    add(BorderLayout.EAST, aux);
    termina.addActionListener(this);

    // Stato iniziale del gioco    
    if (STAMPA)
    {
       System.out.print("Sto per chiamare la prima volta stabilisciTurno()");
       System.out.println("che dovrebbe ritornare 0");
    }
    stabilisciTurno();
        
    // Rende visibile la finestra
    pack();
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setVisible(true);
  }

  /** Fase 0: il giocatore lancia il dado e ottiene un punteggio D,
     in base al quale dovra' poi avanzare di D caselle. */
  private void azioneFase0()
  {
    if (STAMPA) System.out.println("Fase 0: sto per chiamare tiraDado()");
    int dado = gioco.tiraDado();
    if (STAMPA) System.out.println("  tiraDado() ha dato "+dado);
    messaggi[giocatore].setText("Il dado ha fatto "+dado);
    prossimaFase();
    if (STAMPA) System.out.println("Fase 0: sto per chiamare calcolaSpostamento("+dado+")");
    movimento = gioco.calcolaSpostamento(dado);
    if (STAMPA)
    {
       System.out.println("  calcolaSpostamento ha dato "+movimento);
    }
  }
  
  /** Fase 1: il giocatore va avanti di D caselle gestendo il rimbalzo,
     dove D deriva dalla fase precedente. */
  private void azioneFase1()
  {
    muoviGiocatore(movimento); // sposta sulla tavola
    if (STAMPA)
    {
       System.out.println("Fase 1: sto per chiamare eseguiSpostamento("+movimento.arrivo+")");
    }
    gioco.eseguiSpostamento(movimento.arrivo); // sposta nel gioco
    if (STAMPA) System.out.println("  finita eseguiSpostamento");
    messaggi[giocatore].setText(gioco.nomeGiocatore(giocatore)+" e' arrivato alla casella "+movimento.arrivo);
    prossimaFase();
  }    
  
  /** Fase 2: il giocatore guarda l'effetto della casella d'arrivo
     dopo la fase 1. */
  private void azioneFase2()
  {
    if (STAMPA) System.out.println("Fase 2: sto per chiamare guardaCasella()");
    String casellaArrivo = gioco.guardaCasella();
    if (STAMPA) System.out.println("  guardaCasella ha dato "+casellaArrivo);
    messaggi[giocatore].setText(casellaArrivo);
    prossimaFase();
  }
  
  /** Fase 3: il giocatore esegue l'effetto della casella d'arrivo
     dopo la fase 2. */
  private void azioneFase3()
  {
    if (STAMPA) System.out.println("Fase 3 sto per chiamare fineGioco()");
    if (gioco.fineGioco()) // traguardo
    {
       if (STAMPA) System.out.println("  fineGioco ha detto che e' finito");
       disabilitaBottoniGioco();
       vinceGiocatore();
       return;
    }
    // non fine gioco
    if (STAMPA)
    {
       System.out.println("  fineGioco ha detto che non e' finito");
       System.out.println("Fase 3: sto per chiamare effettoCasella()");
    }
    int effetto = gioco.effettoCasella();
    if (STAMPA) System.out.println("  effettoCasella ha dato "+effetto);
    if (effetto!=0) // avanti indietro raddoppia
    {
      if (STAMPA) 
      {
        System.out.print("Fase3: qui la casella deve essere una tra ");
        System.out.println("avanti indietro raddoppia");
      }
      messaggi[giocatore].setText("Avanti ancora di "+effetto);
      if (STAMPA)
        System.out.println("Fase 3: sto per chiamare calcolaSpostamento("+effetto+")");
      movimento = gioco.calcolaSpostamento(effetto);
      if (STAMPA)
      {
         System.out.print("  calcolaSpostamento ha dato "+movimento);
      }
      mettiFase(1);
      return;
    }
    // qui effetto==0
    if (STAMPA) System.out.println("Fase3: sto per chiamare fineTurno()");
    if (!gioco.fineTurno()) // ritira
    {
      if (STAMPA)
      {
         System.out.println("  fineTurno ha detto no");
         System.out.println("Fase3: qui la casella deve essere ritira");
      }
      mettiFase(0); // per tirare di nuovo
      return;
    }  
    // normale, partenza, fine turno
    if (STAMPA) 
    {
      System.out.println("  fineTurno ha detto si");
      System.out.println("Fase3: qui la casella deve essere normale o partenza");
    }
    messaggi[giocatore].setText("");
    if (STAMPA) System.out.println("Fase3: sto per chiamare cambiaTurno()");
    gioco.cambiaTurno();  // cambia giocatore nel gioco
    if (STAMPA) System.out.println("  eseguita cambiaTurno");
    stabilisciTurno();  // e anche qui di conseguenza
    mettiFase(0);
  }

  /** Gestisce il cambio turno fra i due giocatori sistemando
     di conseguenza le abilitazioni dei bottoni. */
  private void stabilisciTurno()
  {
    if (STAMPA) System.out.println("sto per chiamare turno()");
    giocatore = gioco.turno();
    if (STAMPA) System.out.println("  turno ha detto che tocca a "+giocatore);
    disabilitaBottoniGioco();
    if (STAMPA) System.out.println("sto per chiamare fineGioco()");
    gioca[giocatore][0].setEnabled(!gioco.fineGioco());
    if (STAMPA) System.out.println("  fineGioco dice "+gioco.fineGioco());
  }
  
  /** Animazione dello spostamento del giocatore. */
  private void muoviGiocatore(Spostamento mov)
  {
     int vecchiaPos, i;
     repaint();
     aspetta();
     // spostamento avanti
     int posiz = tavola.posizioneGiocatore(giocatore);
     for (i=0; i<mov.avanti; i++)
     {
        tavola.mettiGiocatore(giocatore, ++posiz);
        aspetta();
     }
     // eventuale rimbalzo
     for (i=0; i<mov.indietro; i++)
     {
        tavola.mettiGiocatore(giocatore, --posiz);
        aspetta();
     }
  }
  
  /** Funzione chiamata quando un giocatore ha vinto.
     Disabilita tutti i bottoni tranne quello per terminare il programma,
     mostra una finestra in sovra-impressione. */
  private void vinceGiocatore()
  {
      messaggi[giocatore].setText(gioco.nomeGiocatore(giocatore)+" ha vinto!!");
      disabilitaBottoniGioco();
      JOptionPane.showMessageDialog(null, 
        gioco.nomeGiocatore(giocatore)+" ha vinto!\nGIOCO FINITO");
  }

  /** Stabilisce che cosa bisogna fare quando l'utente preme
     uno dei bottoni. */
  public void actionPerformed(ActionEvent ev)
  {
    JButton bottone = (JButton)ev.getSource();
    if (bottone==termina)
        System.exit(0);
    else if (bottone==gioca[0][0] || bottone==gioca[1][0])
        azioneFase0();
    else if (bottone==gioca[0][1] || bottone==gioca[1][1])
        azioneFase1();
    else if (bottone==gioca[0][2] || bottone==gioca[1][2])
        azioneFase2();
    else if (bottone==gioca[0][3] || bottone==gioca[1][3])
        azioneFase3();        
  }
  
  /** Costruttore, prende come argomento il motore del gioco.
   * @param motore il motore del gioco, deve essere un oggetto istanza
   *        di una classe che implementa l'interfaccia MotoreOca */
  public AnimazioneOca(MotoreOca motore)
  {
     super();
     gioco = motore;
     init();
  }

  /** Funzione che stampa le istruzioni per l'uso del programma. */
  public static void stampaIstruzioni()
  {
      System.out.println("Necessari questi parametri:");
      System.out.println("1.  nome del file di input");
      System.out.println("2.  nome del primo giocatore");
      System.out.println("3.  nome del secondo giocatore");
      System.out.println("e opzionalmente anche");
      System.out.println("4.  intervallo in millisecondi per l'animazione");
      System.out.println("    (per default "+aspettare+")");
  }
  
  /** Main. Sulla command-line vuole il nome del file di input 
   *  contenente la descrizione della tavola da gioco e i nomi
   *  dei due giocatori. Opzionalmente il numero di millisecondi
   *  che determina la velocita' dell'animazione. 
   *  @param arg gli argomenti provenienti dalla command-line
   */
  public static void main(String[] arg)
  {
    // gestione argomenti
    String nomeFile = null, nomeG1 = null, nomeG2 = null;
    try
    {
      if (arg.length<3)
         throw new ArrayIndexOutOfBoundsException("Argomenti insufficienti: "+arg.length);
      if (arg.length>4)
         throw new ArrayIndexOutOfBoundsException("Troppi argomenti: "+arg.length);
      nomeFile = arg[0];
      nomeG1 = arg[1];
      nomeG2 = arg[2];
      if (arg.length==4)
      {
        int temp = Integer.parseInt(arg[3]);
        if (temp<=0) 
           throw new NumberFormatException("millisecondi non positivi: "+temp);
        if (temp<10)
           System.out.println("Meno di 10 msec sono pochi, tengo "+aspettare);
        else if (temp>10000)
           System.out.println("Piu' di 10000 msec sono troppi, tengo "+aspettare);
        else aspettare = temp;
      }
    }
    catch (ArrayIndexOutOfBoundsException e)
    {  
      System.err.println("Gli argomenti devono essere tre");
      System.err.println(e.getMessage());
      stampaIstruzioni();
    }
    catch (NumberFormatException e)
    {
      System.err.println("Il quarto argomento deve essere un numero positivo");
      System.err.println(e.getMessage());
      stampaIstruzioni();
    }
    // creazione del gioco (comprende la lettura)
    MotoreOca motoreDelGioco = null;
    try
    {
       // VERSIONE SEMPLIFICATA: istanzio il motore GiocoOca di CODICE_SEMPLIFICATO
       // (nella consegna questa riga contiene il placeholder NOMEDELLACLASSE)
       motoreDelGioco = new GiocoOca(nomeFile, nomeG1, nomeG2);
    }
    catch (IOException e)
    {
      System.err.println("Errore relativo alla lettura");
      if (STAMPA) e.printStackTrace(); 
      else System.err.println(e.getMessage());      
    }
    catch (Exception e)
    {
      System.err.println("Impossibile creare il gioco");
      if (STAMPA) e.printStackTrace(); 
      else System.err.println(e.getMessage());
    }
    // parte l'animazione
    AnimazioneOca finestra = null;
    try
    {
      finestra = new AnimazioneOca(motoreDelGioco);
      finestra.setVisible(true);
    }
    catch(Exception e)
    {
      if (finestra!=null) finestra.trattaEccezione(e);
      else if (STAMPA) e.printStackTrace(); 
      else System.err.println(e.getMessage());
    }
  }

}
