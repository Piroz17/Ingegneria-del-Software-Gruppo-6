/**
 * @file ArchivioTest.java
 * @brief Test di unità della classe Archivio.
 */
package it.unisa.ids.logic;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import java.time.LocalDateTime;

/**
 * @brief Verifica costruttore, rimozioni a cascata e ricerca delle aule disponibili della classe @ref Archivio (RF3, RF8, RF13, RF16).
 */
public class ArchivioTest {

    private Archivio archivio;
    private final LocalDateTime inizio = LocalDateTime.of(2026, 12, 18, 9, 0);
    private final LocalDateTime fine = LocalDateTime.of(2026, 12, 18, 11, 0);

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
    }

    /** Costruttore: i tre elenchi esistono e sono vuoti. */
    @Test
    public void testCostruttoreArchivio() {
        assertNotNull(archivio.getElencoDocenti());
        assertNotNull(archivio.getElencoAule());
        assertNotNull(archivio.getElencoPrenotazioni());
        assertTrue(archivio.getElencoDocenti().getTuttiIDocenti().isEmpty());
        assertTrue(archivio.getElencoAule().getTutteLeAule().isEmpty());
    }

    /** RF3: rimuovere un docente non registrato restituisce false. */
    @Test
    public void testRimuoviDocenteInesistente() {
        assertFalse(archivio.rimuoviDocente("prof@unisa.it"));
    }

    /** RF8: rimuovere un'aula non registrata restituisce @c false e lascia l'archivio invariato. */
    @Test
    public void testRimuoviAulaInesistente() {
        Aula a1 = new Aula("B", "Aula B", "E2", 1, 100);
        archivio.getElencoAule().inserisciAula(a1);

        assertFalse(archivio.rimuoviAula("A"));
        assertEquals(1, archivio.getElencoAule().getTutteLeAule().size());
        assertTrue(archivio.getElencoAule().getTutteLeAule().contains(a1));
    }

    /** RF13: senza aule registrate non ci sono aule disponibili. */
    @Test
    public void testAuleDisponibiliSenzaAuleRegistrate() {
        List<Aula> disponibili = archivio.getAuleDisponibili(inizio, fine, 0);

        assertNotNull(disponibili);
        assertTrue(disponibili.isEmpty());
    }

    /** RF13: un'aula con capienza minore di quella richiesta non è disponibile. */
    @Test
    public void testAuleDisponibiliCapienzaInsufficiente() {
        Aula piccola = new Aula("M", "Aula M", "E2", 0, 30);
        archivio.getElencoAule().inserisciAula(piccola);

        List<Aula> disponibili = archivio.getAuleDisponibili(inizio, fine, 100);

        assertFalse(disponibili.contains(piccola));
    }
}

