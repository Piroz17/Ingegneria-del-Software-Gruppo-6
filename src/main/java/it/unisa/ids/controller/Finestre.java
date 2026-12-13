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
    
   /**
     * @brief Mostra una finestra di dialogo informativa, ad esempio con l'esito di un'operazione (IU4, IU5). 
     * 
     * @param titolo Il titolo della finestra.
     * @param messaggio Il dettaglio dell'info.
     */
    static void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}