/**
 * @file Aula.java
 * @brief Rappresenta un'aula universitaria gestita dal sistema di prenotazione.
 */
package it.unisa.ids.logic;

import java.io.Serializable;
import java.util.Objects;

/**
 * @class Aula
 * @brief Entità che modella un'aula del dipartimento.
 * @invariant capienza > 0
 *
 * Ogni aula è identificata univocamente dal proprio @ref codice e può essere
 * confrontata con altre aule per edificio (ordine alfabetico) e capienza crescente.
 * Implementa @c Serializable per consentire la persistenza su file dell'archivio.
 */
public class Aula implements Comparable<Aula>, Serializable {

    /** Codice identificativo univoco dell'aula (non nullo). */
    private String codice;

    /** Edificio in cui si trova l'aula (non nullo). */
    private String edificio;

    /** Nome dell'aula (non nullo). */
    private String nome;

    /** Capienza massima dell'aula (strettamente maggiore di 0). */
    private int capienza;

    /** Piano in cui si trova l'aula. */
    private int piano;

    /**
     * @brief Costruisce una nuova istanza di Aula.
     *
     * @param codice   Codice identificativo univoco dell'aula (non nullo e non vuoto).
     * @param nome     Nome dell'aula (non nullo).
     * @param edificio Edificio in cui è situata l'aula (non nullo).
     * @param piano    Piano dell'edificio in cui si trova l'aula.
     * @param capienza Capienza dell'aula.
     * 
     * @pre codice non vuoto e alfanumerico (RF6.5); capienza > 0
     * @post i get restituiscono i valori passati al costruttore
     * 
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Il nome o codice dell'edificio.
     */
    public String getEdificio() {
       return this.edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return Il numero del piano.
     */
    public int getPiano() {
       return this.piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero massimo di posti disponibili.
     */
    public int getCapienza() {
        return this.capienza;
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        return this.codice;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * @param nome Il nuovo nome dell'aula (non nullo).
     * @pre il valore non è vuoto.
     * @post getNome() == nome.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Modifica la capienza dell'aula.
     * @param capienza La nuova capienza dell'aula.
     * @pre capienza > 0
     * @post getCapienza() == capienza
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Confronta questa aula con un'altra.
     *
     * L'ordinamento avviene prima per edificio in ordine alfabetico crescente,
     * poi per capienza in ordine crescente (RF9.3); a parità di entrambi decide
     * il codice, così due aule diverse non risultano mai "uguali" nell'ordinamento
     * (compareTo coerente con equals).
     *
     * @param altra L'aula con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questa aula precede,
     *         è uguale (stesso codice) o segue @p altra.
     */
    @Override
    public int compareTo(Aula altra) {
        int app = this.edificio.compareTo(altra.edificio);
        if (app == 0) {
            app = Integer.compare(this.capienza, altra.capienza);
        }
        if (app == 0) {
            app = this.codice.compareTo(altra.codice); // spareggio: coerente con equals
        }
        return app;
    }

    /**
     * @brief Verifica l'uguaglianza tra questa aula e un altro oggetto.
     *
     * Due aule sono considerate uguali se hanno lo stesso codice identificativo (@ref codice).
     *
     * @param o L'oggetto da confrontare.
     * @return @c true se i due oggetti rappresentano la stessa aula, @c false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if(this == o){
            return true;
            }
        if(!(o instanceof Aula)){
            return false;
            }
        Aula app = (Aula)o;
        return this.codice.equals(app.codice);
    }

    /**
     * @brief Calcola il codice hash dell'aula basato sul suo codice identificativo.
     * @return Il valore hash dell'aula.
     */
    @Override
    public int hashCode() {
        return this.codice.hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale dell'aula.
     * @return Stringa descrittiva contenente i dati dell'aula.
     */
    @Override
    public String toString() {
        return this.codice + " - " + this.nome + " (" + this.edificio + ")";
    }
}