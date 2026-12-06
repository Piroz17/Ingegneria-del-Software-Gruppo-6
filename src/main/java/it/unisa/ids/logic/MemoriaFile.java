package it.unisa.ids.logic;

import java.io.IOException;
/**
 *
 * @author Simone
 * @author Francesco Marrazzo
 */
public class MemoriaFile implements Memoria {
    private final String percorsoFile;
    
    /**
     * @brief Costruisce un nuovo file memoria.
     */
    public MemoriaFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }
    
    /**
     * @brief Salva l'archivio nel documento indicato.
     *
     * Tutti i dati, se gia' presenti, vengono sovrascritti.
     *
     * @param archivio Indica l'archivio da salvare.
     * @return Nulla.
     */
    @Override
    public void salva(Archivio archivio) throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Carica l'archivio salvato.
     *
     * L'archivio e' uno solo.
     * 
     * @return Una dato di tipo Archivio.
     */
    @Override
    public Archivio carica() throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
