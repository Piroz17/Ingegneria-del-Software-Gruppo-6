/**
 * @file ElencoPrenotazioni.java
 * @brief Gestisce le prenotazioni delle aule registrate nel sistema.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.Iterator;

/**
 * @class ElencoPrenotazioni
 * @brief Contenitore e gestore delle prenotazioni delle aule del dipartimento.
 *
 * Gestisce le prenotazioni, controlla le sovrapposizioni di aula e docente, 
 * i metodi di eliminazione a cascata hanno visibilità di package e li chiama solo 
 * @ref Archivio.
 */
public class ElencoPrenotazioni implements Serializable {
    /** Lista delle prenotazioni registrate nel sistema. */
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce un nuovo elenco prenotazioni vuoto.
     * 
     * @post l'elenco è vuoto.
     */
    public ElencoPrenotazioni() {
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Inserisce una prenotazione singola o una serie settimanale.
     *
     * Se @p dataFineRicorrenza è @c null inserisce una prenotazione singola;
     * altrimenti genera un nuovo identificativo di serie e crea una prenotazione
     * per ogni settimana, fino a @p dataFineRicorrenza inclusa.
     * Controlla le sovrapposizioni sia dell'aula (RF11.2) sia del docente (RF11.4):
     * se c'è anche un solo conflitto non inserisce nulla (RF11.3).
     * 
     * @pre p non è nullo e i suoi dati sono validi.
     *
     * @post Se la lista restituita è vuota, la prenotazione (o l'intera serie) è presente nel sistema senza conflitti di aula o docente.
     * @post Se la lista non è vuota, lo stato delle prenotazioni nel sistema rimane invariato. 
     *
     * @param p                  La prenotazione da inserire (per una serie, la prima occorrenza).
     * @param dataFineRicorrenza Data della fine della ricorrenza
     * @return Le date in conflitto (RF11.3); lista vuota se l'inserimento è riuscito.
     */
    public List<LocalDate> inserisciPrenotazione(Prenotazione p, LocalDate dataFineRicorrenza) {
        
        // Dichiarazioni liste utili. Aggiunte è un arraylist contente tutte le prenotazioni da aggiungere,
        // Conflitti invece conterrà tutti i LocalDate in conflitto.
        List<Prenotazione> aggiunte = new ArrayList<>();
        List<LocalDate> conflitti = new ArrayList<>();
        
        // Se dataFineRicorrenza è null, diamo per scontato che non vogliamo aggiungere più di un elemento. Semplice.
        // Altrimenti, generiamo un randomUUID per ogni nuova istanza di prenotazione simile a quella data come parametro,
        // e poi inseriamo passo passo una prenotazione ogni settimana fino a quando non si raggiunge la data di fine ricorrenza.
        if (dataFineRicorrenza == null) {
            aggiunte.add(p);
        } else {
            String serieId = UUID.randomUUID().toString();
            LocalDateTime datainizio = p.getInizio();
            LocalDateTime datafine = p.getFine();
                    
            while (!datainizio.toLocalDate().isAfter(dataFineRicorrenza)) {
                
                Prenotazione occorrenza = new Prenotazione(p.getResponsabile(), p.getNome(), p.getTipo(), datainizio, datafine, p.getAula(), serieId);

                aggiunte.add(occorrenza);
                datainizio = datainizio.plusWeeks(1);
                datafine = datafine.plusWeeks(1);
            }
        }    
        
        // Controllo dei conflitti.
        // Per ogni prenotazione c in aggiunte, controlliamo una prenotazione ex in this.prenotazioni in ricerca di conflitti.
        // Nel caso venga rilevato un conflitto, la boolean conflitto viene impostata a true e il processo si interrompe.
        // La LocalDate interessata viene aggiunta alla lista conflitti.
        for (Prenotazione c : aggiunte) {
            boolean conflitto = false;
            for (Prenotazione ex : this.prenotazioni) {
                if (ex.siSovrappone(c)) {
                    conflitto = true;
                    break; 
                }
            }
            if (conflitto) {
                conflitti.add(c.getInizio().toLocalDate());
            }
        }
        
        // Se conflitti registra tutte le nuove aggiunte.
        if (conflitti.isEmpty()) {
            this.prenotazioni.addAll(aggiunte);
        }
        
        // Ritorna i conflitti.
        return conflitti;
    }
    
    /**
     * @brief Modifica una prenotazione esistente (RF17).
     * 
     * Sostituisce la prenotazione individuata dal @p codice con la prenotazione indicata in @p aggiornata.
     * Se @p modificaSerieFutura è @c true e la prenotazione fa parte di una serie, a ogni occorrenza futura della serie applica 
     * l'aula e l'orario di @p aggiornata, mantenendo la data di ciascuna (RF17.4).
     * Nel controllo delle sovrapposizioni di aula e docente ignora le prenotazioni che sta modificando. 
     * 
     * @pre codice è il codice di una prenotazione esistente.
     * @pre aggiornata non è nulla e i suoi dati sono validi.
     *
     * @post Se la lista restituita è vuota, la prenotazione (ed eventualmente le occorrenze future della serie) è stata modificata.
     * @post Se la lista non è vuota, lo stato delle prenotazioni nel sistema rimane invariato. 
     * 
     * @param codice                Il codice della prenotazione da modificare.
     * @param aggiornata            La prenotazione che dovrà sostituire quella modificata.
     * @param modificaSerieFutura   Se modificare istanze future.
     * @return Le date in conflitto (RF17.2); lista vuota se la modifica è riuscita.
     *  @throws IllegalArgumentException Se non esiste una prenotazione con quel codice.
     */
    public List<LocalDate> modificaPrenotazione(String codice, Prenotazione aggiornata, boolean modificaSerieFutura){
        
        // Dichiarazioni variabili utili. La lista sostituisci serve a registrare le prenotazioni da sostituire,
        // La lista nuovo contiene le nuove prenotazioni modificate, e target è la lista campione in caso di modificaSerieFutura,
        // Mentre invece in caso opposto agisce da target singolare.
        List<Prenotazione> sostituisci = new ArrayList<>();
        List<Prenotazione> nuovo = new ArrayList<>();
        Prenotazione target = null;
        
        // Ricerca prenotazione target
        for (Prenotazione p : this.prenotazioni) {
            if (p.getCodice().equals(codice)) {
                target = p;
                break;
            }
        }
        
        if (target == null) {
            throw new IllegalArgumentException("Nessuna prenotazione con codice " + codice);
        }

        sostituisci.add(target);
        
        // Inizializzazione della prenotazione "principale" ovvero campione per le prenotazioni future da aggiungere in nuovo.
        Prenotazione principale = new Prenotazione(aggiornata.getResponsabile(), aggiornata.getNome(), aggiornata.getTipo(), aggiornata.getInizio(), aggiornata.getFine(), aggiornata.getAula(), target.getSerieId());
        nuovo.add(principale);
        
        // Se istruito a modificare la serie futura, il metodo controlla prima che ci sia un SerieId valido, e poi continua nel ciclo for.
        // Il ciclo for è semplice e consiste nella inserzione di una nuova prenotazione appositamente nominata "prenotazioneaggiornata".
        if (modificaSerieFutura && target.getSerieId() != null) {
            
            for (Prenotazione p : this.prenotazioni) {
                if (target.getSerieId().equals(p.getSerieId()) && p.getInizio().isAfter(target.getInizio())) {
                    sostituisci.add(p);

                    LocalDate dataoccorrenza = p.getInizio().toLocalDate();
                    LocalDateTime nuovoinizio = dataoccorrenza.atTime(aggiornata.getInizio().toLocalTime());
                    LocalDateTime nuovafine = dataoccorrenza.atTime(aggiornata.getFine().toLocalTime());
                
                    Prenotazione prenotazioneaggiornata = new Prenotazione(p.getResponsabile(), p.getNome(), p.getTipo(), nuovoinizio, nuovafine, aggiornata.getAula(), p.getSerieId());

                    nuovo.add(prenotazioneaggiornata);
                }
            }
        }
        
        // Controllo dei conflitti. Creo una lista in cui verranno inseriti I conflitti, in formato LocalDate così che il metodo la dia in return.
        // Il ciclo for esegue un controllo per ogni prenotazione c nella lista nuovo una prenotazione d nella lista this.prenotazioni.
        // Nel caso che viene trovato un conflitto con una prenotazione esistente, il boolean conflitto diventa true e successivamente l'elemento
        // Viene aggiunto in conflitti.
        List<LocalDate> conflitti = new ArrayList<>();
        for (Prenotazione c : nuovo) {
            boolean conflitto = false;

            for (Prenotazione d : this.prenotazioni) {
                if (!sostituisci.contains(d) && d.siSovrappone(c)) {
                    conflitto = true;
                    break;
                }
            }
            
            for (Prenotazione n : nuovo) {
                if (!n.equals(c) && n.siSovrappone(c)) {
                    conflitto = true;
                    break;
                }
            }
            
            if (conflitto && !conflitti.contains(c.getInizio().toLocalDate())) {
                conflitti.add(c.getInizio().toLocalDate());
            }
        }
        
        // Se conflitti è una lista vuota, allora l'operazione può essere compiuta con successo.
        if (conflitti.isEmpty()) {
            this.prenotazioni.removeAll(sostituisci);
            this.prenotazioni.addAll(nuovo);
        }
        
        // Riporta i conflitti. Nel caso l'if precedente sia stato eseguito, la lista in return dovrebbe essere vuota.
        return conflitti;
    }

    /**
     * @brief Elimina una prenotazione (RF12).
     *
     * Elimina la prenotazione individuata da @p codice.
     * Se @p eliminaSerieFutura è @c true e la prenotazione fa parte di una serie,
     * elimina anche tutte le occorrenze future della serie (RF12.2).
     * 
     * @pre codice non è nullo.
     *
     * @post Se il risultato è @c true, la prenotazione (ed eventualmente le occorrenze future della serie) non è più presente nel sistema.
     * @post Se il risultato è @c false, lo stato delle prenotazioni nel sistema rimane invariato. 
     *
     * @param codice             Il codice della prenotazione da eliminare.
     * @param eliminaSerieFutura Se @c true elimina anche le occorrenze future della serie.
     * @return @c true se la prenotazione è stata eliminata, @c false se non esiste.
     */
    public boolean eliminaPrenotazione(String codice, boolean eliminaSerieFutura) {
        
        // Ricerca prenotazione target
        Prenotazione target = null;
        for (Prenotazione p : this.prenotazioni) { 
            if (p.getCodice().equals(codice)) {
                target = p;
                break;
            }
        }
        
        // Se non trova l'elemento, usciamo prima di compiere ulteriori azioni.
        if (target == null) {
            return false; 
        }
        
        // Creo una lista che conterrà gli elementi da rimuovere. Inizialmente avevo pensato di eliminarli nel ciclo for,
        // Ma può portare a degli errori durante l'esecuzione. Questo metodo è più sicuro.
        List<Prenotazione> rimuovi = new ArrayList<>();
        rimuovi.add(target);
        
        if (eliminaSerieFutura && target.getSerieId() != null ) {
            for (Prenotazione p : this.prenotazioni) {
                if (target.getSerieId().equals(p.getSerieId()) && p.getInizio().isAfter(target.getInizio())) {
                    rimuovi.add(p);
                }
            }
        }
        
        // removeAll() è utililizzato perché permette la rimozione di una lista di elementi
        this.prenotazioni.removeAll(rimuovi);
        return true;
    }  

    /**
     * @brief Restituisce le prenotazioni non ancora decorse (RF14.1).
     *
     * Le prenotazioni sono ordinate per data e ora di inizio.
     * I due parametri sono filtri facoltativi (RF14.3): se @p aula è @c null
     * non si filtra per aula, se @p docente è @c null non si filtra per docente.
     * Se sono entrambi @c null restituisce tutte le prenotazioni non decorse.
     *
     * @param aula    L'aula di cui mostrare le prenotazioni, oppure @c null per non filtrare.
     * @param docente Il docente di cui mostrare le prenotazioni, oppure @c null per non filtrare.
     * 
     * @post contiene solo prenotazioni con inizio successivo all'istante attuale, che rispettano i filtri non nulli, ordinate per data e ora (RF14);
     * @return La lista delle prenotazioni non decorse che rispettano i filtri, eventualmente vuota.
     */
    public List<Prenotazione> getPrenotazioniNonDecorse(Aula aula, Docente docente) {
        
        List<Prenotazione> risultato = new ArrayList<>();
        LocalDateTime ora = LocalDateTime.now(); // Ritorna che ora e' adesso.

        for (Prenotazione p : this.prenotazioni) {
            if ( (p.getInizio().isAfter(ora)) && (aula == null || p.getAula().equals(aula)) && (docente == null || p.getResponsabile().equals(docente)) ) {
                int pos = 0;
                
                // Ordinamento manuale svolto con un while
                while (pos < risultato.size() && !risultato.get(pos).getInizio().isAfter(p.getInizio())) {
                    pos++;
                }

                risultato.add(pos, p);
            }
        }
        return risultato;
    }
    
    /**
     * @brief Verifica se un'aula è occupata in una fascia oraria.
     *
     * @param aula   L'aula da controllare.
     * @param inizio Data e ora di inizio della fascia oraria.
     * @param fine   Data e ora di fine della fascia oraria.
     * 
     * @pre aula != null; inizio è prima di fine.
     * @post restituisce true se e solo se esiste una prenotazione dell'aula nella fascia oraria indicate.
     * 
     * @return @c true se l'aula ha almeno una prenotazione sovrapposta alla fascia indicata,
     *         @c false se è libera.
     */
    public boolean isAulaOccupata(Aula aula, LocalDateTime inizio, LocalDateTime fine) {
        
        // L'aula è occupata se una sua prenotazione si sovrappone alla fascia indicata.
        for (Prenotazione p : this.prenotazioni) {
            if (p.getAula().equals(aula) && p.siSovrapponeOrario(inizio, fine)) {
                return true;
            }
        }
        return false;
        
    }

    /**
     * @brief Elimina tutte le prenotazioni di un docente (RF3.2).
     *
     * Metodo con visibilità di package: viene invocato esclusivamente da
     * @ref Archivio.rimuoviDocente(), così un docente non può essere rimosso
     * lasciando nell'archivio le sue prenotazioni.
     *
     * @param docente Il docente di cui eliminare tutte le prenotazioni, passate e future.
     * 
     * @pre docente != null
     * @post nell'elenco non esistono più prenotazioni riferite a docente.
     */
    void eliminaPrenotazioniDocente(Docente docente) {
        
        Iterator<Prenotazione> i = this.prenotazioni.iterator();
        
        // Per ogni iterazione, eseguo un controllo semplice e rimuovo qualsiasi elemento idoneo. 
        while (i.hasNext()) {
            if (i.next().getResponsabile().equals(docente)) {
                i.remove();
            }
        }
        
    }

    /**
     * @brief Elimina tutte le prenotazioni di un'aula (RF8.2).
     *
     * Metodo con visibilità di package: viene invocato esclusivamente da
     * @ref Archivio.rimuoviAula(), così un'aula non può essere rimossa
     * lasciando nell'archivio le sue prenotazioni.
     *
     * @param aula L'aula di cui eliminare tutte le prenotazioni, passate e future.
     * 
     * @pre aula != null
     * @post nell'elenco non esistono più prenotazioni nell'aula indicata.
     */
    void eliminaPrenotazioniAula(Aula aula) {
        
        // Questa funzione è molto simile a quella precedente. Cambia solamente il filtro.
        Iterator<Prenotazione> i = this.prenotazioni.iterator();
        
        while (i.hasNext()) {
            if (i.next().getAula().equals(aula)) {
                i.remove();
            }
        }
        
    }
}