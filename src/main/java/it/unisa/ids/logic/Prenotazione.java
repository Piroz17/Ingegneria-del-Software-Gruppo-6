/**
 * @file Prenotazione.java
 * @brief Definizione della classe Prenotazione per la gestione delle prenotazioni delle aule.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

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
     * @brief Restituisce solo la data della prenotazione.
     * @return Il giorno di inizio come LocalDate.
     */
    public LocalDate getData() {
        return this.inizio.toLocalDate();
    }
    
    /**
     * @brief Restituisce solo l'ora di inizio della prenotazione.
     * @return L'ora di inizio come LocalTime.
     */
    public LocalTime getOraInizio() {
        return this.inizio.toLocalTime();
    }
    
    /**
     * @brief Restituisce solo l'ora di fine della prenotazione.
     * @return L'ora di fine come LocalTime.
     */
    public LocalTime getOraFine() {
        return this.fine.toLocalTime();
    }
    
    /**
     * @brief Restituisce l'aula assegnata alla prenotazione.
     * @return L'oggetto Aula associato.
     */
    public Aula getAula() {
        return this.aula;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return La stringa serieId, oppure null se la prenotazione non è ricorrente.
     */
    public String getSerieId() {
        return this.serieId;
    }

    /**
     * @brief Restituisce il codice univoco della prenotazione.
     * @return Il codice identificativo univoco.
     */
    public String getCodice() {
        return this.codice;
    }

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se la prenotazione è ricorrente, false altrimenti.
     */
    public boolean isRicorrente() {
        return serieId != null;
    }

    /**
     * @brief Verifica se la fascia oraria di questa prenotazione si sovrappone a una fascia data.
     *
     * Le due fasce si sovrappongono, anche solo in parte, se ciascuna inizia prima
     * che l'altra finisca. Due fasce consecutive non si sovrappongono. 
     * È il controllo comune usato da @ref siSovrappone e da
     * @ref ElencoPrenotazioni::isAulaOccupata.
     *
     * @param inizio Data e ora di inizio della fascia da confrontare.
     * @param fine   Data e ora di fine della fascia da confrontare.
     * @return true se le due fasce si sovrappongono, false altrimenti.
     *
     * @pre inizio != null, fine != null, inizio è prima di fine.
     * @post restituisce true se e solo se this.inizio è prima di fine e this.fine è dopo inizio.
     */
    public boolean siSovrapponeOrario(LocalDateTime inizio, LocalDateTime fine) {
        return this.inizio.isBefore(fine) && this.fine.isAfter(inizio);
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
        boolean sovrappostoOrario = siSovrapponeOrario(p.getInizio(), p.getFine()); // Controllo fascia oraria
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
        return codice.hashCode();
    }

    /**
     * @brief Confronta questa prenotazione con un altro oggetto per verificarne l'uguaglianza.
     *
     * @param o L'oggetto da confrontare con questa prenotazione.
     * @return true se gli oggetti rappresentano la stessa prenotazione, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        
        if (o instanceof Prenotazione) {
            Prenotazione p = (Prenotazione) o;
            return this.codice.equals(p.getCodice());
        }
        return false;
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Una stringa descrittiva contenente i dettagli principali della prenotazione.
     */
    @Override
    public String toString() {
        return "Docente Responsabile: "+getResponsabile()+", Aula impegnata: "+getAula()+"\nDalle "+getInizio()+" alle "+getFine();
    }
}
