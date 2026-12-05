/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.time.LocalDateTime;
/**
 *
 * @author Simone
 */
public class Prenotazione implements Serializable {
    
    /* Codice Univoco generato dal costruttore */
    private final String codice;
    
    /* Nome della attivita */
    private String nome;
    
    /* */
    private Docente responsabile;
    
    /* Tipo della attivita */
    private String tipo;
    
    /* Inizio e Fine registrati in LocalDateTime */
    private LocalDateTime inizio;
    private LocalDateTime fine;
    
    /* Serie ID */
    private String serieId;
    
    /* Variabile indicante della ricorrenza */
    private boolean ricorrenza;
    
    /* Aula a cui e assegnata la prenotazione */
    private Aula aula;
    
    public Prenotazione(Docente responsabile, String nome, String tipo, LocalDateTime inizio, LocalDateTime fine, Aula aula, String serieId) throws MethodNotFinishedException {
        this.responsabile = responsabile;
        this.nome = nome;
        this.tipo = tipo;
        this.inizio = inizio;
        this.fine = fine;
        this.aula = aula;
        throw new MethodNotFinishedException("Il metodo non e' concluso.");
    }
    
    // Metodi get per le variabili indicate
    public Docente getResponsabile() {
        return this.responsabile;
    }
    public String getNome() {
        return this.nome;
    }
    public String getTipo() {
        return this.tipo;
    }
    public LocalDateTime getInizio() {
        return this.inizo;
    }
    public LocalDateTime getFine() {
        return this.fine;
    }
    public Aula getAula() {
        return this.aula;
    }
    public String getSerieId() {
        return this.serieId;
    }
    public String getCodice() {
        return this.codice;
    }
    
    // Metodo di controllo ricorrenza
    public boolean isRicorrente() {
        throw new MethodNotFinishedException("Il metodo non e' concluso."); 
    }
    
    // Controllo sovrapposizione
    public boolean siSovrappone(Prenotazione p) {
        throw new MethodNotFinishedException("Il metodo non e' concluso.");
    }
    
    // Funzioni Sovrascritte
    @Override
    public int hashCode() {
        throw new MethodNotFinishedException("Il metodo non e' concluso.");
    }
    
    @Override
    public boolean equals(Object o) {
        throw new MethodNotFinishedException("Il metodo non e' concluso.");
    }
    
    @Override
    public String toString() {
        throw new MethodNotFinishedException("Il metodo non e' concluso.");
    }
}
