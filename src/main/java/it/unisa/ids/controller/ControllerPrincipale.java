/**
 * @file ControllerPrincipale.java
 * @brief Definizione della classe ControllerPrincipale per la gestione della schermata principale.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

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
    
    /** @brief Etichetta in basso che mostra lo stato del caricamento dell'archivio */
    @FXML
    private Label lblStato;
    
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
     * Se memoria.carica() lancia IOException mostra un errore con un Alert e parte con un archivio vuoto (NF3).
     */
    public void inizializza() {
        try {
            archivio = memoria.carica();
            lblStato.setText("Stato: archivio caricato con successo.");
        } catch(IOException e) {
            archivio = new Archivio();
            lblStato.setText("Stato: archivio vuoto (file non leggibile). ");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore di caricamento");
            alert.setHeaderText("Impossibile caricare l'archivio");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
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
