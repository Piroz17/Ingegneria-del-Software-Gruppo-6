/**
 * @file ControllerDocenti.java
 * @brief Definizione della classe ControllerDocenti per la gestione della schermata docenti.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Docente;
import it.unisa.ids.logic.Memoria;
import java.util.List;

/**
 * @brief Controller della schermata di gestione dei docenti (MVC).
 * 
 * Riceve le azioni dell'amministratore da ScheramtaDocenti, aggiorna l'Archivio
 * e salva lo stato tramite Memoria dopo ogni inserimento, modifica o rimozione
 * confermata. Conferme, esiti ed errori sono gestiti tramite Alert JavaFX.
 */

public class ControllerDocenti {
    
    /** @brief Archivio centrale contenente docenti, aule e prenotazioni*/
    private Archivio archivio;
    
    /** @brief Gestore della persistenza per il salvataggio dell'archivio. */
    private Memoria memoria;

    /**
     * @brief Costruisce il controller docenti con l'archivio e la memoria specificati.
     * 
     * @param archivio L'archivio centrale del sistema.
     * @param memoria L'istanza di Memoria per il salvataggio persistente.
     */
    public ControllerDocenti(Archivio archivio, Memoria memoria) {
        this.archivio = archivio;
        this.memoria = memoria;
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Inserisce un nuovo docente nell'archivio.
     * 
     * Valida i dati(inclusa l'email), aggiorna l'archivio e richiama
     * memoria.salva(archivio) in caso di conferma.
     * 
     * @param nome Il nome del docente.
     * @param cognome Il cognome del docente.
     * @param email L'indirizzo email istituzionale del docente.
     */
    public void inserisciDocente(String nome, String cognome, String email) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Modifica i dari di un docente già presente nell'archivio.
     * 
     * Dopo la conferma dell'amministratore, aggiorna il docente nell'archivio
     * e salva i dati tramite memoria.salva(archivio).
     * 
     * @param docente Il docente da modificare.
     * @param nuovoNome Il nuovo nome del docente.
     * @param nuovoCognome Il nuovo cognome del docente.
     * @param nuovaEmail Il nuovo indirizzo email del docente.
     */
    public void modificaDocente(Docente docente, String nuovoNome, String nuovoCognome, String nuovaEmail) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Rimuove un docente dall'archivio e le relative prenotazioni associate.
     * 
     * Richiede conferma tramite Alert JavaFX prima di invocare la rimozione
     * sull'archivio e salvare le modifiche co memoria.salva(archivio).
     * 
     * @param docente Il docente da rimuovere.
     */
    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * Cerca i docenti nell'archivio in base a una stringa di filtro.
     * 
     * @param filtro Testo di ricerca (es. nome, cognome o email).
     * @return La lista dei docenti che corrispondono al criterio di ricerca.
     */
    public List<Docente> cercaDocenti(String filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Restituisce l'elenco completo dei docenti presenti in archivio.
     * 
     * @return La lista di tutti i docenti registrati.
     */
    public List<Docente> getTuttiDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }
}

