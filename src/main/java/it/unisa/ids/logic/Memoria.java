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
public interface Memoria {
    
    public abstract void salva(Archivio archivio) throws IOException;
    public abstract Archivio carica() throws IOException;
    
}
