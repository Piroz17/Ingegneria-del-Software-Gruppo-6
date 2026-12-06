/**
 * @file ControllerPrincipale.java
 * @brief Definizione della classe ControllerPrincipale per la gestione della schermata principale.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;

/**
 * @brief Controller della schermata principale dell'applicazione (MVC)
 * 
 * All'avvio carica l'archivio tramite l'interfaccia Memoria e gestisce
 * l'apertura delle schermate dedicate a docenti, aule e prenotazioni.
 */
public class ControllerPrincipale {
    
    /**@brief Archivio centrale contenente docenti, aule e prenotazioni. */
    private Archivio archivio;
    
    /**@brief Gestore della persistenza per il salvataggio e il caricamento dell'archivio. */
    private Memoria memoria;
    
    /**
     * @brief Costruisce il controller principale con il gestore di memoria specificato.
     * 
     * @param memoria L'istanza di Memoria da utilizzare per la persistenza dell'archivio.
     */
    
    public ControllerPrincipale(Memoria memoria) {
        this.memoria = memoria;
    }
    
    /**
     * @brief Inizializza il controller caricando l'archivio all'avvio 
     * 
     * Se memoria.carica() lancia IOException mostra un errore con un Alert e parte con un archivio vuoto (NF3).,
     * gestisce l'inizializzazione di un archivio vuoto e la notifica tramite Alert.
     */
    public void inizializza() {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Apre la schermata di gestione dei docenti (SchermataDocenti).
     */
    public void apriSchermataDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Apre la schermata di gestione delle aule (SchermataAule).
     */
    public void apriSchermataAule() {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Apre la schermata di gestione delle prenotazioni (SchermataPrenotazioni)
     */
    public void apriSchermataPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Restituisce l'archivio attualmente caricato.
     * @return L'oggetto Archivio gestito dal controller.
     */
    public Archivio getArchivio() {
        return this.archivio;
    }
    
    /**
     * @brief Restituisce il gestore di memoria associato al controller.
     * @return L'istanza di Memoria.
     */
    public Memoria getMemoria() {
        return this.memoria;
    }
}
