/**
 * @file Finestre.java
 * @brief Contiene la classe Finestre, con le finestre di dialogo usate dai controller.
 */
package it.unisa.ids.controller;

import javafx.scene.control.Alert;

/**
 * @brief  Finestre di dialogo comuni a tutti i controller.
 */
public class Finestre {

  /**
     * @brief Mostra una finestra di dialogo di errore (NF3).
     * 
     * @param titolo Il titolo della finestra.
     * @param intestazione Il testo in grassetto in alto.
     * @param messaggio Il dettaglio dell'errore.
     */
    static void mostraErrore(String titolo, String intestazione, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}