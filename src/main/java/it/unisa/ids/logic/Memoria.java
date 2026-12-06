package it.unisa.ids.logic;

import java.io.IOException;

/**
 *
 * @author Deet
 * @author Francesco Marrazzo
 */
public interface Memoria {
    
    public abstract void salva(Archivio archivio) throws IOException;
    public abstract Archivio carica() throws IOException;
    
}
