/**
 * @file ControllerDocenti.java
 * @brief Definizione della classe ControllerDocenti per la gestione della schermata dei docenti.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;
import it.unisa.ids.logic.Docente;
import it.unisa.ids.logic.EmailNonValidaException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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
    
    /** @brief Radice della schermata principale, da rimettere nella finestra quando si preme Home. */
    private Parent rootHome;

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
     * @param rootHome Radice della schermata principale.
     */
    public ControllerDocenti(Archivio archivio, Memoria memoria, Parent rootHome) {
        this.archivio = archivio;
        this.memoria = memoria;
        this.rootHome = rootHome;
    }

    /**
     * @brief Prepara la schermata dopo il caricamento del file FXML.
     *
     * Collega le colonne della tabella ai dati del docente, mostra tutti i docenti
     * e, quando l'amministratore seleziona una riga, ne copia i dati nei campi.
     *
     * @pre il file FXML è stato caricato (i campi FXML non sono null)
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
        String nome = txtNome.getText().trim();
        String cognome = txtCognome.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty()) {
            mostraErrore("Dati non validi", "Nome mancante", "Inserisci il nome del docente.");
            return;
        }
        if (cognome.isEmpty()) {
            mostraErrore("Dati non validi", "Cognome mancante", "Inserisci il cognome del docente.");
            return;
        }
        if (email.isEmpty()) {
            mostraErrore("Dati non validi", "Email mancante", "Inserisci l'email istituzionale del docente.");
            return;
        }

        Docente nuovo;
        try {
            nuovo = new Docente(email, nome, cognome);
        } catch (EmailNonValidaException e) {
            mostraErrore("Dati non validi", "Email non valida", "L'email deve terminare con @unisa.it.");
            return;
        }

        if (!archivio.getElencoDocenti().inserisciDocente(nuovo)) {
            mostraErrore("Registrazione non riuscita", "Email già registrata", "Esiste già un docente con l'email " + email + ".");
            return;
        }

        salvaArchivio();
        mostraTuttiIDocenti();
        pulisciCampi();
        mostraInfo("Docente registrato", cognome + " " + nome + " è stato registrato.");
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
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraErrore("Nessun docente selezionato", "Seleziona un docente", "Seleziona nella tabella il docente da modificare.");
            return;
        }

        // RF2.4: i campi lasciati vuoti mantengono il valore attuale
        String nome = txtNome.getText().trim();
        String cognome = txtCognome.getText().trim();
        String email = txtEmail.getText().trim();
        if (nome.isEmpty()) {
            nome = selezionato.getNome();
        }
        if (cognome.isEmpty()) {
            cognome = selezionato.getCognome();
        }
        if (email.isEmpty()) {
            email = selezionato.getEmail();
        }

        boolean modificato;
        try {
            modificato = archivio.getElencoDocenti().modificaDocente(selezionato.getEmail(), nome, cognome, email);
        } catch (EmailNonValidaException e) {
            mostraErrore("Dati non validi", "Email non valida", "L'email deve terminare con @unisa.it.");
            return;
        }

        if (!modificato) {
            mostraErrore("Modifica non riuscita", "Email già usata", "L'email " + email + " appartiene a un altro docente.");
            return;
        }

        salvaArchivio();
        mostraTuttiIDocenti();
        pulisciCampi();
        mostraInfo("Docente modificato", "I dati del docente sono stati aggiornati.");
    }

    /**
     * @brief Rimuove il docente selezionato e tutte le sue prenotazioni (RF3).
     * Chiede conferma all'amministratore; se confermato chiama
     * Archivio.rimuoviDocente() (RF3.2) e salva l'archivio.
     */
    public void rimuoviDocenteSelezionato() {
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraErrore("Nessun docente selezionato", "Seleziona un docente", "Seleziona nella tabella il docente da rimuovere.");
            return;
        }

        // IU3: conferma prima della rimozione, con l'avviso sulle prenotazioni
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma rimozione");
        conferma.setHeaderText("Rimuovere " + selezionato.getCognome() + " " + selezionato.getNome() + "?");
        conferma.setContentText("Verranno eliminate anche tutte le prenotazioni di cui è responsabile.");
        Optional<ButtonType> risposta = conferma.showAndWait();
        if (!risposta.isPresent() || risposta.get() != ButtonType.OK) {
            return;
        }

        archivio.rimuoviDocente(selezionato.getEmail());
        salvaArchivio();
        mostraTuttiIDocenti();
        pulisciCampi();
        mostraInfo("Docente rimosso", "Il docente e le sue prenotazioni sono stati eliminati.");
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
        txtEmail.setText("");
        tblDocenti.getSelectionModel().clearSelection();
    }

    /**
     * @brief Torna alla schermata principale.
     */
    public void tornaAllaHome() {
        Stage stage = (Stage) btnHome.getScene().getWindow();
        stage.getScene().setRoot(rootHome);
        stage.setTitle("Prenotazione Aule");
    }

    /**
     * @brief Mostra una tabella con la lista indicata dei docenti.
     */
    private void mostraInTabella(List<Docente> docenti){
        tblDocenti.setItems(FXCollections.observableArrayList(docenti));
        // equals confronta solo l'identificativo: senza refresh la tabella non ridisegna
        // le righe di un oggetto modificato (stesso codice/email, nome diverso)
        tblDocenti.refresh();
    }

    /**
     * @brief Salva l'archivio su file dopo un'operazione confermata (RF15.1).
     *
     * Se il salvataggio non riesce avvisa l'amministratore senza chiudere il programma (NF3).
     */
    private void salvaArchivio() {
        try {
            memoria.salva(archivio);
        } catch (IOException e) {
            mostraErrore("Errore di salvataggio", "Impossibile salvare l'archivio", e.getMessage());
        }
    }

    /**
     * @brief Mostra una finestra di dialogo di errore (IU2).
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

    /**
     * @brief Mostra una finestra di dialogo con l'esito di un'operazione (IU5).
     *
     * @param titolo Il titolo della finestra.
     * @param messaggio Il testo dell'esito.
     */
    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}