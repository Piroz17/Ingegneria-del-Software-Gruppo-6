/**
 * @file ElencoDocentiTest.java
 * @brief Test di unità della classe ElencoDocenti.
 */
package it.unisa.ids.logic;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;

/**
 * @brief Verifica inserimento, modifica, eliminazione, ricerca e visualizzazione
 *        dei docenti della classe @ref ElencoDocenti (RF1, RF2, RF3, RF4, RF5).
 */
public class ElencoDocentiTest {

    private ElencoDocenti elenco;
    private Docente vPirozzi;
    private Docente fPirozzi;
    private Docente sPorzio;

    @BeforeEach
    public void setUp() throws EmailNonValidaException {
        elenco = new ElencoDocenti();
        vPirozzi = new Docente("v.pirozzi@unisa.it", "Vincenzo", "Pirozzi");
        fPirozzi = new Docente("f.pirozzi@unisa.it", "Francesco", "Pirozzi");
        sPorzio = new Docente("s.porzio@unisa.it", "Simone", "Porzio");
    }

    /** Costruttore: l'elenco appena creato è vuoto (@post del costruttore). */
    @Test
    public void testCostruttoreElencoVuoto() {
        assertTrue(elenco.getTuttiIDocenti().isEmpty());
    }

    /** RF1: un docente con un'email non ancora registrata viene inserito. */
    @Test
    public void testInserisciNuovoDocente() {
        assertTrue(elenco.inserisciDocente(vPirozzi));
        assertEquals(1, elenco.getTuttiIDocenti().size());
        assertTrue(elenco.getTuttiIDocenti().contains(vPirozzi));
    }

    /** RF1.3: un docente con un'email già registrata, anche con maiuscole diverse, non viene inserito. */
    @Test
    public void testInserisciEmailDuplicata() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);
        Docente stessaEmail = new Docente("V.PIROZZI@unisa.it", "Armando", "Pirozzi");

        assertFalse(elenco.inserisciDocente(stessaEmail));
        assertEquals(1, elenco.getTuttiIDocenti().size());

        Docente rimasto = elenco.getTuttiIDocenti().get(0);
        assertEquals("v.pirozzi@unisa.it", rimasto.getEmail());
        assertEquals("Vincenzo", rimasto.getNome());
        assertEquals("Pirozzi", rimasto.getCognome());
    }

    /** RF2, RF2.3: un docente esistente quando viene modificato resta lo stesso oggetto (così non perde il collegamento con le prenotazioni). */
    @Test
    public void testModificaDocenteEsistente() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);

        assertTrue(elenco.modificaDocente("v.pirozzi@unisa.it", "Vincenzino", "Pirozzi", "vincenzo.pirozzi@unisa.it"));
        assertEquals(1, elenco.getTuttiIDocenti().size());

        Docente modificato = elenco.getTuttiIDocenti().get(0);
        assertSame(vPirozzi, modificato);
        assertEquals("vincenzo.pirozzi@unisa.it", modificato.getEmail());
        assertEquals("Vincenzino", modificato.getNome());
        assertEquals("Pirozzi", modificato.getCognome());
    }

    /** RF2: la modifica di un docente non registrato non riesce e l'elenco resta invariato. */
    @Test
    public void testModificaDocenteInesistente() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);

        assertFalse(elenco.modificaDocente("inesistente@unisa.it", "Armando", "Purgante", "a.purgante@unisa.it"));
        assertEquals(1, elenco.getTuttiIDocenti().size());

        Docente rimasto = elenco.getTuttiIDocenti().get(0);
        assertEquals("v.pirozzi@unisa.it", rimasto.getEmail());
        assertEquals("Vincenzo", rimasto.getNome());
        assertEquals("Pirozzi", rimasto.getCognome());
    }

    /** RF1.3: non si può dare a un docente l'email di un altro docente, anche con maiuscole diverse. */
    @Test
    public void testModificaEmailDiUnAltroDocente() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);
        elenco.inserisciDocente(sPorzio);

        assertFalse(elenco.modificaDocente("v.pirozzi@unisa.it", "Vincenzo", "Pirozzi", "S.PORZIO@unisa.it"));

        assertEquals("v.pirozzi@unisa.it", vPirozzi.getEmail());
        assertEquals("Vincenzo", vPirozzi.getNome());
        assertEquals("s.porzio@unisa.it", sPorzio.getEmail());
        assertEquals("Simone", sPorzio.getNome());
    }

    /** RF2: si può cambiare solo il nome lasciando la stessa email. */
    @Test
    public void testModificaSoloNomeStessaEmail() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);

        assertTrue(elenco.modificaDocente("v.pirozzi@unisa.it", "Vincent", "Pirozzi", "v.pirozzi@unisa.it"));
        assertEquals("Vincent", vPirozzi.getNome());
        assertEquals("v.pirozzi@unisa.it", vPirozzi.getEmail());
    }

    /** RF1.2: una nuova email che non termina con "@unisa.it" lancia l'eccezione e il docente resta invariato. */
    @Test
    public void testModificaEmailNonUnisa() throws EmailNonValidaException {
        elenco.inserisciDocente(vPirozzi);

        assertThrows(EmailNonValidaException.class,
                () -> elenco.modificaDocente("v.pirozzi@unisa.it", "Vincent", "Pirozzi", "v.pirozzi@gmail.com"));

        assertEquals("v.pirozzi@unisa.it", vPirozzi.getEmail());
        assertEquals("Vincenzo", vPirozzi.getNome());
        assertEquals("Pirozzi", vPirozzi.getCognome());
    }

    /** RF5: la ricerca per cognome parziale trova solo i docenti corrispondenti, ordinati per cognome e nome. */
    @Test
    public void testCercaPerCognomeParziale() {
        elenco.inserisciDocente(sPorzio);
        elenco.inserisciDocente(vPirozzi);
        elenco.inserisciDocente(fPirozzi);

        List<Docente> trovati = elenco.cercaDocente("piro");

        assertEquals(2, trovati.size());
        assertSame(fPirozzi, trovati.get(0));
        assertSame(vPirozzi, trovati.get(1));
    }

    /** RF5: la ricerca per parte dell'email trova il docente anche se il testo non è nel cognome. */
    @Test
    public void testCercaPerParteDellEmail() {
        elenco.inserisciDocente(sPorzio);
        elenco.inserisciDocente(vPirozzi);

        List<Docente> trovati = elenco.cercaDocente("s.por");

        assertEquals(1, trovati.size());
        assertSame(sPorzio, trovati.get(0));
    }

    /** RF5: la ricerca non distingue tra maiuscole e minuscole. */
    @Test
    public void testCercaConMaiuscole() {
        elenco.inserisciDocente(sPorzio);
        elenco.inserisciDocente(vPirozzi);
        elenco.inserisciDocente(fPirozzi);

        List<Docente> trovati = elenco.cercaDocente("PIROZZI");

        assertEquals(2, trovati.size());
        assertSame(fPirozzi, trovati.get(0));
        assertSame(vPirozzi, trovati.get(1));
    }

    /** RF5: se nessun docente corrisponde la ricerca restituisce una lista vuota. */
    @Test
    public void testCercaNessunRisultato() {
        elenco.inserisciDocente(sPorzio);
        elenco.inserisciDocente(vPirozzi);

        List<Docente> trovati = elenco.cercaDocente("rossi");

        assertNotNull(trovati);
        assertTrue(trovati.isEmpty());
    }

    /** RF4: l'elenco dei docenti è ordinato per cognome e, con cognomi uguali, per nome. */
    @Test
    public void testGetTuttiIDocentiOrdinati() {
        elenco.inserisciDocente(sPorzio);
        elenco.inserisciDocente(vPirozzi);
        elenco.inserisciDocente(fPirozzi);

        List<Docente> tutti = elenco.getTuttiIDocenti();

        assertEquals(3, tutti.size());
        assertSame(fPirozzi, tutti.get(0));
        assertSame(vPirozzi, tutti.get(1));
        assertSame(sPorzio, tutti.get(2));
    }

    /** Design (collezioni protette): la lista restituita non è modificabile dall'esterno. */
    @Test
    public void testGetTuttiIDocentiNonModificabile() {
        elenco.inserisciDocente(vPirozzi);

        List<Docente> tutti = elenco.getTuttiIDocenti();

        assertThrows(UnsupportedOperationException.class, () -> tutti.add(sPorzio));
        assertThrows(UnsupportedOperationException.class, () -> tutti.remove(vPirozzi));
        assertEquals(1, elenco.getTuttiIDocenti().size());
    }

    /** RF3: un docente registrato viene eliminato e non è più nell'elenco. */
    @Test
    public void testEliminaDocenteEsistente() {
        elenco.inserisciDocente(vPirozzi);
        elenco.inserisciDocente(sPorzio);

        assertTrue(elenco.eliminaDocente("v.pirozzi@unisa.it"));

        assertEquals(1, elenco.getTuttiIDocenti().size());
        assertFalse(elenco.getTuttiIDocenti().contains(vPirozzi));
        assertTrue(elenco.getTuttiIDocenti().contains(sPorzio));
    }

    /** RF3: l'eliminazione di un docente non registrato non riesce e l'elenco resta invariato. */
    @Test
    public void testEliminaDocenteInesistente() {
        elenco.inserisciDocente(vPirozzi);

        assertFalse(elenco.eliminaDocente("inesistente@unisa.it"));

        assertEquals(1, elenco.getTuttiIDocenti().size());
        assertTrue(elenco.getTuttiIDocenti().contains(vPirozzi));
    }
}
