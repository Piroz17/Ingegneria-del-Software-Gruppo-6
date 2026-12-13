/**
 * @file PrenotazioneTest.java
 * @brief Suite di test JUnit 5 per la classe Prenotazione.
 */
package it.unisa.ids.logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private Docente docente1;
    private Docente docente2;
    private Aula aula1;
    private Aula aula2;
    private LocalDateTime inizioBase;
    private LocalDateTime fineBase;

    @BeforeEach
    void setUp() throws EmailNonValidaException {
        docente1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("l.bianchi@unisa.it", "Luigi", "Bianchi");
        aula1 = new Aula("A1", "Aula 1", "F", 0, 100);
        aula2 = new Aula("A2", "Aula 2", "F3", 1, 50);
        inizioBase = LocalDateTime.of(2026, 12, 15, 10, 0);
        fineBase = LocalDateTime.of(2026, 12, 15, 12, 0);
    }

    /**
     * @brief Verifica RF11.1 e RF14: corretta inizializzazione e lettura di tutti i dati
     *        della prenotazione (docente responsabile, denominazione, tipo attività,
     *        data/ora di inizio e fine, data singola, ora di inizio e fine, aula assegnata,
     *        identificativo serie).
     */
    @Test
    void testCostruttoreEGetterRF11_1() {
        Prenotazione p = new Prenotazione(docente1, "Ingegneria del Software", "Lezione", inizioBase, fineBase, aula1, null);

        assertNotNull(p.getCodice());
        assertEquals(docente1, p.getResponsabile());
        assertEquals("Ingegneria del Software", p.getNome());
        assertEquals("Lezione", p.getTipo());
        assertEquals(inizioBase, p.getInizio());
        assertEquals(fineBase, p.getFine());
        assertEquals(LocalDate.of(2026, 12, 15), p.getData());
        assertEquals(LocalTime.of(10, 0), p.getOraInizio());
        assertEquals(LocalTime.of(12, 0), p.getOraFine());
        assertEquals(aula1, p.getAula());
        assertNull(p.getSerieId());
        assertFalse(p.isRicorrente());
    }

    /**
     * @brief Verifica RF11, RF12, RF17: generazione di un codice identificativo
     *        univoco per ciascuna istanza di prenotazione creata.
     */
    @Test
    void testCodiceUnivoco() {
        Prenotazione p1 = new Prenotazione(docente1, "Lezione", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "Lezione", "Lezione", inizioBase, fineBase, aula1, null);

        assertNotEquals(p1.getCodice(), p2.getCodice());
    }

    /**
     * @brief Verifica RF11.1: distinzione tra prenotazione singola (serieId nullo)
     *        e prenotazione appartenente a una serie ricorrente (serieId valorizzato).
     */
    @Test
    void testIsRicorrente() {
        Prenotazione pSingola = new Prenotazione(docente1, "Lezione", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione pSerie = new Prenotazione(docente1, "Lezione", "Lezione", inizioBase, fineBase, aula1, "SERIE-1");

        assertFalse(pSingola.isRicorrente());
        assertTrue(pSerie.isRicorrente());
        assertEquals("SERIE-1", pSerie.getSerieId());
    }

    /**
     * @brief Verifica RF11.2 e RF13.1: controllo diretto di sovrapposizione tra la fascia
     *        oraria della prenotazione e un intervallo temporale dato (sovrapposizione identica,
     *        parziale iniziale/finale, contenimento interno/esterno, fasce consecutive e disgiunte).
     */
    @Test
    void testSiSovrapponeOrarioRF11_2_RF13_1() {
        Prenotazione p = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);

        // Sovrapposizioni (devono restituire true)
        assertTrue(p.siSovrapponeOrario(inizioBase, fineBase));
        assertTrue(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0)));
        assertTrue(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 11, 0), LocalDateTime.of(2026, 12, 15, 13, 0)));
        assertTrue(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 10, 30), LocalDateTime.of(2026, 12, 15, 11, 30)));
        assertTrue(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 13, 0)));

        // Non sovrapposizioni: fasce consecutive e disgiunte (devono restituire false)
        assertFalse(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 12, 0), LocalDateTime.of(2026, 12, 15, 14, 0)));
        assertFalse(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 8, 0), LocalDateTime.of(2026, 12, 15, 10, 0)));
        assertFalse(p.siSovrapponeOrario(LocalDateTime.of(2026, 12, 15, 14, 0), LocalDateTime.of(2026, 12, 15, 16, 0)));
    }

    /**
     * @brief Verifica RF11.2: rilevamento della sovrapposizione oraria parziale
     *        tra due prenotazioni assegnate alla stessa aula.
     */
    @Test
    void testSiSovrapponeStessaAulaRF11_2() {
        Prenotazione p1 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente2, "Corso B", "Lezione",
                LocalDateTime.of(2026, 12, 15, 11, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                aula1, null);

        assertTrue(p1.siSovrappone(p2));
        assertTrue(p2.siSovrappone(p1));
    }

    /**
     * @brief Verifica RF11.4: rilevamento del conflitto quando lo stesso docente
     *        risulta impegnato contemporaneamente in aule diverse.
     */
    @Test
    void testSiSovrapponeStessoDocenteAuleDiverseRF11_4() {
        Prenotazione p1 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "Corso B", "Lezione",
                LocalDateTime.of(2026, 12, 15, 11, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                aula2, null);

        assertTrue(p1.siSovrappone(p2));
        assertTrue(p2.siSovrappone(p1));
    }

    /**
     * @brief Verifica RF11.2: rilevamento della sovrapposizione quando la fascia oraria
     *        di una prenotazione contiene interamente quella di un'altra.
     */
    @Test
    void testSiSovrapponeContenimentoTotale() {
        Prenotazione esterna = new Prenotazione(docente1, "Esame", "Esame",
                LocalDateTime.of(2026, 12, 15, 9, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                aula1, null);
        Prenotazione interna = new Prenotazione(docente2, "Seminario", "Seminario", inizioBase, fineBase, aula1, null);

        assertTrue(esterna.siSovrappone(interna));
        assertTrue(interna.siSovrappone(esterna));
    }

    /**
     * @brief Verifica RF11.2: due prenotazioni consecutive (l'una inizia esattamente
     *        quando l'altra termina) non si sovrappongono e sono ammesse.
     */
    @Test
    void testNonSiSovrapponeConsecutiveRF11_2() {
        Prenotazione p1 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "Corso B", "Lezione",
                LocalDateTime.of(2026, 12, 15, 12, 0),
                LocalDateTime.of(2026, 12, 15, 14, 0),
                aula1, null);

        assertFalse(p1.siSovrappone(p2));
        assertFalse(p2.siSovrappone(p1));
    }

    /**
     * @brief Verifica RF11.2 e RF11.4: prenotazioni nella stessa fascia oraria
     *        con aule e docenti diversi non generano sovrapposizione.
     */
    @Test
    void testNonSiSovrapponeRisorseDiverse() {
        Prenotazione p1 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente2, "Corso B", "Lezione", inizioBase, fineBase, aula2, null);

        assertFalse(p1.siSovrappone(p2));
        assertFalse(p2.siSovrappone(p1));
    }

    /**
     * @brief Verifica il contratto di equals e hashCode basato sul codice univoco.
     */
    @Test
    void testEqualsEHashCode() {
        Prenotazione p1 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);

        assertEquals(p1, p1);
        assertNotEquals(p1, p2);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "altro");
        assertEquals(p1.hashCode(), p1.hashCode());
    }

    /**
     * @brief Verifica RF14: presenza dei dati orari nella rappresentazione testuale.
     */
    @Test
    void testToString() {
        Prenotazione p = new Prenotazione(docente1, "Corso A", "Lezione", inizioBase, fineBase, aula1, null);
        String descrizione = p.toString();

        assertNotNull(descrizione);
        assertTrue(descrizione.contains(inizioBase.toString()));
        assertTrue(descrizione.contains(fineBase.toString()));
    }

    /**
     * @brief Verifica RF15 e NF1: serializzazione e deserializzazione su stream
     *        di un oggetto Prenotazione mantenendo intatti tutti i suoi campi.
     */
    @Test
    void testSerializzazioneRF15() throws Exception {
        Prenotazione originale = new Prenotazione(docente1, "IDS", "Lezione", inizioBase, fineBase, aula1, "SERIE-X");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originale);
        }

        Prenotazione deserializzata;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserializzata = (Prenotazione) ois.readObject();
        }

        assertEquals(originale, deserializzata);
        assertEquals(originale.getCodice(), deserializzata.getCodice());
        assertEquals(originale.getNome(), deserializzata.getNome());
        assertEquals(originale.getTipo(), deserializzata.getTipo());
        assertEquals(originale.getInizio(), deserializzata.getInizio());
        assertEquals(originale.getFine(), deserializzata.getFine());
        assertEquals(originale.getSerieId(), deserializzata.getSerieId());
    }
}