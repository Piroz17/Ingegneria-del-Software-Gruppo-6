/**
 * @file App.java
 * @brief Contiene la classe principale che avvia l'applicazione.
 */
package it.unisa.ids;

import it.unisa.ids.controller.ControllerPrincipale;
import it.unisa.ids.logic.Memoria;
import it.unisa.ids.logic.MemoriaFile;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
        Memoria memoria = new MemoriaFile(PERCORSO_ARCHIVIO);
        ControllerPrincipale controller = new ControllerPrincipale(memoria);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("SchermataPrincipale.fxml"));
        loader.setController(controller);
        Parent root = loader.load();

        controller.inizializza();

        stage.setTitle("Prenotazione Aule");
        stage.setScene(new Scene(root, 1250, 700));
        stage.show();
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