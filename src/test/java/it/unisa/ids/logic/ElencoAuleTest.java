/**
 * @file ElencoAuleTest.java
 * @brief Test di unità della classe ElencoAule.
 */
package it.unisa.ids.logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/**
 * @brief Verifica inserimento, modifica, eliminazione e ricerca delle aule
 *        della classe @ref ElencoAule (RF6, RF7, RF8, RF9, RF10).
 */
public class ElencoAuleTest {

    private ElencoAule elenco;
    private Aula p1;

    @BeforeEach
    public void setUp() {
        elenco = new ElencoAule();
        p1 = new Aula("P1", "Aula P1", "E", 1, 100);
    }

    /** RF6: un'aula con codice nuovo viene inserita. */
    @Test
    public void testInserisciAulaNuova() {
        assertTrue(elenco.inserisciAula(p1));
        assertEquals(1, elenco.getTutteLeAule().size());
        assertTrue(elenco.getTutteLeAule().contains(p1));
    }
}

