/**
 * @file App.java
 * @brief Contiene la classe principale che avvia l'applicazione.
 */
package it.unisa.ids;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Avvio dell'applicazione JavaFX.
 *
 * Crea la memoria su file, carica la schermata principale
 * (SchermataPrincipale.fxml) e passa la memoria al ControllerPrincipale,
 * che all'avvio carica l'archivio (RF15.2, RF15.3).
 */
public class App extends Application {

    /** Percorso del file in cui viene salvato l'archivio (RF15). */
    private static final String PERCORSO_ARCHIVIO = "archivio.dat";

    /**
     * @brief Avvia l'interfaccia grafica.
     *
     * All'avvio: crea una MemoriaFile su @ref PERCORSO_ARCHIVIO, 
     * carica la schermata principale, chiama
     * ControllerPrincipale.inizializza() e mostra la finestra.
     *
     * @param stage La finestra principale creata da JavaFX.
     * @throws Exception Se la schermata principale non può essere caricata.
     */
    @Override
    public void start(Stage stage) throws Exception {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Metodo principale: avvia JavaFX.
     *
     * @param args Argomenti da riga di comando (non usati).
     */
    public static void main(String[] args) {
        launch(args);
    }
}