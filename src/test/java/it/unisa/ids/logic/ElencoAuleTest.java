/**
 * @file ElencoAuleTest.java
 * @brief Test di unità della classe ElencoAule.
 */
package it.unisa.ids.logic;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.List;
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

    /** RF6.2: un'aula con un codice già registrato non viene inserita. */
    @Test
    public void testInserisciCodiceDuplicato() {
        elenco.inserisciAula(p1);
        Aula stessoCodice = new Aula("P1", "Altro nome", "F", 2, 30);

        assertFalse(elenco.inserisciAula(stessoCodice));
        assertEquals(1, elenco.getTutteLeAule().size());
        assertSame(p1, elenco.getTutteLeAule().get(0));
    }

    /** RF7.1: si modificano nome e capienza; codice, edificio e piano restano uguali. */
    @Test
    public void testModificaAula() {
        elenco.inserisciAula(p1);

        assertTrue(elenco.modificaAula("P1", "Aula Magna", 250));
        assertEquals("Aula Magna", p1.getNome());
        assertEquals(250, p1.getCapienza());
        assertEquals("P1", p1.getCodice());
        assertEquals("E", p1.getEdificio());
        assertEquals(1, p1.getPiano());
    }

    /** RF8: un'aula eliminata non è più nell'elenco. */
    @Test
    public void testEliminaAula() {
        Aula p2 = new Aula("P2", "Aula P2", "E", 1, 50);
        elenco.inserisciAula(p1);
        elenco.inserisciAula(p2);

        assertTrue(elenco.eliminaAula("P1"));
        assertEquals(1, elenco.getTutteLeAule().size());
        assertFalse(elenco.getTutteLeAule().contains(p1));
        assertTrue(elenco.getTutteLeAule().contains(p2));
    }

    /** RF9: i filtri si combinano; i campi vuoti non filtrano (UC-09). */
    @Test
    public void testCercaAuleFiltriCombinati() {
        Aula p2 = new Aula("P2", "Aula P2", "E", 1, 50);
        Aula f1 = new Aula("F1", "Aula F1", "F", 0, 200);
        elenco.inserisciAula(p1);
        elenco.inserisciAula(p2);
        elenco.inserisciAula(f1);

        List<Aula> risultati = elenco.cercaAule("", "", "E", 60);

        assertEquals(List.of(p1), risultati);
        assertThrows(UnsupportedOperationException.class, () -> risultati.add(p2));
    }

    /** RF9: nella ricerca maiuscole e minuscole non contano (ipotesi di progetto). */
    @Test
    public void testCercaAuleSenzaMaiuscole() {
        elenco.inserisciAula(p1);

        assertEquals(List.of(p1), elenco.cercaAule("p1", "", "", 0));
        assertEquals(List.of(p1), elenco.cercaAule("", "aula p1", "e", 0));
    }

    /** RF9: codice, nome ed edificio si possono cercare anche con una parte del testo. */
    @Test
    public void testCercaAuleParziale() {
        Aula magna = new Aula("MAGNA", "Aula Magna", "Edificio A", 0, 400);
        elenco.inserisciAula(p1);
        elenco.inserisciAula(magna);

        assertEquals(List.of(magna), elenco.cercaAule("", "magna", "", 0));
        assertEquals(List.of(magna), elenco.cercaAule("mag", "", "", 0));
        assertEquals(List.of(magna), elenco.cercaAule("", "", "edificio a", 0));
    }

    /** RF9.3: i risultati sono ordinati per edificio e poi per capienza. */
    @Test
    public void testCercaAuleOrdinate() {
        Aula p2 = new Aula("P2", "Aula P2", "E", 1, 50);
        Aula a1 = new Aula("A1", "Aula A1", "A", 0, 300);
        elenco.inserisciAula(p1);
        elenco.inserisciAula(a1);
        elenco.inserisciAula(p2);

        assertEquals(List.of(a1, p2, p1), elenco.cercaAule("", "", "", 0));
    }

    /** RF10: la lista delle aule non si può modificare dall'esterno (design, collezioni protette). */
    @Test
    public void testGetTutteLeAuleNonModificabile() {
        elenco.inserisciAula(p1);
        List<Aula> aule = elenco.getTutteLeAule();
        Aula p2 = new Aula("P2", "Aula P2", "E", 1, 50);

        assertThrows(UnsupportedOperationException.class, () -> aule.add(p2));
        assertEquals(1, elenco.getTutteLeAule().size());
    }

    /** RF10: l'elenco completo è ordinato come la ricerca (edificio, capienza, codice). */
    @Test
    public void testGetTutteLeAuleOrdinate() {
        Aula f2 = new Aula("F2", "Aula F2", "F", 0, 100);
        Aula magna = new Aula("MAGNA", "Aula Magna", "A", 0, 400);
        Aula f1 = new Aula("F1", "Aula F1", "F", 0, 100);
        elenco.inserisciAula(f2);
        elenco.inserisciAula(magna);
        elenco.inserisciAula(f1);

        assertEquals(List.of(magna, f1, f2), elenco.getTutteLeAule());
    }

    /** Costruttore: un elenco nuovo è vuoto. */
    @Test
    public void testCostruttoreElencoVuoto() {
        assertTrue(elenco.getTutteLeAule().isEmpty());
    }

    /** RF7.1: la modifica di un'aula non registrata non riesce. */
    @Test
    public void testModificaAulaInesistente() {
        elenco.inserisciAula(p1);

        assertFalse(elenco.modificaAula("X9", "Aula Magna", 250));
        assertEquals("Aula P1", p1.getNome());
        assertEquals(100, p1.getCapienza());
    }

    /** RF8: l'eliminazione di un'aula non registrata non riesce e l'elenco resta invariato. */
    @Test
    public void testEliminaAulaInesistente() {
        elenco.inserisciAula(p1);

        assertFalse(elenco.eliminaAula("X9"));
        assertEquals(List.of(p1), elenco.getTutteLeAule());
    }

    /** RF10: l'iteratore scorre tutte le aule ma non permette di rimuoverle. */
    @Test
    public void testIterator() {
        Aula p2 = new Aula("P2", "Aula P2", "E", 1, 50);
        elenco.inserisciAula(p1);
        elenco.inserisciAula(p2);

        int conteggio = 0;
        for (Aula a : elenco) {
            conteggio++;
        }
        assertEquals(2, conteggio);

        Iterator<Aula> it = elenco.iterator();
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.remove());
        assertEquals(2, elenco.getTutteLeAule().size());
    }

}

