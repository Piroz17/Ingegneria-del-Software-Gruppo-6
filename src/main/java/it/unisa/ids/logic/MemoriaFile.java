package it.unisa.ids.logic;

import java.io.IOException;
/**
 *
 * @author Deet
 * @author Francesco Marrazzo
 */
public class MemoriaFile implements Memoria {
    private final String percorsoFile;
    
    public MemoriaFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }
    
    @Override
    public void salva(Archivio archivio) throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    @Override
    public Archivio carica() throws IOException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
