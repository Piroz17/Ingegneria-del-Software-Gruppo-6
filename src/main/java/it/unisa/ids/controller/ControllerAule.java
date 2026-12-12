/**
 * @file ControllerAule.java
 * @brief Definizione della classe ControllerAule per la gestione della schermata delle aule.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Aula;
import it.unisa.ids.logic.Memoria;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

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
    
    /** @brief Radice della schermata principale, da rimettere nella finestra quando si preme Home. */
    private Parent rootHome;

    /** @brief Pulsante per tornare alla schermata principale. */
    @FXML
    private Button btnHome;

    /** @brief Filtro per codice (RF9.1). */
    @FXML
    private TextField txtFiltroCodice;

    /** @brief Filtro per nome (RF9.1). */
    @FXML
    private TextField txtFiltroNome;

    /** @brief Filtro per edificio (RF9.1). */
    @FXML
    private TextField txtFiltroEdificio;

    /** @brief Filtro per capienza minima (RF9.1). */
    @FXML
    private TextField txtFiltroCapienza;

    /** @brief Data della ricerca delle aule disponibili (RF13). */
    @FXML
    private DatePicker dpData;

    /** @brief Ora di inizio della fascia oraria, nel formato HH:mm. */
    @FXML
    private TextField txtOraInizio;

    /** @brief Ora di fine della fascia oraria, nel formato HH:mm. */
    @FXML
    private TextField txtOraFine;

    /** @brief Capienza minima delle aule disponibili (RF13.2). */
    @FXML
    private TextField txtCapienzaMinima;

    /** @brief Tabella delle aule. */
    @FXML
    private TableView<Aula> tblAule;

    /** @brief Colonna del codice. */
    @FXML
    private TableColumn<Aula, String> colCodice;

    /** @brief Colonna del nome. */
    @FXML
    private TableColumn<Aula, String> colNome;

    /** @brief Colonna dell'edificio. */
    @FXML
    private TableColumn<Aula, String> colEdificio;

    /** @brief Colonna del piano. */
    @FXML
    private TableColumn<Aula, Integer> colPiano;

    /** @brief Colonna della capienza. */
    @FXML
    private TableColumn<Aula, Integer> colCapienza;

    /** @brief Campo del codice nel riquadro "Dettagli Aula". */
    @FXML
    private TextField txtCodice;

    /** @brief Campo del nome nel riquadro "Dettagli Aula". */
    @FXML
    private TextField txtNome;

    /** @brief Campo dell'edificio nel riquadro "Dettagli Aula". */
    @FXML
    private TextField txtEdificio;

    /** @brief Campo del piano nel riquadro "Dettagli Aula". */
    @FXML
    private TextField txtPiano;

    /** @brief Campo della capienza nel riquadro "Dettagli Aula". */
    @FXML
    private TextField txtCapienza;

    /**
     * @brief Costruisce il controller delle aule.
     *
     * Viene creato da ControllerPrincipale quando apre la SchermataAule.
     *
     * @param archivio L'archivio condiviso da tutte le schermate.
     * @param memoria  L'istanza di Memoria da usare per salvare l'archivio.
     * @param rootHome Radice della schermata principale.
     */
    public ControllerAule(Archivio archivio, Memoria memoria, Parent rootHome) {
        this.archivio = archivio;
        this.memoria = memoria;
        this.rootHome = rootHome;
    }

    /**
     * @brief Prepara la schermata dopo il caricamento del file FXML.
     *
     * Collega le colonne della tabella ai dati dell'aula, mostra tutte le aule
     * e, quando l'amministratore seleziona una riga, ne copia i dati nei campi.
     *
     * @pre il file FXML è stato caricato (i campi FXML non sono null)
     */
    public void inizializza() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));       // usa getCodice()
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));           // usa getNome()
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));   // usa getEdificio()
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));         // usa getPiano()
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));   // usa getCapienza()

        // Quando cambia la riga selezionata, copia i dati dell'aula nei campi
        tblAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova != null) {
                txtCodice.setText(nuova.getCodice());
                txtNome.setText(nuova.getNome());
                txtEdificio.setText(nuova.getEdificio());
                txtPiano.setText(String.valueOf(nuova.getPiano()));
                txtCapienza.setText(String.valueOf(nuova.getCapienza()));
            }
        });
        mostraTutteLeAule();
    }

    /**
     * @brief Registra una nuova aula con i dati inseriti nei campi (RF6).
     *
     * Se un dato manca o non è valido (es. capienza non positiva) non registra
     * l'aula e indica il dato da correggere. Se il codice è già usato mostra
     * un messaggio di errore (RF6.2). Se l'inserimento riesce salva l'archivio.
     */
    public void registraAula() {
        String codice = txtCodice.getText().trim();
        String nome = txtNome.getText().trim();
        String edificio = txtEdificio.getText().trim();

        // RF6.5: codice alfanumerico non vuoto
        if (!codice.matches("[A-Za-z0-9]+")) {
            mostraErrore("Dati non validi", "Codice non valido", "Il codice deve contenere solo lettere e numeri.");
            return;
        }
        if (nome.isEmpty()) {
            mostraErrore("Dati non validi", "Nome mancante", "Inserisci il nome dell'aula.");
            return;
        }
        if (edificio.isEmpty()) {
            mostraErrore("Dati non validi", "Edificio mancante", "Inserisci l'edificio dell'aula.");
            return;
        }
        Integer piano = leggiIntero(txtPiano);
        if (piano == null) {
            mostraErrore("Dati non validi", "Piano non valido", "Il piano deve essere un numero intero.");
            return;
        }
        Integer capienza = leggiIntero(txtCapienza);
        if (capienza == null || capienza <= 0) {
            mostraErrore("Dati non validi", "Capienza non valida", "La capienza deve essere un numero maggiore di 0.");
            return;
        }

        Aula nuova = new Aula(codice, nome, edificio, piano, capienza);
        if (!archivio.getElencoAule().inserisciAula(nuova)) {
            mostraErrore("Registrazione non riuscita", "Codice già registrato", "Esiste già un'aula con il codice " + codice + ".");
            return;
        }

        salvaArchivio();
        mostraTutteLeAule();
        pulisciCampi();
        mostraInfo("Aula registrata", "L'aula " + codice + " è stata registrata.");
    }

    /**
     * @brief Salva le modifiche a nome e capienza dell'aula selezionata (RF7).
     *
     * I campi lasciati vuoti mantengono il valore attuale dell'aula (RF7.3):
     * il controller passa a ElencoAule.modificaAula il nome e la capienza
     * attuali al posto dei campi vuoti. Se la modifica riesce salva l'archivio.
     */
    public void salvaModifiche() {
        Aula selezionata = tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna aula selezionata", "Seleziona un'aula", "Seleziona nella tabella l'aula da modificare.");
            return;
        }

        // RF7.3: i campi lasciati vuoti mantengono il valore attuale
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            nome = selezionata.getNome();
        }
        int capienza = selezionata.getCapienza();
        if (!txtCapienza.getText().trim().isEmpty()) {
            Integer letta = leggiIntero(txtCapienza);
            if (letta == null || letta <= 0) {
                mostraErrore("Dati non validi", "Capienza non valida", "La capienza deve essere un numero maggiore di 0.");
                return;
            }
            capienza = letta;
        }

        // RF7.1: codice, edificio e piano non si modificano
        archivio.getElencoAule().modificaAula(selezionata.getCodice(), nome, capienza);

        salvaArchivio();
        mostraTutteLeAule();
        pulisciCampi();
        mostraInfo("Aula modificata", "I dati dell'aula sono stati aggiornati.");
    }

    /**
     * @brief Rimuove l'aula selezionata e tutte le sue prenotazioni (RF8).
     *
     * Chiede conferma all'amministratore; se confermato chiama
     * Archivio.rimuoviAula e salva l'archivio.
     */
    public void rimuoviAulaSelezionata() {
        Aula selezionata = tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna aula selezionata", "Seleziona un'aula", "Seleziona nella tabella l'aula da rimuovere.");
            return;
        }

        // IU3: conferma prima della rimozione, con l'avviso sulle prenotazioni
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma rimozione");
        conferma.setHeaderText("Rimuovere l'aula " + selezionata.getCodice() + "?");
        conferma.setContentText("Verranno eliminate anche tutte le sue prenotazioni.");
        Optional<ButtonType> risposta = conferma.showAndWait();
        if (!risposta.isPresent() || risposta.get() != ButtonType.OK) {
            return;
        }

        archivio.rimuoviAula(selezionata.getCodice());
        salvaArchivio();
        mostraTutteLeAule();
        pulisciCampi();
        mostraInfo("Aula rimossa", "L'aula e le sue prenotazioni sono state eliminate.");
    }

    /**
     * @brief Cerca le aule secondo i filtri inseriti (RF9).
     *
     * Usa ElencoAule.cercaAule con codice, nome, edificio e capienza minima;
     * i filtri lasciati vuoti non vengono applicati. Mostra i risultati nella
     * tabella, ordinati per edificio e capienza (RF9.3).
     */
    public void cercaAule() {
        int capienzaMinima = 0;
        if (!txtFiltroCapienza.getText().trim().isEmpty()) {
            Integer letta = leggiIntero(txtFiltroCapienza);
            if (letta == null || letta < 0) {
                mostraErrore("Filtro non valido", "Capienza non valida", "La capienza minima deve essere un numero.");
                return;
            }
            capienzaMinima = letta;
        }
        mostraInTabella(archivio.getElencoAule().cercaAule(txtFiltroCodice.getText().trim(),
                txtFiltroNome.getText().trim(), txtFiltroEdificio.getText().trim(), capienzaMinima));
    }

    /**
     * @brief Svuota i filtri e mostra di nuovo tutte le aule registrate.
     */
    public void mostraTutteLeAule() {
        txtFiltroCodice.setText("");
        txtFiltroNome.setText("");
        txtFiltroEdificio.setText("");
        txtFiltroCapienza.setText("");
        mostraInTabella(archivio.getElencoAule().getTutteLeAule());
    }

    /**
     * @brief Cerca le aule libere nella data e fascia oraria indicate (RF13).
     *
     * Usa Archivio.getAuleDisponibili() e mostra i risultati nella tabella.
     */
    public void cercaAuleLibere() {
        if (dpData.getValue() == null) {
            mostraErrore("Dati non validi", "Data mancante", "Seleziona la data.");
            return;
        }
        LocalTime oraInizio = leggiOra(txtOraInizio);
        LocalTime oraFine = leggiOra(txtOraFine);
        if (oraInizio == null || oraFine == null) {
            mostraErrore("Dati non validi", "Orario non valido", "Inserisci ora di inizio e di fine nel formato HH:mm.");
            return;
        }
        // UC-13 2A: la fine deve essere successiva all'inizio
        if (!oraFine.isAfter(oraInizio)) {
            mostraErrore("Dati non validi", "Orario non valido", "L'ora di fine deve essere dopo quella di inizio.");
            return;
        }
        int capienzaMinima = 0;
        if (!txtCapienzaMinima.getText().trim().isEmpty()) {
            Integer letta = leggiIntero(txtCapienzaMinima);
            if (letta == null || letta < 0) {
                mostraErrore("Dati non validi", "Capienza non valida", "La capienza minima deve essere un numero.");
                return;
            }
            capienzaMinima = letta;
        }

        LocalDateTime inizio = LocalDateTime.of(dpData.getValue(), oraInizio);
        LocalDateTime fine = LocalDateTime.of(dpData.getValue(), oraFine);
        List<Aula> libere = archivio.getAuleDisponibili(inizio, fine, capienzaMinima);
        mostraInTabella(libere);

        // IU4: messaggio informativo se non ci sono aule libere
        if (libere.isEmpty()) {
            mostraInfo("Nessuna aula disponibile", "Non ci sono aule libere nella fascia oraria indicata.");
        }
    }

    /**
     * @brief Apre la schermata delle prenotazioni con l'aula selezionata già scelta.
     */
    public void prenotaAulaSelezionata() {
        Aula selezionata = tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna aula selezionata", "Seleziona un'aula", "Seleziona nella tabella l'aula da prenotare.");
            return;
        }
        try {
            ControllerPrenotazioni controller = new ControllerPrenotazioni(archivio, memoria, rootHome);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/ids/SchermataPrenotazioni.fxml"));
            loader.setController(controller);
            Parent root = loader.load();
            controller.inizializza();
            controller.selezionaAula(selezionata);
            Stage stage = (Stage) btnHome.getScene().getWindow();
            stage.setTitle("Gestione Prenotazioni");
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            mostraErrore("Errore di apertura", "Impossibile aprire la schermata delle prenotazioni", e.getMessage());
        }
    }

    /**
     * @brief Svuota i campi del riquadro "Dettagli Aula".
     */
    public void pulisciCampi() {
        txtCodice.setText("");
        txtNome.setText("");
        txtEdificio.setText("");
        txtPiano.setText("");
        txtCapienza.setText("");
        tblAule.getSelectionModel().clearSelection();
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
     * @brief Mostra nella tabella la lista di aule indicata.
     * @param aule Le aule da mostrare.
     */
    private void mostraInTabella(List<Aula> aule) {
        tblAule.setItems(FXCollections.observableArrayList(aule));
        // equals confronta solo l'identificativo: senza refresh la tabella non ridisegna
        // le righe di un oggetto modificato (stesso codice/email, nome diverso)
        tblAule.refresh();
    }

    /**
     * @brief Converte il testo di un campo in un numero intero.
     * @param campo Il campo di testo da leggere.
     * @return Il numero letto, oppure null se il testo non è un numero intero.
     */
    private Integer leggiIntero(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * @brief Converte il testo di un campo, per esempio "09:30", in un orario.
     * @param campo Il campo di testo con l'ora nel formato HH:mm.
     * @return L'orario letto, oppure null se il testo non è un orario valido.
     */
    private LocalTime leggiOra(TextField campo) {
        try {
            return LocalTime.parse(campo.getText().trim());
        } catch (DateTimeParseException e) {
            return null;
        }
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
