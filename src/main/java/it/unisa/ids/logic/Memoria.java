package it.unisa.ids.logic;

import java.io.IOException;

/**
 *
 * @author Simone
 * @author Francesco Marrazzo
 */
public interface Memoria {
    
    /**
     * @brief Salva l'archivio nel documento indicato.
     *
     * Tutti i dati, se gia' presenti, vengono sovrascritti.
     *
     * @param archivio Indica l'archivio da salvare.
     * @return Nulla.
     */
    public abstract void salva(Archivio archivio) throws IOException;
    
    /**
     * @brief Carica l'archivio salvato.
     *
     * L'archivio e' uno solo.
     * 
     * @return Una dato di tipo Archivio.
     */
    public abstract Archivio carica() throws IOException;
    
}
