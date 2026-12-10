/**
 * @file Archivio.java
 * @brief Contiene la classe che raccoglie tutti i dati su cui lavora il sistema.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @class Archivio
 * @brief Punto di accesso unico ai dati del sistema: docenti, aule e prenotazioni.
 *
 * Coordina i tre elenchi e gestisce le operazioni che ne coinvolgono più di uno:
 * le rimozioni a cascata (un docente o un'aula vengono rimossi insieme a tutte
 * le loro prenotazioni) e la ricerca delle aule disponibili.
 *
 * Archivio non dipende da @ref Memoria e non salva da solo: il salvataggio lo fa il controller,
 * che dopo ogni inserimento, modifica o rimozione confermata chiama
 * Memoria.salva() (RF15.1) e all'avvio chiama Memoria.carica() (RF15.2, RF15.3).
 */
public class Archivio implements Serializable {

    /** Elenco dei docenti registrati. */
    private ElencoDocenti elencoDocenti;

    /** Elenco delle aule registrate. */
    private ElencoAule elencoAule;

    /** Elenco delle prenotazioni registrate. */
    private ElencoPrenotazioni elencoPrenotazioni;

    /**
     * @brief Costruisce un archivio vuoto.
     * 
     * @post i tre elenchi esistono e sono vuoti.
     */
    public Archivio() {
        elencoDocenti = new ElencoDocenti();
        elencoAule = new ElencoAule();
        elencoPrenotazioni = new ElencoPrenotazioni();
    }

    /**
     * @brief Restituisce l'elenco dei docenti.
     * @return L'elenco dei docenti registrati.
     */
    public ElencoDocenti getElencoDocenti() {
        return elencoDocenti;
    }

    /**
     * @brief Restituisce l'elenco delle aule.
     * @return L'elenco delle aule registrate.
     */
    public ElencoAule getElencoAule() {
        return elencoAule; 
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni.
     * @return L'elenco delle prenotazioni registrate.
     */
    public ElencoPrenotazioni getElencoPrenotazioni() {
        return elencoPrenotazioni;
    }

    /**
     * @brief Rimuove un docente e tutte le sue prenotazioni (RF3.2).
     *
     * Elimina prima le prenotazioni del docente con
     * ElencoPrenotazioni.eliminaPrenotazioniDocente() e poi il docente con
     * ElencoDocenti.eliminaDocente(), così non restano prenotazioni senza docente.
     *
     * @param email L'email del docente da rimuovere.
     * 
     * @pre email != null.
     * @post se restituisce true né il docente né le sue prenotazioni sono più presenti.
     * @post se restituisce false l'archivio è invariato.
     * 
     * @return @c true se il docente esisteva ed è stato rimosso, @c false se non esiste.
     */
    public boolean rimuoviDocente(String email) {
        Docente d = elencoDocenti.trovaPerEmail(email);
        if (d == null) {
            return false;
        }
        elencoPrenotazioni.eliminaPrenotazioniDocente(d);
        return elencoDocenti.eliminaDocente(email);
    }

    /**
     * @brief Rimuove un'aula e tutte le sue prenotazioni (RF8.2).
     *
     * Elimina prima le prenotazioni dell'aula con
     * ElencoPrenotazioni.eliminaPrenotazioniAula() e poi l'aula con
     * ElencoAule.eliminaAula(), così non restano prenotazioni senza aula.
     *
     * @param codice Il codice dell'aula da rimuovere.
     * 
     * @pre codice != null.
     * @post se restituisce true né l'aula né le sue prenotazioni sono più presenti.
     * @post se restituisce false l'archivio è invariato.
     * 
     * @return @c true se l'aula esisteva ed è stata rimossa, @c false se non esiste.
     */
    public boolean rimuoviAula(String codice) {
        Aula a = elencoAule.trovaPerCodice(codice);
        if (a == null) {
            return false;
        }
        elencoPrenotazioni.eliminaPrenotazioniAula(a);
        return elencoAule.eliminaAula(codice);
    }

    /**
     * @brief Restituisce le aule libere in una fascia oraria (RF13.1).
     *
     * Si trova in Archivio e non in ElencoAule perché serve sia l'elenco
     * delle aule sia quello delle prenotazioni.
     *
     * @param inizio         Data e ora di inizio della fascia oraria.
     * @param fine           Data e ora di fine della fascia oraria.
     * @param capienzaMinima Capienza minima richiesta.
     * 
     * @pre inizio è prima di fine; capienzaMinima >= 0
     * @post contiene tutte e sole le aule senza prenotazioni sovrapposte alla fascia temporale inserita
     * @post e con capienza >= capienzaMinima (capienza minima necessaria)(RF13).
     *
     * @return Le aule con capienza almeno @p capienzaMinima e senza prenotazioni
     *         sovrapposte alla fascia indicata, eventualmente nessuna.
     */
    public List<Aula> getAuleDisponibili(LocalDateTime inizio, LocalDateTime fine, int capienzaMinima) {
        List<Aula> disponibili = new ArrayList<>();
        for (Aula a : elencoAule) {
            if (a.getCapienza() >= capienzaMinima && !elencoPrenotazioni.isAulaOccupata(a, inizio, fine)) {
                disponibili.add(a);
            }
        }
        return Collections.unmodifiableList(disponibili);
    }

    /**
     * @brief Suggerisce una lista di aule alternative per la prenotazione che stiamo cercando
     * @brief d'inserire. Si attiva nel caso in cui l'aula richiesta è occupata.(RF16).
     *
     * @param p La prenotazione che non si è potuta inserire.
     * 
     * @pre p != null
     * @post aule diverse da p.getAula(), libere nella fascia temporale di p,
     * @post con capienza >= quella di p.getAula() (RF16).
     * 
     * @return Le aule libere nella stessa fascia oraria di @p p, con capienza
     *         almeno uguale a quella dell'aula scelta, eventualmente nessuna.
     */
    public List<Aula> suggerisciAuleAlternative(Prenotazione p) {
        List<Aula> alternative = new ArrayList<>();
        for (Aula a : getAuleDisponibili(p.getInizio(), p.getFine(), p.getAula().getCapienza())) {
            if (!a.equals(p.getAula())) {
                alternative.add(a);
            }
        }
        return Collections.unmodifiableList(alternative);
    }
}
