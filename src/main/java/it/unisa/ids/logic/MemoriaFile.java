/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.ids.logic;

/**
 *
 * @author Deet
 */
public class MemoriaFile implements Memoria {
    private final String percorsoFile;
    
    public MemoriaFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }
    
    @Override
    public void salva(Archivio archivio) {
        throw new MethodNotFinishedException("Metodo non finito");
    }
    
    @Override
    public Archivio carica() throws IOException {
        throw new MethodNotFinishedException("Metodo non finito");
    }
}
