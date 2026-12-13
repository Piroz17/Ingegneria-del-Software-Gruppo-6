/**
 * @file LettoreCampi.java
 * @brief Contiene la classe LettoreCampi, usata dai controller per leggere i campi di testo.
 */
package it.unisa.ids.controller;

import java.time.LocalTime;
import javafx.scene.control.TextField;

/**
 * @brief Lettura dei campi di testo comune ai controller.
 */
public class LettoreCampi {

    /**
     * @brief Converte il testo scritto dall'utente, per esempio "09:30" (HH:mm), in un LocalTime.
     *
     * Gli spazi prima e dopo l'ora vengono ignorati.
     *
     * @param campo Il campo di testo che contiene l'ora nel formato HH:mm.
     * @return L'ora letta, oppure null se il testo non è valido.
     */
    static LocalTime leggiOra(TextField campo) {
        String testo = campo.getText().trim();

        if (testo.length() != 5) {
            return null;
        }

        if (testo.charAt(2) != ':') {
            return null;
        }

        try {
            int ore = Integer.parseInt(testo.substring(0, 2));
            int minuti = Integer.parseInt(testo.substring(3, 5));

            if (ore < 0 || ore > 23 || minuti < 0 || minuti > 59) {
                return null;
            }

            return LocalTime.of(ore, minuti);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
