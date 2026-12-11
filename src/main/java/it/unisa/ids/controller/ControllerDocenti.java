/**
 * @file ControllerDocenti.java
 * @brief Definizione della classe ControllerDocenti per la gestione della schermata dei docenti.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;
import it.unisa.ids.logic.Docente;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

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

    /** @brief Pulsante per tornare alla schermata principale. */
    @FXML
    private Button btnHome;

    /** @brief Campo di testo per la ricerca per cognome o email (RF5). */
    @FXML
    private TextField txtRicerca;

    /** @brief Tabella dei docenti, ordinati per cognome e nome (RF4.1). */
    @FXML
    private TableView<Docente> tblDocenti;
   
    /** @brief Colonna del cognome. */
    @FXML
    private TableColumn<Docente, String> colCognome;

    /** @brief Colonna del nome. */
    @FXML
    private TableColumn<Docente, String> colNome;

    /** @brief Colonna dell'email istituzionale. */
    @FXML
    private TableColumn<Docente, String> colEmail;

    /** @brief Campo del nome nel riquadro "Dettagli Docente". */
    @FXML
    private TextField txtNome;

    /** @brief Campo del cognome nel riquadro "Dettagli Docente". */
    @FXML
    private TextField txtCognome;

    /** @brief Campo dell'email nel riquadro "Dettagli Docente". */
    @FXML
    private TextField txtEmail;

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
     * @brief Prepara la schermata dopo il caricamento del file FXML.
     *
     * Collega le colonne della tabella ai dati del docente, mostra tutti i docenti
     * e, quando l'amministratore seleziona una riga, ne copia i dati nei campi.
     *
     * @pre il file FXML è stato caricato (i campi @FXML non sono null)
     */
    public void inizializza() {
        colCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));   // usa getCognome()
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));         // usa getNome()
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));       // usa getEmail()

        // Quando cambia la riga selezionata, copia i dati del docente nei campi
        tblDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, nuovo) -> {
            if (nuovo != null) {
                txtNome.setText(nuovo.getNome());
                txtCognome.setText(nuovo.getCognome());
                txtEmail.setText(nuovo.getEmail());
            }
        });
        mostraTuttiIDocenti();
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
        mostraInTabella(archivio.getElencoDocenti().cercaDocente(txtRicerca.getText()));
    }

    /**
     * @brief Svuota il filtro di ricerca e mostra tutti i docenti registrati (RF4).
     *
     * Usa ElencoDocenti.getTuttiIDocenti() e mostra i risultati nella tabella,
     * ordinati per cognome e nome (RF4.1).
     */
    public void mostraTuttiIDocenti() {
        txtRicerca.setText("");
        mostraInTabella(archivio.getElencoDocenti().getTuttiIDocenti());
    }

    /**
     * @brief Svuota i campi del riquadro "Dettagli Docente".
     */
    public void pulisciCampi() {
        txtNome.setText("");
        txtCognome.setText("");
        txtEmail.setText("null");
        tblDocenti.getSelectionModel().clearSelection();
    }

    /**
     * @brief Chiude la schermata dei docenti e torna alla schermata principale.
     */
    public void tornaAllaHome() {
        Stage stage = (Stage) btnHome.getScene().getWindow();
        stage.close();
    }

    /**
     * @brief Mostra una tabella con la lista indicata dei docenti.
     */
    private void mostraInTabella(List<Docente> docenti){
        tblDocenti.setItems(FXCollections.observableArrayList(docenti));
    }
}