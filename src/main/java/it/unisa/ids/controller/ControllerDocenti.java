/**
 * @file ControllerDocenti.java
 * @brief Definizione della classe ControllerDocenti per la gestione della schermata dei docenti.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;

/**
 * @brief Controller della schermata di gestione dei docenti.
 *
 * Riceve le azioni dell'amministratore dalla SchermataDocenti e le traduce in
 * chiamate all'Archivio: registrazione, modifica, rimozione, visualizzazione e ricerca dei docenti.
 * Dopo ogni operazione confermata salva
 * l'archivio tramite Memoria (RF15.1). Gli errori sono mostrati con
 * finestre di dialogo.
 */
public class ControllerDocenti {

    /**@brief Archivio centrale contenente docenti, aule e prenotazioni. */
    private Archivio archivio;

    /**@brief Gestore della persistenza per il salvataggio dell'archivio. */
    private Memoria memoria;

    /**
     * @brief Costruisce il controller dei docenti.
     *
     * Viene creato da ControllerPrincipale quando apre la SchermataDocenti.
     *
     * @param archivio L'archivio condiviso da tutte le schermate.
     * @param memoria  L'istanza di Memoria da usare per salvare l'archivio.
     */
    public ControllerDocenti(Archivio archivio, Memoria memoria) {
        this.archivio = archivio;
        this.memoria = memoria;
    }

    /**
     * @brief Registra un nuovo docente con i dati inseriti nei campi (RF1).
     *
     * Se un dato manca o l'email non termina con "@unisa.it" (RF1.2) non registra
     * il docente e indica il dato da correggere. Se l'email è già usata mostra
     * un messaggio di errore (RF1.3). Usa ElencoDocenti.inserisciDocente(); se
     * l'inserimento riesce salva l'archivio.
     */
    public void registraDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Salva le modifiche a nome, cognome ed email del docente selezionato (RF2).
     *
     * Usa ElencoDocenti.modificaDocente(); se l'email non è valida o è già usata
     * da un altro docente mostra un messaggio di errore (RF2.3). Se la modifica
     * riesce salva l'archivio.
     * I campi lasciati vuoti mantengono il valore attuale del docente (RF2.4).
     */
    public void salvaModifiche() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove il docente selezionato e tutte le sue prenotazioni (RF3).
     * Chiede conferma all'amministratore; se confermato chiama
     * Archivio.rimuoviDocente() (RF3.2) e salva l'archivio.
     */
    public void rimuoviDocenteSelezionato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti il cui cognome o email contiene il testo inserito (RF5).
     *
     * Usa ElencoDocenti.cercaDocente() (RF5.1) e mostra i risultati nella
     * tabella, ordinati per cognome e nome (RF5.2).
     */
    public void cercaDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Svuota il filtro di ricerca e mostra tutti i docenti registrati (RF4).
     *
     * Usa ElencoDocenti.getTuttiIDocenti() e mostra i risultati nella tabella,
     * ordinati per cognome e nome (RF4.1).
     */
    public void mostraTuttiIDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Svuota i campi del riquadro "Dettagli Docente".
     */
    public void pulisciCampi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiude la schermata dei docenti e torna alla schermata principale.
     */
    public void tornaAllaHome() {
        throw new UnsupportedOperationException("Da implementare");
    }
}