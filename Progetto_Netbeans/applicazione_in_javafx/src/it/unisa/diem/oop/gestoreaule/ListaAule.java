/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.gestoreaule;

import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
/**
 *
 * @author User
 */
public class ListaAule // implements Iterator
{
    private final Map<String, Aula> lista;
    
    public ListaAule() {
        this.lista = new HashMap<>();
        
    }
    
    public void addAula(Aula a) {
        lista.put(String.valueOf(a.getID()), a);
    }
    public void removeAula(String s) {
        if (lista.containsKey(s)) {
            lista.remove(s);
        }
    }
    public Aula cercaAula(String s) {
        if (lista.containsKey(s)) {
            return lista.get(s);
        } else return null;
    }
    
    
}
