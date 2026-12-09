/**
 * @file Memoria.java
 * @brief Definizione dell'interfaccia Memoria per la persistenza dell'archivio.
 */
package it.unisa.ids.logic;

import java.io.IOException;

/**
 * @brief Interfaccia per il salvataggio e il caricamento persistente dell'archivio.
 */
public interface Memoria {

    /**
     * @brief Salva l'archivio nel supporto di memorizzazione configurato.
     *
     * Tutti i dati, se già presenti, vengono sovrascritti.
     *
     * @param archivio L'archivio da salvare.
     * 
     * @pre archivio != null
     * @post lanciando @ref carica() successivamente verrà restituito un archivio con i dati salvati correttamente.
     * 
     * @throws IOException Se si verifica un errore durante la scrittura dei dati.
     */
    void salva(Archivio archivio) throws IOException;

    /**
     * @brief Carica l'archivio salvato.
     *
     * L'archivio gestito dal sistema è unico.
     * 
     * @post restituisce un archivio non nullo.
     *
     * @return L'oggetto Archivio caricato.
     * @throws IOException Se si verifica un errore durante la lettura dei dati.
     */
    Archivio carica() throws IOException;

}