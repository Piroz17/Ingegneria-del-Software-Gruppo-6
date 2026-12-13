/**
 * @file ControllerPrenotazioni.java
 * @brief Definizione della classe ControllerPrenotazioni per la gestione della schermata delle prenotazioni.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Aula;
import it.unisa.ids.logic.Docente;
import it.unisa.ids.logic.Memoria;
import it.unisa.ids.logic.Prenotazione;
import java.io.IOException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.Parent;

/**
 * @brief Controller della schermata di gestione delle prenotazioni.
 *
 * Riceve le azioni dell'amministratore dalla SchermataPrenotazioni e le traduce
 * in chiamate all'Archivio: inserimento, modifica ed eliminazione delle
 * prenotazioni, singole o ricorrenti, e visualizzazione di quelle non ancora
 * decorse. Dopo ogni operazione confermata salva l'archivio tramite Memoria
 * (RF15.1). Gli errori sono mostrati con finestre di dialogo.
 */
public class ControllerPrenotazioni {

    /** @brief Archivio centrale contenente docenti, aule e prenotazioni. */
    private Archivio archivio;

    /** @brief Gestore della persistenza per il salvataggio dell'archivio. */
    private Memoria memoria;
    
    /** @brief Radice della schermata principale, da rimettere nella finestra quando si preme Home. */
    private Parent rootHome;
    

    /** @brief Bottone per tornare alla schermata principale */
    @FXML
    private Button btnHome;
    
    /** @brief Menu a tendina per scegliere l'aula da prenotare (obbligatoria, RF11.1). */
    @FXML
    private ComboBox<Aula> cmbAula;
    
    /** @brief Menu a tendina per scegliere il docente responsabile (obbligatorio, RF11.1). */
    @FXML
    private ComboBox<Docente> cmbDocente;
    
    /** @brief Tipo attività es. Lezione, Esame, Seminario (obbligatorio). */
    @FXML
    private TextField txtTipo;
    
    /** @brief Denominazione attività, es. Ingegneria del Software (obbligatorio). */
    @FXML
    private TextField txtDenominazione;
    
    /** @brief Campo per l'ora di inizio della prenotazione, nel formato HH:mm (obbligatorio). */
    @FXML
    private TextField txtOraInizio;
    
    /** @brief Campo per l'ora di fine della prenotazione, nel formato HH:mm (obbligatorio). */
    @FXML
    private TextField txtOraFine;
    
    /** @brief Campo per la selezione della data di prenotazione (obbligatorio). */
    @FXML
    private DatePicker dpData;
    
    /** @brief Mostra le prenotazioni in tabella. */
    @FXML
    private TableView<Prenotazione> tblPrenotazioni;
    
    /** @brief Aula, colonna della tabella. */
    @FXML
    private TableColumn<Prenotazione, Aula> colAula;
    
    /** @brief Docente, colonna della tabella. */
    @FXML
    private TableColumn<Prenotazione, Docente> colDocente;
    
    /** @brief Tipo attività, colonna della tabella. */
    @FXML
    private TableColumn<Prenotazione, String> colTipo;
    
    
    /** @brief Serie ricorrente, colonna della tabella. */
    @FXML
    private TableColumn<Prenotazione, Boolean> colRicorrente;
    
    /** @brief Attività, colonna della tabella. */
    @FXML
    private TableColumn<Prenotazione, String> colAttivita;
    
    /** @brief Data, colonna della data delle prenotazioni. */
    @FXML
    private TableColumn<Prenotazione, LocalDate> colData;
    
    /** @brief Inizio prenotazione, dice a che ora inizia una prenotazione. */
    @FXML
    private TableColumn<Prenotazione, LocalTime> colInizio;
    
    /** @brief Fine prenotazione, dice a che ora finisce una prenotazione. */
    @FXML
    private TableColumn<Prenotazione, LocalTime> colFine;
    
    /** @brief Campo per la data di fine ricorrenza (RF11.5: non può precedere la data della prima prenotazione)
     * 
     * Questo campo conta solo se è spuntata chkRicorrente; per 
     * una prenotazione singola viene ignorato
     */
    @FXML
    private DatePicker dpFineRicorrenza;
    
    /** @brief Campo per indicare se è una ricorrenza settimanale */
    @FXML
    private CheckBox chkRicorrente;
    
    /** @brief Quando viene spuntata applica modifica a serie futura altrimenti la modifica vale solo per l'occorrenza selezionata (RF17.4). */
    @FXML
    private CheckBox chkModificaSerie;
    
    /** @brief Tendina per filtrare le prenotazioni per aula (RF14). */
    @FXML
    private ComboBox<Aula> cmbFiltroAula;
    
    /** @brief Tendina per filtrare le prenotazioni per docente (RF14). */
    @FXML
    private ComboBox<Docente> cmbFiltroDocente;
    
    /**
     * @brief Costruisce il controller delle prenotazioni.
     *
     * Viene creato da ControllerPrincipale quando apre la SchermataPrenotazioni.
     *
     * @param archivio L'archivio condiviso da tutte le schermate.
     * @param memoria  L'istanza di Memoria da usare per salvare l'archivio.
     * @param rootHome Radice della schermata principale.
     */
    public ControllerPrenotazioni(Archivio archivio, Memoria memoria, Parent rootHome) {
        this.archivio = archivio;
        this.memoria = memoria;
        this.rootHome = rootHome;
    }

    /**
     * @brief Riempie le tendine di aule e docenti con i dati dell'archivio
     * e prepara anche le colonne e la tabella
     * (va chiamato dopo il load() per evitare NullPointerException).
     */
    public void inizializza() {
        List<Aula> aule = archivio.getElencoAule().getTutteLeAule();
        ObservableList<Aula> auleOsservabili = FXCollections.observableArrayList(aule);
        cmbAula.setItems(auleOsservabili);
        
        List<Docente> docenti = archivio.getElencoDocenti().getTuttiIDocenti();
        ObservableList<Docente> docentiOsservabili = FXCollections.observableArrayList(docenti);
        cmbDocente.setItems(docentiOsservabili);
        
        cmbFiltroAula.setItems(auleOsservabili);
        
        cmbFiltroDocente.setItems(docentiOsservabili);
        
        colAula.setCellValueFactory(new PropertyValueFactory<>("aula"));
        colDocente.setCellValueFactory(new PropertyValueFactory<>("responsabile"));
        colAttivita.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colRicorrente.setCellValueFactory(new PropertyValueFactory<>("ricorrente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colInizio.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        colFine.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        
        tblPrenotazioni.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova != null) {
                mostraNeiCampi(nuova);
            }       
        });
        
         aggiornaTabella();
    }   
    
    /**
     * @brief Preseleziona un'aula nel modulo della nuova prenotazione.
     *
     * Usato quando la schermata viene aperta dal bottone "Prenota Aula
     * Selezionata" della SchermataAule.
     *
     * @param aula L'aula da preselezionare.
     */
    public void selezionaAula(Aula aula) {
        cmbAula.setValue(aula);
    }

    /**
     * @brief Registra una nuova prenotazione con i dati inseriti (RF11).
     *
     * Se un dato obbligatorio manca o non è valido non registra nulla e indica
     * il dato da correggere. Se è selezionato "Ricorrente settimanale" crea una
     * serie fino alla data di fine ricorrenza. Chiama
     * ElencoPrenotazioni.inserisciPrenotazione(): se ci sono conflitti mostra le
     * date in conflitto (RF11.3) e le aule alternative suggerite da
     * Archivio.suggerisciAuleAlternative() (RF16); altrimenti salva l'archivio.
     */
    public void confermaPrenotazione() {
        if(cmbAula.getValue() == null) {
            mostraErrore("Dati non validi", "Aula mancante", "Seleziona un'aula");
            return;
        }
        
        if(cmbDocente.getValue() == null) {
            mostraErrore("Dati non validi", "Docente mancante", "Seleziona un docente");
            return;
        }
        
        if(txtTipo.getText().trim().isEmpty()) {
            mostraErrore("Dati non validi", "Attività mancante", "Inserisci il tipo di attività");
            return;
        }
        
        if(txtDenominazione.getText().trim().isEmpty()) {
            mostraErrore("Dati non validi", "Denominazione mancante", "Inserisci la denominazione");
            return;
        }
        
        if(dpData.getValue() == null) {
            mostraErrore("Dati non validi", "Data mancante", "Seleziona una data");
            return;
        }
        
        LocalTime oraInizio = leggiOra(txtOraInizio);
        LocalTime oraFine = leggiOra(txtOraFine);
        
        if(oraInizio == null) {
            mostraErrore("Dati non validi", "Ora di inizio non valida", "Ora non valida, usa il formato HH:mm");
            return;
        }
        
        if(oraFine == null) {
            mostraErrore("Dati non validi", "Ora di fine non valida", "Ora non valida, usa il formato HH:mm");
            return;
        }
        
        if(!(oraFine.isAfter(oraInizio))) {
            mostraErrore("Dati non validi", "Orario di fine non valido", "L'ora di fine deve essere dopo quella di inizio");
            return;
        }
        
        if(chkRicorrente.isSelected()) {
            if(dpFineRicorrenza.getValue() == null || dpFineRicorrenza.getValue().isBefore(dpData.getValue())) {
                mostraErrore("Dati non validi", "Data di ricorrenza non valida", "Seleziona una data di ricorrenza corretta");   
            return;
            }
        }
        
        LocalDateTime inizio = LocalDateTime.of(dpData.getValue(), oraInizio);
        LocalDateTime fine = LocalDateTime.of(dpData.getValue(), oraFine);
        
        if(inizio.isBefore(LocalDateTime.now())) {
            mostraErrore("Dati non validi", "Inizio nel passato", "La data e l'ora di inizio non possono essere già passate");
            return;
        }
        
        Prenotazione p = new Prenotazione(cmbDocente.getValue(),
        txtDenominazione.getText(), txtTipo.getText(), inizio, fine,
        cmbAula.getValue(), null);
        
        LocalDate fineRicorrenza = null;
        
        if(chkRicorrente.isSelected()) {
            fineRicorrenza = dpFineRicorrenza.getValue();
        }
        
        List<LocalDate> conflitti = archivio.getElencoPrenotazioni().inserisciPrenotazione(p, fineRicorrenza);
        if(!(conflitti.isEmpty())) {
            String messaggio = "Date in conflitto:\n";
            for(LocalDate d : conflitti) {
                messaggio += d + "\n";
            }
            List<Aula> alternative = archivio.suggerisciAuleAlternative(p);
            messaggio += "\nAule alternative libere il" + " " + p.getData().toString() + ":\n";
            for(Aula a : alternative) {
                messaggio += a + "\n";
            }
            if(alternative.isEmpty()) {
                messaggio += "Nessuna aula alternativa disponibile.";  
            }
            mostraErrore("Conflitto", "La prenotazione non è stata registrata", messaggio);
            return;
        }
        
        try {
            memoria.salva(archivio);
            mostraInfo("Prenotazione registrata", "La prenotazione è stata registrata.");
        } catch(IOException e) {
            mostraErrore("Errore di Salvataggio", "Impossibile salvare l'archivio", e.getMessage());
        }
        
        aggiornaTabella();
        pulisciCampi();
    }

    /**
     * @brief Salva le modifiche alla prenotazione selezionata (RF17).
     *
     * I campi lasciati vuoti mantengono il valore attuale della prenotazione
     * (RF17.1). Se è
     * selezionato "Applica modifica a serie futura" la modifica vale per tutte
     * le occorrenze future della serie (RF17.4). Chiama
     * ElencoPrenotazioni.modificaPrenotazione(): se ci sono conflitti mostra le
     * date in conflitto (RF17.2); altrimenti salva l'archivio.
     */
    public void salvaModifica() {
        Prenotazione selezionata = tblPrenotazioni.getSelectionModel().getSelectedItem();
        if(selezionata == null) {
            mostraErrore("Selezione mancante", "Riga non selezionata", "Seleziona dalla tabella una prenotazione da modificare");
            return;
        }
        
        Aula aula = cmbAula.getValue();
        if(aula == null) {
            aula = selezionata.getAula();
        }
        
        Docente docente = cmbDocente.getValue();
        if(docente == null) {
            docente = selezionata.getResponsabile();
        }
        
        String tipo = txtTipo.getText();
        if(tipo.trim().isEmpty()) {
            tipo = selezionata.getTipo();
        }
        
        String nome = txtDenominazione.getText();
        if(nome.trim().isEmpty()) {
            nome = selezionata.getNome();
        }
        
        LocalDate data = dpData.getValue();
        if(data == null) {
            data = selezionata.getData();
        }
        
        LocalTime oraInizio;
        if(txtOraInizio.getText().trim().isEmpty()) {
            oraInizio = selezionata.getOraInizio();
        } else {
            oraInizio = leggiOra(txtOraInizio);
            if(oraInizio == null) {
                mostraErrore("Dati non validi", "Ora di inizio non valida", "Usa il formato HH:mm oppure lascia il campo vuoto");
                return;
            }
        }
        
        LocalTime oraFine;
        if(txtOraFine.getText().trim().isEmpty()) {
            oraFine = selezionata.getOraFine();
        } else {
            oraFine = leggiOra(txtOraFine);
            if(oraFine == null) {
                mostraErrore("Dati non validi", "Ora di fine non valida", "Usa il formato HH:mm oppure lascia il campo vuoto");
                return;
            }
        }
        if(!(oraFine.isAfter(oraInizio))) {
            mostraErrore("Dati non validi", "Orario di fine non valido", "L'ora di fine deve essere dopo quella di inizio");
            return;
        }
        
        LocalDateTime inizio = LocalDateTime.of(data, oraInizio);
        LocalDateTime fine = LocalDateTime.of(data, oraFine);
        
        boolean inizioCambiato = !inizio.equals(selezionata.getInizio());
        boolean inizioPassato = inizio.isBefore(LocalDateTime.now());
        
        if(inizioCambiato && inizioPassato) {
            mostraErrore("Dati non validi", "Inizio nel passato", "La data e l'ora di inizio non possono essere già passate");
            return;
        }
        
        Prenotazione aggiornata = new Prenotazione(docente,
        nome, tipo, inizio, fine,
        aula, selezionata.getSerieId());
        
        List<LocalDate> conflitti = archivio.getElencoPrenotazioni().modificaPrenotazione(
                selezionata.getCodice(), aggiornata, chkModificaSerie.isSelected());

        if (!(conflitti.isEmpty())) {
            String messaggio = "Date in conflitto:\n";
            for (LocalDate d : conflitti) {
                messaggio += d + "\n";
            }
            mostraErrore("Conflitto", "La modifica non è stata salvata", messaggio);
            return;
        }

        try {
            memoria.salva(archivio);
            mostraInfo("Modifica Salvata", "La modifica è stata salvata");
        } catch (IOException e) {
            mostraErrore("Errore di salvataggio", "Impossibile salvare l'archivio", e.getMessage());
        }
        aggiornaTabella();
        pulisciCampi();
    }

    /**
     * @brief Elimina la prenotazione selezionata (RF12).
     *
     * Chiede conferma all'amministratore; se la prenotazione fa parte di una
     * serie chiede anche se eliminare tutte le occorrenze future (RF12.2).
     * Chiama ElencoPrenotazioni.eliminaPrenotazione() e salva l'archivio.
     */
    public void eliminaPrenotazioneSelezionata() {
        Prenotazione selezionata = tblPrenotazioni.getSelectionModel().getSelectedItem();
        
        if(selezionata == null) {
            mostraErrore("Selezione mancante", "Riga non selezionata", "Seleziona una prenotazione dalla tabella");
            return;
        }
      
        boolean eliminaSerie = false;
        
        if(selezionata.isRicorrente()) {
            eliminaSerie = chiediConferma("Prenotazione ricorrente", "Eliminare anche le occorrenze future della serie?\nOK = tutta la serie futura, Cancel = solo questa");
        }
        
        if(!(chiediConferma("Conferma eliminazione", "Eliminare la prenotazione selezionata?"))) {
            return;
        }
        
        archivio.getElencoPrenotazioni().eliminaPrenotazione(selezionata.getCodice(), eliminaSerie);
        
        try {
            memoria.salva(archivio);
            if(eliminaSerie) { 
                mostraInfo("Serie eliminata", "La prenotazione e le occorrenze future della serie sono state eliminate");
            } else {
                mostraInfo("Prenotazione eliminata", "La prenotazione è stata eliminata");
            }
        } catch(IOException e) {
            mostraErrore("Errore di salvataggio", "Impossibile salvare l'archivio", e.getMessage());
        }
        aggiornaTabella();
        pulisciCampi();
    }

    /**
     * @brief Mostra le prenotazioni non decorse filtrate per aula e/o docente (RF14).
     *
     * Usa ElencoPrenotazioni.getPrenotazioniNonDecorse() con l'aula e il docente
     * scelti nei filtri; nessuna scelta nella tendina (null) corrisponde 
     * a nessun filtro (RF14.3).
     */
    public void applicaFiltri() {
        aggiornaTabella();
    }

    /**
     * @brief Azzera i filtri e mostra tutte le prenotazioni non decorse.
     */
    public void mostraTutteLePrenotazioni() {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        aggiornaTabella();
    }

    /**
     * @brief Svuota i campi del riquadro "Nuova / Modifica Prenotazione" e toglie la selezione dalla tabella.
     */
    public void pulisciCampi() {
        cmbAula.setValue(null);
        cmbDocente.setValue(null);
        txtTipo.setText("");
        txtDenominazione.setText("");
        txtOraInizio.setText("");
        txtOraFine.setText("");
        dpData.setValue(null);
        dpFineRicorrenza.setValue(null);
        chkModificaSerie.setSelected(false);
        chkRicorrente.setSelected(false);
        tblPrenotazioni.getSelectionModel().clearSelection();
    }
    
    /**
     * @brief Copia i dati di una prenotazione nei campi del riquadro a destra.
     * 
     * @param p La prenotazione selezionata nella tabella.
     * @pre p != null
     */
    private void mostraNeiCampi(Prenotazione p) {
        cmbAula.setValue(p.getAula());
        cmbDocente.setValue(p.getResponsabile());
        txtTipo.setText(p.getTipo());
        txtDenominazione.setText(p.getNome());
        dpData.setValue(p.getData());
        txtOraInizio.setText(p.getOraInizio().toString());
        txtOraFine.setText(p.getOraFine().toString());
        chkModificaSerie.setSelected(false);
    }

    /**
     * @brief Torna alla schermata principale.
     */
    public void tornaAllaHome() {
        Stage stage = (Stage) btnHome.getScene().getWindow();
        stage.getScene().setRoot(rootHome);
        stage.setTitle("Prenotazione Aule");
    }
    
    /** @brief Aggiorna la tabella prendendo le prenotazioni dall'archivio. */
    private void aggiornaTabella() {
        List<Prenotazione> prenotazioni = archivio.getElencoPrenotazioni().getPrenotazioniNonDecorse(cmbFiltroAula.getValue(), cmbFiltroDocente.getValue());
        ObservableList<Prenotazione> prenotazioniOsservabili = FXCollections.observableArrayList(prenotazioni);        
        tblPrenotazioni.setItems(prenotazioniOsservabili);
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
    
    /**
     * @brief Mostra una finestra di dialogo informativa, ad esempio con l'esito di un'operazione (IU4, IU5). 
     * 
     * @param titolo Il titolo della finestra.
     * @param messaggio Il dettaglio dell'info.
     */
    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
    
    /**
     * @brief Mostra una finestra di conferma con i pulsanti OK e Cancel.
     * 
     * @param titolo Il titolo della finestra di conferma.
     * @param domanda La domanda per chiedere la conferma.
     * 
     * @return true se l'utente preme OK, false se l'utente preme Cancel o chiude la finestra. 
     */
    private boolean chiediConferma(String titolo, String domanda) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(domanda);
        alert.showAndWait();
        return alert.getResult() == ButtonType.OK;
    }
    
    /**
     * @brief Converte il testo scritto dall'utente, per esempio "09:30" (HH:mm),
     * in un LocalTime. Se il testo non è valido restituisce null.
     * 
     * @param campo Il campo di testo che contiene l'ora nel formato HH:mm.
     * @return Un LocalTime oppure un null se il testo non è valido.
     */
    private LocalTime leggiOra(TextField campo) {
        String testo = campo.getText();
        
        if(testo.length() != 5) {
            return null;
        }
        
        if(testo.charAt(2) != ':') {
            return null;
        }
        
        try {
            int ore = Integer.parseInt(testo.substring(0,2));
            int minuti = Integer.parseInt(testo.substring(3, 5));

            if(!(ore >= 0 && ore <=23) || !(minuti >= 0 && minuti <=59)) {
                return null;
            }
            
            return LocalTime.of(ore, minuti);
        } catch(NumberFormatException e) {
            return null;
        }
    }
}
