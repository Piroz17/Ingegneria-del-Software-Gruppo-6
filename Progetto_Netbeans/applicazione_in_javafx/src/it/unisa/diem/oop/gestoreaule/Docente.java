/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.gestoreaule;

import java.util.Objects;
/**
 *
 * @author Simone
 */
public class Docente {
    private final String email;
    private final String nome;
    private final String cognome;
    private final int hash;
    
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
        this.hash = hashCode();
    }
    
    public String getEmail() {
        return this.email;
    }
    public String getNome() {
        return this.nome;
    }
    public String getCognome() {
        return this.cognome;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.email, this.cognome);
    }
    
    @Override
    public boolean equals(Object o) {
        return hashCode() == o.hashCode();
    }
    
    @Override
    public String toString() {
        return "Email Associata:"+getEmail()+
               "\nNome Docente:"+getNome()+
               "\nCognome Docente:"+getCognome();
    }
}
