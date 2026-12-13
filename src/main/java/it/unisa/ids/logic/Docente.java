/**
 * @file Docente.java
 * @brief Rappresenta un docente universitario gestito dal sistema di prenotazione.
 */
package it.unisa.ids.logic;

import java.io.Serializable;

/**
 * @class Docente
 * @brief Entità che modella un docente del dipartimento.
 * @invariant l'email termina con "@unisa.it"
 *
 * Ogni docente è identificato univocamente dalla propria email istituzionale (@ref email)
 * che deve terminare con "@unisa.it". Può essere confrontato con altri docenti in ordine
 * alfabetico per cognome e nome. Implementa @c Serializable per la persistenza su file.
 */
public class Docente implements Comparable<Docente>, Serializable {

    /** Email istituzionale univoca del docente (non nulla, termina con "@unisa.it"). */
    private String email;

    /** Nome del docente (non nullo). */
    private String nome;

    /** Cognome del docente (non nullo). */
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di Docente.
     *
     * @param email   Email istituzionale del docente (deve terminare con "@unisa.it";
     *                maiuscole e minuscole indifferenti, viene salvata in minuscolo).
     * @param nome    Nome del docente (non nullo); viene salvato con l'iniziale maiuscola.
     * @param cognome Cognome del docente (non nullo); viene salvato con l'iniziale maiuscola.
     * 
     * @throws EmailNonValidaException Se l'email fornita non termina con "@unisa.it".
     * 
     * @pre nome e cognome non nulli 
     * @post i get restituiscono i valori passati al costruttore, con nome e cognome
     *       con l'iniziale maiuscola ed email in minuscolo
     */
    public Docente(String email, String nome, String cognome) throws EmailNonValidaException {
        this.nome = inizialeMaiuscola(nome);
        this.cognome = inizialeMaiuscola(cognome);
        String e = email.trim().toLowerCase(); // l'email si salva sempre in minuscolo
        if(isMailUnisa(e)) this.email = e;
        else throw new EmailNonValidaException("Inserimento non andato a buon fine, la mail non ha un formato valido");
    }

    /**
     * @brief Restituisce l'email istituzionale del docente.
     * @return L'email del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Modifica il nome del docente.
     * @param nome Il nuovo nome del docente (non nullo); viene salvato con l'iniziale maiuscola.
     * 
     * @pre il valore non è vuoto
     * @post getNome() restituisce nome con l'iniziale maiuscola.
     */
    public void setNome(String nome) {
        this.nome = inizialeMaiuscola(nome);
    }

    /**
     * @brief Modifica il cognome del docente.
     * @param cognome Il nuovo cognome del docente (non nullo); viene salvato con l'iniziale maiuscola.
     * 
     * @pre il valore non è vuoto
     * @post getCognome() restituisce cognome con l'iniziale maiuscola.
     */
    public void setCognome(String cognome) {
        this.cognome = inizialeMaiuscola(cognome);
    }

    /**
     * @brief Modifica l'email istituzionale del docente.
     *
     * @param email La nuova email del docente (deve terminare con "@unisa.it";
     *              maiuscole e minuscole indifferenti, viene salvata in minuscolo).
     * @throws EmailNonValidaException Se la nuova email non termina con "@unisa.it".
     * 
     * @post se non lancia eccezioni getEmail() restituisce email in minuscolo; altrimenti l'email resta la precedente.
     */
    public void setEmail(String email) throws EmailNonValidaException {
        String e = email.trim().toLowerCase(); // l'email si salva sempre in minuscolo
        if(isMailUnisa(e)) this.email = e;
        else throw new EmailNonValidaException ("Cambio non andato a buon fine, la mail non ha un formato valido.");
    }

    /**
     * @brief Restituisce il testo senza spazi iniziali e finali e con la prima lettera maiuscola.
     *
     * Le altre lettere restano come sono state scritte (es. "rossi" diventa "Rossi",
     * "de Luca" diventa "De Luca").
     *
     * @param testo Il nome o il cognome inserito.
     * @return Il testo con l'iniziale maiuscola (una stringa vuota resta vuota).
     */
    private static String inizialeMaiuscola(String testo) {
        String t = testo.trim();
        if (t.isEmpty()) {
            return t;
        }
        return t.substring(0, 1).toUpperCase() + t.substring(1);
    }

    /**
     * @brief Verifica che l'email appartenga al dominio istituzionale dell'università.
     *
     * @param email L'indirizzo email da validare.
     * Accetta solo indirizzi della forma nome@unisa.it, dove il nome contiene
     * lettere minuscole, cifre, punto, trattino o underscore (l'email arriva già in minuscolo).
     *
     * @return @c true se l'email ha la forma indicata, @c false altrimenti
     *         (es. "@unisa.it", "mario rossi@unisa.it", "a@b@unisa.it").
     */
    private boolean isMailUnisa(String email) {
        // prima di @unisa.it almeno un carattere tra lettere minuscole, cifre, punto, trattino e underscore
        return email.matches("[a-z0-9._-]+@unisa\\.it");
    }

    /**
     * @brief Confronta questo docente con un altro.
     *
     * L'ordinamento avviene in ordine alfabetico crescente prima per cognome
     * e, a parità di cognome, per nome (RF4.1, RF5.2); a parità di entrambi decide
     * l'email, così due docenti omonimi non risultano mai "uguali" nell'ordinamento
     * (compareTo coerente con equals).
     *
     * @param altro Il docente con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questo docente precede,
     *         è uguale (stessa email) o segue @p altro.
     */
    @Override
    public int compareTo(Docente altro) {
        int app = this.cognome.compareTo(altro.cognome);
        if(app == 0){
            app = this.nome.compareTo(altro.nome);
        }
        if(app == 0){
            app = this.email.compareTo(altro.email); // spareggio: coerente con equals
        }
        return app;
    }

    /**
     * @brief Verifica l'uguaglianza tra questo docente e un altro oggetto.
     *
     * Due docenti sono considerati uguali se hanno la stessa email (@ref email).
     *
     * @param o L'oggetto da confrontare.
     * @return @c true se i due oggetti rappresentano lo stesso docente, @c false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if(this == o){
            return true;
        }
        if(!(o instanceof Docente)){
            return false;
        }
        Docente app = (Docente)o;
        return this.email.equals(app.email);
    }

    /**
     * @brief Calcola il codice hash del docente basato sulla sua email.
     * @return Il valore hash del docente.
     */
    @Override
    public int hashCode() {
        return this.email.hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     * @return Stringa descrittiva contenente i dati del docente.
     */
    @Override
    public String toString() {
        return this.cognome + " " + this.nome + " (" + this.email + ")";
    }
}