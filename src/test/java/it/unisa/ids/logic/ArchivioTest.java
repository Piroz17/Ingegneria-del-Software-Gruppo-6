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
    private final LocalDateTime inizio = LocalDateTime.of(2106, 4, 26, 9, 0);
    private final LocalDateTime fine = LocalDateTime.of(2106, 4, 26, 11, 0);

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

    /** RF3: rimuovendo un docente si cancellano anche le sue prenotazioni e non quelle degli altri docenti. */
    @Test
    public void testRimuoviDocenteConPrenotazioni() throws EmailNonValidaException {
        Docente abeleProf = new Docente("a.prof@unisa.it", "Abele", "Prof");
        Docente dennisProf = new Docente("d.prof@unisa.it", "Dennis", "Prof");
        Aula aula = new Aula("B", "Aula B", "E2", 1, 100);
        archivio.getElencoDocenti().inserisciDocente(abeleProf);
        archivio.getElencoDocenti().inserisciDocente(dennisProf);
        archivio.getElencoAule().inserisciAula(aula);

        Prenotazione diAbele = new Prenotazione(abeleProf, "Analisi", "Lezione", inizio, fine, aula, null);
        Prenotazione diDennis = new Prenotazione(dennisProf, "Fisica", "Lezione", fine, fine.plusHours(2), aula, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(diAbele, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(diDennis, null);

        assertTrue(archivio.rimuoviDocente("a.prof@unisa.it"));

        assertFalse(archivio.getElencoDocenti().getTuttiIDocenti().contains(abeleProf));
        List<Prenotazione> rimaste = archivio.getElencoPrenotazioni().getPrenotazioniNonDecorse(null, null);
        assertEquals(1, rimaste.size());
        assertSame(diDennis, rimaste.get(0));
    }

    /** RF8: rimuovendo un'aula si cancellano anche le sue prenotazioni e non quelle delle altre aule. */
    @Test
    public void testRimuoviAulaConPrenotazioni() throws EmailNonValidaException {
        Docente abeleProf = new Docente("a.prof@unisa.it", "Abele", "Prof");
        Aula p3 = new Aula("P3", "Aula P3", "E2", 1, 100);
        Aula p4 = new Aula("P4", "Aula P4", "E2", 1, 100);
        archivio.getElencoDocenti().inserisciDocente(abeleProf);
        archivio.getElencoAule().inserisciAula(p3);
        archivio.getElencoAule().inserisciAula(p4);

        Prenotazione inP3 = new Prenotazione(abeleProf, "Analisi", "Lezione", inizio, fine, p3, null);
        Prenotazione inP4 = new Prenotazione(abeleProf, "Fisica", "Lezione", fine, fine.plusHours(2), p4, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(inP3, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(inP4, null);

        assertTrue(archivio.rimuoviAula("P3"));

        assertFalse(archivio.getElencoAule().getTutteLeAule().contains(p3));
        List<Prenotazione> rimaste = archivio.getElencoPrenotazioni().getPrenotazioniNonDecorse(null, null);
        assertEquals(1, rimaste.size());
        assertSame(inP4, rimaste.get(0));
    }

    /** RF13: un'aula senza prenotazioni e con capienza sufficiente risulta disponibile. */
    @Test
    public void testAuleDisponibiliAulaLibera() {
        Aula aula = new Aula("P3", "Aula P3", "E2", 1, 100);
        archivio.getElencoAule().inserisciAula(aula);

        List<Aula> disponibili = archivio.getAuleDisponibili(inizio, fine, 50);

        assertEquals(1, disponibili.size());
        assertSame(aula, disponibili.get(0));
    }

    /** RF13: un'aula prenotata nella fascia richiesta non è disponibile, un'altra aula libera sì. */
    @Test
    public void testAuleDisponibiliAulaOccupata() throws EmailNonValidaException {
        Docente abeleProf = new Docente("a.prof@unisa.it", "Abele", "Prof");
        Aula occupata = new Aula("P3", "Aula P3", "E2", 1, 100);
        Aula libera = new Aula("P4", "Aula P4", "E2", 1, 100);
        archivio.getElencoDocenti().inserisciDocente(abeleProf);
        archivio.getElencoAule().inserisciAula(occupata);
        archivio.getElencoAule().inserisciAula(libera);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(
                new Prenotazione(abeleProf, "Analisi", "Lezione", inizio, fine, occupata, null), null);

        List<Aula> disponibili = archivio.getAuleDisponibili(inizio, fine, 50);

        assertEquals(1, disponibili.size());
        assertSame(libera, disponibili.get(0));
    }

    /** RF16: le alternative sono le altre aule libere nella stessa fascia con capienza almeno uguale. */
    @Test
    public void testSuggerisciAuleAlternative() throws EmailNonValidaException {
        Docente abeleProf = new Docente("a.prof@unisa.it", "Abele", "Prof");
        Aula richiesta = new Aula("P3", "Aula P3", "E2", 1, 100);
        Aula grande = new Aula("P4", "Aula P4", "E2", 1, 150);
        Aula piccola = new Aula("P5", "Aula P5", "E2", 1, 30);
        archivio.getElencoDocenti().inserisciDocente(abeleProf);
        archivio.getElencoAule().inserisciAula(richiesta);
        archivio.getElencoAule().inserisciAula(grande);
        archivio.getElencoAule().inserisciAula(piccola);

        Prenotazione p = new Prenotazione(abeleProf, "Analisi", "Lezione", inizio, fine, richiesta, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(p, null);

        List<Aula> alternative = archivio.suggerisciAuleAlternative(p);

        assertEquals(1, alternative.size());
        assertSame(grande, alternative.get(0));
    }

    /** RF16: se non ci sono altre aule libere adatte la lista delle alternative è vuota (non null). */
    @Test
    public void testSuggerisciAuleAlternativeNessuna() throws EmailNonValidaException {
        Docente abeleProf = new Docente("a.prof@unisa.it", "Abele", "Prof");
        Aula richiesta = new Aula("P3", "Aula P3", "E2", 1, 100);
        archivio.getElencoDocenti().inserisciDocente(abeleProf);
        archivio.getElencoAule().inserisciAula(richiesta);

        Prenotazione p = new Prenotazione(abeleProf, "Analisi", "Lezione", inizio, fine, richiesta, null);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(p, null);

        List<Aula> alternative = archivio.suggerisciAuleAlternative(p);

        assertNotNull(alternative);
        assertTrue(alternative.isEmpty());
    }
}
