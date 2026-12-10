/**
 * @file ElencoDocenti.java
 * @brief Gestisce la collezione dei docenti registrati nel sistema.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @class ElencoDocenti
 * @brief Contenitore e gestore dell'elenco dei docenti.
 *
 * Permette di inserire, modificare, cercare e visualizzare i docenti registrati.
 * L'eliminazione ha visibilità di package affinché possa essere invocata solo da
 * @ref Archivio, garantendo la rimozione contestuale delle prenotazioni associate.
 * Implementa @c Serializable per consentire la persistenza su file. 
 */
public class ElencoDocenti implements Serializable {

    /** Lista dei docenti registrati nel sistema. */
    private List<Docente> docenti;

    /**
     * @brief Costruisce un nuovo elenco docenti vuoto.
     * 
     * @post l'elenco è vuoto.
     */
    public ElencoDocenti() {
        docenti = new ArrayList<>();
    }

    /**
     * @brief Elimina il docente associato all'email specificata.
     *
     * Metodo con visibilità di package: viene invocato esclusivamente da
     * @ref Archivio.rimuoviDocente() per evitare di rimuovere un docente senza
     * eliminare le sue prenotazioni.
     *
     * @post true il docente non è più nell'elenco.
     * @post false l'elenco è invariato.
     *
     * @param email L'email istituzionale del docente da eliminare.
     * @return @c true se il docente è stato trovato ed eliminato, @c false altrimenti.
     */
    boolean eliminaDocente(String email) {
        Docente d = trovaPerEmail(email);
        if (d == null) {
            return false;
        }
        docenti.remove(d);
        return true;
    }

    /**
     * @brief Inserisce un nuovo docente nell'elenco (RF1).
     * 
     * @pre docente != null
     * @post Se restituisce true il docente è stato inserito con successo.
     * @post Se restituisce @c false esisteva un docente con la stessa email, senza distinzione tra maiuscole e minuscole, 
     * e l'inserimento è fallito (RF1.3).
     *
     * @param docente Il docente da registrare.
     * @return @c true se l'inserimento va a buon fine, @c false se esiste già un docente
     *         con la stessa email.
     */
    public boolean inserisciDocente(Docente docente) {
        if (trovaPerEmail(docente.getEmail()) != null) {
            return false;
        }
        docenti.add(docente);
        return true;
    }

    /**
     * @brief Cerca i docenti il cui cognome o la cui email contiene il testo indicato.
     *
     * I risultati vengono restituiti in ordine alfabetico crescente per cognome e nome.
     *
     * @param testo La stringa di ricerca da confrontare con cognome ed email.
     *
     * @pre testo != null
     * @post la lista è ordinata per cognome e nome e non è modificabile.
     * @return La lista dei docenti corrispondenti al criterio di ricerca, ordinata.
     */
    public List<Docente> cercaDocente(String testo) {
        String t = testo.toLowerCase();
        List<Docente> risultati = new ArrayList<>();
        for (Docente d : docenti) {
            if (d.getCognome().toLowerCase().contains(t) || d.getEmail().toLowerCase().contains(t)) {
                risultati.add(d);
            }
        }
        risultati.sort(null);
        return Collections.unmodifiableList(risultati);
    }

    /**
     * @brief Modifica i dati anagrafici e/o l'email di un docente esistente.
     *
     * Individua il docente tramite l'email attuale e ne aggiorna i dati tramite i setter,
     * mantenendo intatti i collegamenti con le sue prenotazioni.
     *
     * @param email        L'email attuale del docente da modificare.
     * @param nuovoNome    Il nuovo nome del docente.
     * @param nuovoCognome Il nuovo cognome del docente.
     * @param nuovaEmail   La nuova email istituzionale del docente.
     * 
     * @pre nuovoNome, nuovoCognome, nuovaEmail non vuoti(i campi vuoti li completa il controller RF2.4)
     * @post se restituisce true i dati sono stati aggiornati
     * @post se restituisce false l'elenco è invariato (il docente non esiste o la mail è gia in elenco).
     * 
     * @return @c true se la modifica riesce, @c false se il docente non esiste o se
     *         @p nuovaEmail è già associata a un altro docente.
     * @throws EmailNonValidaException Se @p nuovaEmail non termina con "@unisa.it".
     */
    public boolean modificaDocente(String email, String nuovoNome, String nuovoCognome,
                                   String nuovaEmail) throws EmailNonValidaException {
        Docente d = trovaPerEmail(email);
        if (d == null) {
            return false;
        }
        Docente altro = trovaPerEmail(nuovaEmail);
        if (altro != null && altro != d) {
            return false;
        }
        d.setEmail(nuovaEmail);
        d.setNome(nuovoNome);
        d.setCognome(nuovoCognome);
        return true;
    }

    /**
     * @brief Restituisce tutti i docenti registrati nell'elenco.
     * @post la lista è ordinata per cognome e nome e non è modificabile.
     * @return La lista completa dei docenti ordinati in ordine alfabetico per cognome e nome.
     */
    public List<Docente> getTuttiIDocenti() {
        List<Docente> copia = new ArrayList<>(docenti);
        copia.sort(null);
        return Collections.unmodifiableList(copia);
    }

    /**
     * @brief Cerca il docente con l'email indicata.
     *
     * Confronta le email con getEmail(), senza usare Docente.equals().
     * Il confronto ignora la differenza tra maiuscole e minuscole.
     * Visibilità di package: la usa anche Archivio (rimuoviDocente)
     *
     * @param email L'email del docente da cercare.
     * @return Il docente con quell'email, oppure @c null se non è nell'elenco.
     */
    Docente trovaPerEmail(String email) {
        for (Docente d : docenti) {
            if (d.getEmail().equalsIgnoreCase(email)) {
                return d;
            }
        }
        return null;
    }
}