/**
 * @file MemoriaFile.java
 * @brief Implementazione dell'interfaccia Memoria basata su file.
 */
package it.unisa.ids.logic;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * @brief Gestisce il salvataggio e il caricamento dell'archivio su un file locale.
 */
public class MemoriaFile implements Memoria {

    /** @brief Percorso del file su cui salvare e da cui caricare l'archivio. */
    private final String percorsoFile;

    /**
     * @brief Costruisce un nuovo gestore di memoria su file.
     *
     * @param percorsoFile Il percorso del file da utilizzare per la persistenza.
     */
    public MemoriaFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Salva l'archivio nel file specificato.
     *
     * Tutti i dati, se già presenti, vengono sovrascritti.
     *
     * @param archivio L'archivio da salvare.
     * 
     * @pre archivio != null
     * @post lanciando @ref carica() successivamente ci viene restituito un archivio con i dati precedentemente salvati.
     * 
     * @throws IOException Se si verifica un errore durante la scrittura sul file.
     */
    @Override
    public void salva(Archivio archivio) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(percorsoFile))) {
            out.writeObject(archivio);
        }
    }

    /**
     * @brief Carica l'archivio salvato dal file specificato.
     *
     * L'archivio gestito dal sistema è unico.
     * Se il file non esiste restituisce un archivio vuoto (primo avvio, RF15.3).
     * 
     * @post se il file non esiste restituisce un archivio vuoto(RF15.3).
     *
     * @return L'oggetto Archivio caricato dal file.
     * @throws IOException Se si verifica un errore durante la lettura del file
     *  o se il file non contiene un archivio valido.
     */
    @Override
    public Archivio carica() throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(percorsoFile))) {
            return (Archivio) in.readObject();
        } catch (FileNotFoundException e) {
            return new Archivio();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Il file " + percorsoFile + " non contiene un archivio valido");
        }
    }
}