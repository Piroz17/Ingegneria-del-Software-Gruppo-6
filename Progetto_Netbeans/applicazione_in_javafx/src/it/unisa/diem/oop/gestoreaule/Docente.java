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
    // Docente è composto da email, nome, cognome ed un ID registrato come Hash.
    private String email;
    private String nome;
    private String cognome;
    private int ID;
    private final String AUTH_mail = "@docente.unisa.it";
    
    /**
     *
     * @param email
     * @param nome
     * @param cognome
     * @throws EmailNotAuthorizedException
     */
    public Docente(String email, String nome, String cognome) throws EmailNotAuthorizedException {
        if (email.contains(AUTH_mail)) {
            this.email = email;
        } else {
            System.out.println("Unauthorized Email Address Detected.");
            throw new EmailNotAuthorizedException(); // Non finito
        }
        this.nome = nome;
        this.cognome = cognome;
        this.ID = hashCode();
    }
    
    // Metodi per ottenere dati
    public String getEmail() {
        return this.email;
    }
    public String getNome() {
        return this.nome;
    }
    public String getCognome() {
        return this.cognome;
    }
    public int getID() {
        return this.ID;
    }
    
    // Metodi per cambiare un attributo
    public void modifyEmail(String email) {
        this.email = email;
    }
    public void modifyNome(String nome) {
        this.nome = nome;
    }
    public void modifyCognome(String cognome) {
        this.cognome = cognome;
    }
    
    public void modifyDocente() {
        // DA FINIRE
        this.ID = hashCode();
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.email);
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
