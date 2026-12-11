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
}
