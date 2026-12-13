/**
 * @file Salvataggio.java
 * @brief Contiene la classe Salvataggio, usata dai controller per salvare l'archivio.
 */
package it.unisa.ids.controller;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Memoria;
import java.io.IOException;

/**
 * @brief Salvataggio dell'archivio comune a tutti i controller.
 */
public class Salvataggio {

    /**
     * @brief Salva l'archivio dopo un'operazione confermata (RF15.1).
     *
     * Se il salvataggio non riesce mostra un errore senza chiudere il programma (NF3).
     *
     * @param memoria La memoria per accedere all'archivio.
     * @param archivio L'archivio contenente i dati.
     * @return true se il salvataggio è andato a buon fine, false se non riesce a salvare.
     */
    static boolean salvaArchivio(Memoria memoria, Archivio archivio) {
        try {
            memoria.salva(archivio);
            return true;
        } catch (IOException e) {
            Finestre.mostraErrore("Errore di salvataggio", "Impossibile salvare l'archivio", e.getMessage());
            return false;
        }
    }
}