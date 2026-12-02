/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.gestoreaule;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
/**
 *
 * @author Simone
 */
public final class Prenotazione implements Serializable {
    
    private final String code;
    private final String nome;
    private final Docente responsabile;
    private final activityType tipo;
    private final LocalDate start;
    private final LocalDate finish;
    private final boolean reoccurring;
    
    public Prenotazione(Docente responsabile, String nome, activityType tipo, LocalDate start, LocalDate finish, boolean reoccurring) {
        this.responsabile = responsabile;
        this.nome = nome;
        this.tipo = tipo;
        this.start = start;
        this.finish = finish;
        this.reoccurring = reoccurring;
        
        // Per rendere unica la prenotazione, utilizzo HashCode. Sarà utile dopo poiché raggruppata in HashMap.
        this.code = String.valueOf(hashCode());
    }
    
    
    // Ne aggiungerei altre, non sono abbastanza.
    public Docente getResponsabile() {
        return this.responsabile;
    }
    public String getNome() {
        return this.nome;
    }
    public activityType getTipo() {
        return this.tipo;
    }
    public LocalDate getStart() {
        return this.start;
    }
    public LocalDate getFinish() {
        return this.finish;
    }
    
    public long getDuration(Character s) {
        // Questa funzione ritorna la durata di una prenotazione a seconda dell'impostazione.
        // Sarà utile una volta messo in funzione il sistema!
        switch (s) {
            case 'd':
                return ChronoUnit.DAYS.between(this.start, this.finish);
            case 'h':
                return ChronoUnit.HOURS.between(this.start, this.finish);
            case 'm':
                return ChronoUnit.MINUTES.between(this.start, this.finish);
            case 's':
                return ChronoUnit.SECONDS.between(this.start, this.finish);
            default:
                // Se proprio non vuoi scegliere, portalo in ore.
                return ChronoUnit.HOURS.between(this.start, this.finish);
        }
    }
    
    // Se non ti piace il casino quì sopra, usa questa.
    public long getDuration() {
        return ChronoUnit.HOURS.between(this.start, this.finish);
    }
    
    public boolean isReoccurring() {
        return this.reoccurring;
    }
    public String getCode() {
        return this.code;
    }
    
    
    @Override
    public int hashCode() {
        // L'Hash è impostato in modo da impedire prenotazioni che generano conflitti di tempo o di docente.
        // I casi singoli (purtroppo) devono essere gestiti in altro modo.
        return Objects.hash(getResponsabile(), getStart(), getFinish());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Prenotazione other = (Prenotazione) obj;
        return Objects.equals(this.code, other.code);
    }
    
    @Override
    public String toString() {
        return "ID:"+getCode()+", Nome Attività: "+getNome()+" ("+getTipo()+") "+", Docente Responsabile: "+getResponsabile()
                +" | Inizio: "+getStart()+", Fine: "+getFinish()+" (Durata in ore: "+getDuration()+" )\n";
    }
}
