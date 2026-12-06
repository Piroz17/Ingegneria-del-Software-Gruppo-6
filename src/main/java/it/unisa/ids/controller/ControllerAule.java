/**
 * @file ControllerAule.java
 * @brief Definizione della classe ControllerAule per la gestione della schermata delle aule.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;

/**
 * @brief Controller della schermata di gestione delle aule.
 *
 * Riceve le azioni dell'amministratore dalla SchermataAule e le traduce in
 * chiamate all'Archivio: registrazione, modifica, rimozione e ricerca delle aule e delle aule disponibili.
 * Dopo ogni operazione confermata salva
 * l'archivio tramite Memoria (RF15.1). Gli errori sono mostrati con
 * finestre di dialogo.
 */
public class ControllerAule {

    /**@brief Archivio centrale contenente docenti, aule e prenotazioni. */
    private Archivio archivio;

    /**@brief Gestore della persistenza per il salvataggio dell'archivio. */
    private Memoria memoria;

    /**
     * @brief Costruisce il controller delle aule.
     *
     * Viene creato da ControllerPrincipale quando apre la SchermataAule.
     *
     * @param archivio L'archivio condiviso da tutte le schermate.
     * @param memoria  L'istanza di Memoria da usare per salvare l'archivio.
     */
    public ControllerAule(Archivio archivio, Memoria memoria) {
        this.archivio = archivio;
        this.memoria = memoria;
    }

    /**
     * @brief Registra una nuova aula con i dati inseriti nei campi (RF6).
     *
     * Se un dato manca o non è valido (es. capienza non positiva) non registra
     * l'aula e indica il dato da correggere. Se il codice è già usato mostra
     * un messaggio di errore (RF6.2). Se l'inserimento riesce salva l'archivio.
     */
    public void registraAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Salva le modifiche a nome e capienza dell'aula selezionata (RF7).
     *
     * I campi lasciati vuoti mantengono il valore attuale dell'aula (RF7.3):
     * il controller passa a ElencoAule::modificaAula il nome e la capienza
     * attuali al posto dei campi vuoti. Se la modifica riesce salva l'archivio.
     */
    public void salvaModifiche() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove l'aula selezionata e tutte le sue prenotazioni (RF8).
     *
     * Chiede conferma all'amministratore; se confermato chiama
     * Archivio::rimuoviAula e salva l'archivio.
     */
    public void rimuoviAulaSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule secondo i filtri inseriti (RF9).
     *
     * Usa ElencoAule::cercaAule con codice, nome, edificio e capienza minima;
     * i filtri lasciati vuoti non vengono applicati. Mostra i risultati nella
     * tabella, ordinati per edificio e capienza (RF9.3).
     */
    public void cercaAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Svuota i filtri e mostra di nuovo tutte le aule registrate.
     */
    public void mostraTutteLeAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule libere nella data e fascia oraria indicate (RF13).
     *
     * Usa Archivio::getAuleDisponibili e mostra i risultati nella tabella.
     */
    public void cercaAuleLibere() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la schermata delle prenotazioni con l'aula selezionata già scelta.
     */
    public void prenotaAulaSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Svuota i campi del riquadro "Dettagli Aula".
     */
    public void pulisciCampi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiude la schermata delle aule e torna alla schermata principale.
     */
    public void tornaAllaHome() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
