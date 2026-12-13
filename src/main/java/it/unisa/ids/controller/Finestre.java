/**
 * @file Finestre.java
 * @brief Contiene la classe Finestre, con le finestre di dialogo usate dai controller.
 */
package it.unisa.ids.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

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
    
    /**
     * @brief Mostra una finestra di conferma con i pulsanti OK e Cancel.
     * 
     * @param titolo Il titolo della finestra di conferma.
     * @param domanda La domanda per chiedere la conferma.
     * @param avviso L'avviso per dire cosa succederà dopo la conferma.
     * 
     * @return true se l'utente preme OK, false se l'utente preme Cancel o chiude la finestra. 
     */
    static boolean chiediConferma(String titolo, String domanda, String avviso) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(domanda);
        alert.setContentText(avviso);
        alert.showAndWait();
        return alert.getResult() == ButtonType.OK;
    }
}