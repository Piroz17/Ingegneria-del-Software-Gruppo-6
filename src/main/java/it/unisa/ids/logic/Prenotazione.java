/**
 * @file Prenotazione.java
 * @brief Definizione della classe Prenotazione per la gestione delle prenotazioni delle aule.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Objects;

/**
 * @brief Rappresenta una prenotazione di un'aula per una specifica attività didattica o evento.
 * 
 * @invariant inizio è temporalmente prima di fine 
 *
 * La classe gestisce i metadati della prenotazione (responsabile, nome, tipo, fascia oraria,
 * aula assegnata ed eventuale appartenenza a una serie ricorrente) ed è serializzabile per
 * consentirne la persistenza su archivio.
 */
public class Prenotazione implements Serializable {

    /** @brief Codice univoco della prenotazione generato dal costruttore. */
    private final String codice;

    /** @brief Nome dell'attività associata alla prenotazione. */
    private final String nome;

    /** @brief Docente responsabile della prenotazione. */
    private final Docente responsabile;

    /** @brief Tipologia dell'attività (es. lezione, esame, seminario). */
    private final String tipo;

    /** @brief Data e ora di inizio della prenotazione. */
    private final LocalDateTime inizio;

    /** @brief Data e ora di fine della prenotazione. */
    private final LocalDateTime fine;

    /** @brief Identificativo della serie nel caso di prenotazione ricorrente. */
    private final String serieId;

    /** @brief Aula a cui è assegnata la prenotazione. */
    private final Aula aula;

    /**
     * @brief Costruttore della classe Prenotazione.
     *
     * Inizializza i campi principali della prenotazione e genera il codice univoco.
     *
     * @param responsabile Il docente responsabile dell'attività.
     * @param nome Il nome dell'attività.
     * @param tipo La tipologia dell'attività.
     * @param inizio La data e ora di inizio della prenotazione.
     * @param fine La data e ora di fine della prenotazione.
     * @param aula L'aula assegnata alla prenotazione.
     * @param serieId L'identificativo della serie ricorrente (null se singola).
     * 
     * @pre responsabile, aula, inizio, fine != null; fine è dopo inizio (RF11.5).
     * @post getCodice() è univoco; gli attributi non cambiano più(immutabile).
     */
    public Prenotazione(Docente responsabile, String nome, String tipo, LocalDateTime inizio, LocalDateTime fine, Aula aula, String serieId) {
        this.responsabile = responsabile;
        this.nome = nome;
        this.tipo = tipo;
        this.inizio = inizio;
        this.fine = fine;
        this.aula = aula;
        this.serieId = serieId;
        this.codice = UUID.randomUUID().toString();
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     * @return Il docente responsabile.
     */
    public Docente getResponsabile() {
        return this.responsabile;
    }

    /**
     * @brief Restituisce il nome dell'attività prenotata.
     * @return Il nome dell'attività.
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * @brief Restituisce la tipologia dell'attività.
     * @return Il tipo di attività.
     */
    public String getTipo() {
        return this.tipo;
    }

    /**
     * @brief Restituisce la data e l'ora di inizio della prenotazione.
     * @return L'istante di inizio come LocalDateTime.
     */
    public LocalDateTime getInizio() {
        return this.inizio;
    }

    /**
     * @brief Restituisce la data e l'ora di fine della prenotazione.
     * @return L'istante di fine come LocalDateTime.
     */
    public LocalDateTime getFine() {
        return this.fine;
    }

    /**
     * @brief Restituisce l'aula assegnata alla prenotazione.
     * @return L'oggetto Aula associato.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public Aula getAula() {
        return this.aula;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return La stringa serieId, oppure null se la prenotazione non è ricorrente.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public String getSerieId() {
        return this.serieId;
    }

    /**
     * @brief Restituisce il codice univoco della prenotazione.
     * @return Il codice identificativo univoco.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public String getCodice() {
        return this.codice;
    }
    
    /**
     * @brief Imposta l'aula della prenotazione locale.
     * @param aula La nuova aula da impostare.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }
    
    /**
     * @brief Imposta l'inizio della prenotazione locale.
     * @param inizio L'inizio nuovo da impostare.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public void setInizio(LocalDateTime inizio) {
        this.inizio = inizio;
    }
    
    /**
     * @brief Imposta la fine della prenotazione locale.
     * @param inizio La fine nuova da impostare.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public void setFine(LocalDateTime fine) {
        this.fine = fine;
    }
    
    /**
     * @brief Imposta la serieId della prenotazione locale.
     * @param serieId La serieId nuovo da impostare.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public void setSerieId(String serieId) {
        this.serieId = serieId;
    }
    
    /**
     * @brief Imposta un codice nuovo nella prenotazione locale.
     * @param codice Il codice nuovo da impostare.
     * 
     * @post Dopo il set il get ritornerà il nuovo valore.
     */
    public void setCodice(String codice) {
        this.codice = codice;
    }

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se la prenotazione è ricorrente, false altrimenti.
     */
    public boolean isRicorrente() {
        return serieId != null;
    }

    /**
     * @brief Verifica se questa prenotazione è in conflitto con un'altra.
     *
     * Due prenotazioni sono in conflitto se le loro fasce orarie si sovrappongono
     * (anche solo in parte) e occupano la stessa aula oppure hanno lo stesso
     * docente responsabile.
     *
     * @param p La prenotazione con cui verificare la sovrapposizione.
     * @return true se le due prenotazioni sono in conflitto, false altrimenti.
     * 
     * @pre p != null
     * @post restituisce true se e solo se le fasce si sovrappongono (ciascuna inizia prima che l'altra finisca) 
     * @post e hanno la stessa aula o responsabile.
     */
    public boolean siSovrappone(Prenotazione p) {
        boolean sovrappostoOrario = this.inizio.isBefore(p.getFine()) || this.fine.isAfter(p.getInizio()); // Controllo fascia oraria
        boolean sovrappostoDocente = p.getResponsabile().equals(this.responsabile); // Controllo docente
        boolean sovrappostoAula = p.getAula().equals(this.aula); // Controllo aula
        
        return sovrappostoOrario && (sovrappostoDocente || sovrappostoAula);
    }

    /**
     * @brief Calcola il codice hash della prenotazione.
     * @return Il valore intero dell'hash basato sugli attributi identificativi della prenotazione.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(this.responsabile, this.inizio, this.fine);
    }

    /**
     * @brief Confronta questa prenotazione con un altro oggetto per verificarne l'uguaglianza.
     *
     * @param o L'oggetto da confrontare con questa prenotazione.
     * @return true se gli oggetti rappresentano la stessa prenotazione, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (other == this) {
            return true;
        }
        
        if (other instanceof Prenotazione) {
            Prenotazione p = (Prenotazione) o;
            return this.codice == p.getCodice();
        }
        return false;
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Una stringa descrittiva contenente i dettagli principali della prenotazione.
     */
    @Override
    public String toString() {
        return "Responabile: "+getResponsabile()+", Aula: "+getAula()+
               "Data Inizio e Fine: "+getInizio()+", "+getFine();
    }
}
