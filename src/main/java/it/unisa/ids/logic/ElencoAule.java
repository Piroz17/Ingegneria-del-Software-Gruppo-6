/**
 * @file ElencoAule.java
 * @brief Gestisce la collezione delle aule universitarie registrate nel sistema.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * @class ElencoAule
 * @brief Contenitore e gestore dell'elenco delle aule del dipartimento.
 *
 * Consente di inserire, modificare, cercare e visualizzare le aule registrate.
 * La rimozione ha visibilità di package affinché possa essere invocata solo da
 * @ref Archivio, garantendo la cancellazione contestuale delle prenotazioni associate.
 * Implementa @c Iterable<Aula> per consentire l'iterazione diretta sulle aule e
 * @c Serializable per la persistenza su file.
 */
public class ElencoAule implements Iterable<Aula>, Serializable {

    /** Lista delle aule registrate nel sistema. */
    private List<Aula> aule;

    /**
     * @brief Costruisce un nuovo elenco aule vuoto.
     *
     * @post l'elenco è vuoto.
     */
    public ElencoAule() {
        aule = new ArrayList<>();
    }

    /**
     * @brief Inserisce una nuova aula nell'elenco.
     *
     * @pre a != null
     * @post se ritorna false esisteva già un'aula con lo stesso codice e l'elenco è invariato (RF6.2).
     *
     * @param a L'aula da registrare.
     * @return @c true se l'inserimento va a buon fine, @c false se esiste già
     *         un'aula con lo stesso codice identificativo.
     */
    public boolean inserisciAula(Aula a) {
        if (trovaPerCodice(a.getCodice()) != null) {
            return false;
        }
        aule.add(a);
        return true;
    }

    /**
     * @brief Modifica il nome e la capienza di un'aula esistente.
     *
     * Individua l'aula tramite il codice identificativo e ne aggiorna nome e capienza
     * tramite i setter, mantenendo intatti i collegamenti con le prenotazioni esistenti.
     *
     * @param codice        Il codice identificativo dell'aula da modificare.
     * @param nuovoNome     Il nuovo nome dell'aula.
     * @param nuovaCapienza La nuova capienza dell'aula (deve essere maggiore di 0).
     * 
     * @pre nuovoNome non vuoto; nuovaCapienza >0
     * @post se ritorna true nome e/o capienza sono aggiornati, gli altri rimangono invariati (RF7.1)
     * 
     * @return @c true se la modifica riesce, @c false se l'aula non esiste.
     */
    public boolean modificaAula(String codice, String nuovoNome, int nuovaCapienza) {
        Aula a = trovaPerCodice(codice);
        if (a == null) {
            return false;
        }
        a.setNome(nuovoNome);
        a.setCapienza(nuovaCapienza);
        return true;
    }

    /**
     * @brief Elimina l'aula associata al codice identificativo specificato.
     *
     * Metodo con visibilità di package: viene invocato esclusivamente da
     * @ref Archivio.rimuoviAula() per evitare di rimuovere un'aula senza
     * eliminare le prenotazioni associate.
     * 
     * @post se restituisce true l'aula è stata trovata ed eliminata
     * @post se restituisce false l'elenco è invariato.
     *
     * @param codice Il codice identificativo dell'aula da eliminare.
     * @return @c true se l'aula è stata trovata ed eliminata, @c false altrimenti.
     */
    boolean eliminaAula(String codice) {
        Aula a = trovaPerCodice(codice);
        if (a == null) {
            return false;
        }
        aule.remove(a);
        return true;
    }

    /**
     * @brief Cerca le aule che soddisfano i criteri di filtro specificati.
     *
     * I filtri si possono combinare: un'aula è restituita solo se li rispetta tutti.
     * Codice, nome ed edificio si possono indicare anche solo in parte, senza distinzione tra maiuscole e minuscole (RF9.1).
     * Un filtro di testo @c null o vuoto e una capienza minima minore o uguale a 0 vengono ignorati.
     *
     * @param codice         Codice identificativo dell'aula da cercare.
     * @param nome           Nome dell'aula da cercare.
     * @param edificio       Edificio in cui si trova l'aula.
     * @param capienzaMinima Capienza minima richiesta per l'aula.
     * 
     * @post contiene solo le aule che rispettano i filtri indicati, ordinate per edificio e capienza (RF9.3), e non è modificabile.
     * 
     * @return La lista delle aule corrispondenti ai criteri di ricerca, ordinata per edificio e capienza.
     */
    public List<Aula> cercaAule(String codice, String nome, String edificio, int capienzaMinima) {
        List<Aula> risultati = new ArrayList<>();
        for (Aula a : aule) {
            if (rispettaFiltro(a.getCodice(), codice) && rispettaFiltro(a.getNome(), nome) && rispettaFiltro(a.getEdificio(), edificio) && a.getCapienza() >= capienzaMinima) {
                risultati.add(a);
            }
        }
        risultati.sort(null);
        return Collections.unmodifiableList(risultati);
    }

    /**
     * @brief Restituisce tutte le aule registrate nell'elenco (RF10).
     *
     * Le aule sono ordinate con lo stesso criterio della ricerca: per edificio,
     * poi per capienza e infine per codice (RF9.3, Aula.compareTo()).
     *
     * @post la lista è una copia ordinata e non è modificabile; l'elenco interno non cambia.
     * @return La lista completa delle aule, ordinata.
     */
    public List<Aula> getTutteLeAule() {
        List<Aula> copia = new ArrayList<>(aule);
        copia.sort(null);
        return Collections.unmodifiableList(copia);
    }

    /**
     * @brief Restituisce un iteratore per scorrere le aule presenti nell'elenco.
     *
     * @return Un @c Iterator sugli oggetti @ref Aula contenuti nella lista.
     * 
     * @post si riescono a scorrere tutte le aule dell'elenco.
     * @post l'iteratore non permette di rimuovere aule (remove() lancia UnsupportedOperationException).
     */
    @Override
    public Iterator<Aula> iterator() {
        return Collections.unmodifiableList(aule).iterator();
    }

    /**
     * @brief Cerca l'aula con il codice indicato.
     * 
     * Visibilità di package: la usa anche Archivio (rimuoviAula)
     *
     * @param codice Il codice identificativo dell'aula da cercare.
     * @return L'aula con quel codice, oppure @c null se non è nell'elenco.
     */
    Aula trovaPerCodice(String codice) {
        for (Aula a : aule) {
            if (a.getCodice().equals(codice)) {
                return a;
            }
        }
        return null;
    }

    /**
     * @brief Controlla se un valore dell'aula rispetta un filtro di testo.
     *
     * @param valore Il valore dell'aula (codice, nome o edificio).
     * @param filtro Il testo cercato; se @c null o vuoto il filtro è ignorato.
     * @return @c true se il filtro è vuoto o se @p valore contiene @p filtro
     *         (anche solo una parte), senza distinzione tra maiuscole e minuscole.
     */
    private boolean rispettaFiltro(String valore, String filtro) {
        if (filtro == null || filtro.isEmpty()) {
            return true;
        }
        return valore.toLowerCase().contains(filtro.toLowerCase());
    }
}