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
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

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
            mostraErrore("Errore di caricamento", "Impossibile caricare l'archivio", e.getMessage());
        }
    }
    
    /**
     * @brief Apre la schermata di gestione dei docenti (SchermataDocenti).
     */
    public void apriSchermataDocenti() {
        try{
            Parent rootHome = lblStato.getScene().getRoot();
            Stage stage = (Stage) lblStato.getScene().getWindow();
            ControllerDocenti controller = new ControllerDocenti(archivio, memoria, rootHome);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/ids/SchermataDocenti.fxml"));
            loader.setController(controller);
            Parent root = loader.load();
            controller.inizializza();
            stage.setTitle("Gestione Docenti");
            stage.getScene().setRoot(root);
        }catch(IOException e){
            mostraErrore("Errore di apertura.", "Impossibile aprire la schermata dei docenti", e.getMessage());
        }
    }
    
    /**
     * @brief Apre la schermata di gestione delle aule (SchermataAule).
     */
    public void apriSchermataAule() {
        try {
            Parent rootHome = lblStato.getScene().getRoot();
            Stage stage = (Stage) lblStato.getScene().getWindow();
            ControllerAule controller = new ControllerAule(archivio, memoria, rootHome);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/ids/SchermataAule.fxml"));
            loader.setController(controller);
            Parent root = loader.load();
            controller.inizializza();
            stage.setTitle("Gestione Aule");
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            mostraErrore("Errore di apertura", "Impossibile aprire la schermata delle aule", e.getMessage());
        }
    }
    
    /**
     * @brief Apre la schermata di gestione delle prenotazioni (SchermataPrenotazioni)
     */
    public void apriSchermataPrenotazioni() {
        try {
            Parent rootHome = lblStato.getScene().getRoot();
            Stage stage = (Stage) lblStato.getScene().getWindow();
            ControllerPrenotazioni controller = new ControllerPrenotazioni(archivio, memoria, rootHome);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/ids/SchermataPrenotazioni.fxml"));
            loader.setController(controller);
            Parent root = loader.load();
            controller.inizializza(); 
            stage.setTitle("Gestione Prenotazioni");
            stage.getScene().setRoot(root);
        } catch(IOException e) {
            mostraErrore("Errore di apertura", "Impossibile aprire la schermata delle prenotazioni", e.getMessage());
        }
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
    
    /**
     * @brief Mostra una finestra di dialogo di errore (NF3).
     * 
     * @param titolo Il titolo della finestra.
     * @param intestazione Il testo in grassetto in alto.
     * @param messaggio Il dettaglio dell'errore.
     */
    private void mostraErrore(String titolo, String intestazione, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
