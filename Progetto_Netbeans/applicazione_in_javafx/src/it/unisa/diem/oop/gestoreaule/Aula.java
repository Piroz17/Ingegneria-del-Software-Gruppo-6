/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.gestoreaule;


import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author Simone
 */
public class Aula {
    
    private Map<String, Prenotazione> prenotazioni;
    private static int sharedID = 0;
    private int ID;
    private String edificio;
    private String nome;
    private int capacity;
    private int floor;
    
    public Aula(String nome, String edificio, int floor, int capacity) {
        this.nome = nome;
        this.edificio = edificio;
        this.floor = floor;
        this.capacity = capacity;
        this.prenotazioni = new HashMap<>();
        
        this.ID = sharedID;
        sharedID = sharedID + 1;
    }
    
    // Metodi Get
    public String getNome() {
        return this.nome;
    }
    public String getEdificio() {
        return this.edificio;
    }
    public int getFloor() {
        return this.floor;
    }
    public int getCapacity() {
        return this.capacity;
    }
    public int getID() {
        return this.ID;
    }
    
    // Metodi di Modifica
    public void modifyName(String nome) {
        this.nome = nome;
    }
    public void modifyEdificio(String edificio) {
        this.edificio = edificio;
    }
    public void modifyFloor(int n) {
        this.floor = n;
    }
    
    public void aggiungiPrenotazione(Prenotazione p) {
        // Se le hashmap funzionano bene, allora questo previene l'inserzione di una prenotazione mal formata.
        prenotazioni.put(p.getCode(), p);
    }
    public void rimuoviPrenotazione(String code) {
        // Niente da aggiungere.
        prenotazioni.remove(code);
    }
    public Prenotazione cercaPrenotazione(String code) {
        // Bellaaaaa
        if (prenotazioni.containsKey(code)) {
            Prenotazione p = prenotazioni.get(code);
            return p;
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "ID: "+getID()+",Nome Aula:"+getNome()+
               "\nEdificio: "+getEdificio()+", Piano: "+getFloor()+
               "\nCapacità: "+getCapacity();
    }
}
