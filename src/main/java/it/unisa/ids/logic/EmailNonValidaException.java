/**
 * @file EmailNonValidaException.java
 * @brief Eccezione lanciata quando l'email di un docente non è valida.
 */
package it.unisa.ids.logic;

/**
 * @class EmailNonValidaException
 * @brief Eccezione controllata per la validazione dell'email istituzionale di un docente.
 *
 * Viene lanciata quando l'indirizzo email fornito per un docente non termina
 * con il dominio istituzionale "@unisa.it".
 */
public class EmailNonValidaException extends Exception {

    /**
     * @brief Costruisce una nuova eccezione senza messaggio di dettaglio.
     */
    public EmailNonValidaException() {
        super();
    }

    /**
     * @brief Costruisce una nuova eccezione con un messaggio di dettaglio specificato.
     *
     * @param message Il messaggio che descrive la causa dell'errore.
     */
    public EmailNonValidaException(String message) {
        super(message);
    }
}