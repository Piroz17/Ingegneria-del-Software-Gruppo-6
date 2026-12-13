/**
 * @file ElencoPrenotazioniTest.java
 * @brief Suite di test JUnit 5 per la classe ElencoPrenotazioni.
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoPrenotazioniTest {

    private ElencoPrenotazioni elenco;
    private Docente docente1;
    private Docente docente2;
    private Aula aula1;
    private Aula aula2;
    private LocalDateTime baseFuturaInizio;
    private LocalDateTime baseFuturaFine;

    @BeforeEach
    void setUp() throws EmailNonValidaException {
        elenco = new ElencoPrenotazioni();
        docente1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("l.bianchi@unisa.it", "Luigi", "Bianchi");
        aula1 = new Aula("A1", "Aula 1", "F", 0, 100);
        aula2 = new Aula("A2", "Aula 2", "F3", 1, 50);
        baseFuturaInizio = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0).withSecond(0).withNano(0);
        baseFuturaFine = baseFuturaInizio.plusHours(2);
    }

    /**
     * @brief Verifica RF14 e RF15.3: inizializzazione di un elenco prenotazioni vuoto.
     */
    @Test
    void testCostruttoreVuoto() {
        assertTrue(elenco.getPrenotazioniNonDecorse(null, null).isEmpty());
    }

    /**
     * @brief Verifica RF11.1 e RF11.2: inserimento di una prenotazione singola
     *        e di una seconda prenotazione consecutiva senza rilevamento di conflitti.
     */
    @Test
    void testInserisciPrenotazioneSingolaEConsecutiveRF11_1_RF11_2() {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        List<LocalDate> conflitti1 = elenco.inserisciPrenotazione(p1, null);
        assertTrue(conflitti1.isEmpty());

        Prenotazione pConsecutiva = new Prenotazione(docente1, "SO", "Lezione", baseFuturaFine, baseFuturaFine.plusHours(2), aula1, null);
        List<LocalDate> conflitti2 = elenco.inserisciPrenotazione(pConsecutiva, null);
        assertTrue(conflitti2.isEmpty());

        assertEquals(2, elenco.getPrenotazioniNonDecorse(null, null).size());
    }

    /**
     * @brief Verifica RF11.2: rifiuto dell'inserimento in caso di sovrapposizione
     *        sulla stessa aula e restituzione della data in conflitto.
     */
    @Test
    void testInserisciPrenotazioneConflittoAulaRF11_2() {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        Prenotazione p2 = new Prenotazione(docente2, "SO", "Lezione", baseFuturaInizio.plusHours(1), baseFuturaFine.plusHours(1), aula1, null);

        elenco.inserisciPrenotazione(p1, null);
        List<LocalDate> conflitti = elenco.inserisciPrenotazione(p2, null);

        assertEquals(1, conflitti.size());
        assertEquals(baseFuturaInizio.toLocalDate(), conflitti.get(0));
        assertEquals(1, elenco.getPrenotazioniNonDecorse(null, null).size());
    }

    /**
     * @brief Verifica RF11.4: rifiuto dell'inserimento quando il docente ha già
     *        una prenotazione sovrapposta in un'altra aula.
     */
    @Test
    void testInserisciPrenotazioneConflittoDocenteRF11_4() {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "SO", "Lezione", baseFuturaInizio.plusHours(1), baseFuturaFine.plusHours(1), aula2, null);

        elenco.inserisciPrenotazione(p1, null);
        List<LocalDate> conflitti = elenco.inserisciPrenotazione(p2, null);

        assertEquals(1, conflitti.size());
        assertEquals(baseFuturaInizio.toLocalDate(), conflitti.get(0));
        assertEquals(1, elenco.getPrenotazioniNonDecorse(null, null).size());
        assertFalse(elenco.isAulaOccupata(aula2, baseFuturaInizio, baseFuturaFine));
    }

    /**
     * @brief Verifica RF11.1 e RF14.2: inserimento di una serie ricorrente settimanale
     *        fino alla data di termine inclusa, con lo stesso serieId e occorrenze distinte.
     */
    @Test
    void testInserisciSerieRicorrenteInclusivaRF11_1_RF14_2() {
        Prenotazione p = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        LocalDate fineRicorrenza = baseFuturaInizio.toLocalDate().plusWeeks(2);

        List<LocalDate> conflitti = elenco.inserisciPrenotazione(p, fineRicorrenza);
        List<Prenotazione> inserite = elenco.getPrenotazioniNonDecorse(null, null);

        assertTrue(conflitti.isEmpty());
        assertEquals(3, inserite.size());
        assertTrue(inserite.get(0).isRicorrente());
        assertEquals(inserite.get(0).getSerieId(), inserite.get(1).getSerieId());
        assertEquals(inserite.get(1).getSerieId(), inserite.get(2).getSerieId());
        assertEquals(baseFuturaInizio.toLocalDate(), inserite.get(0).getInizio().toLocalDate());
        assertEquals(baseFuturaInizio.toLocalDate().plusWeeks(1), inserite.get(1).getInizio().toLocalDate());
        assertEquals(baseFuturaInizio.toLocalDate().plusWeeks(2), inserite.get(2).getInizio().toLocalDate());
    }

    /**
     * @brief Verifica RF11.1 e RF11.5: inserimento di una serie ricorrente la cui
     *        data di termine coincide con la data della prima prenotazione.
     */
    @Test
    void testInserisciSerieRicorrenteConDataTermineUgualeAInizio() {
        Prenotazione p = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        LocalDate fineRicorrenza = baseFuturaInizio.toLocalDate();

        List<LocalDate> conflitti = elenco.inserisciPrenotazione(p, fineRicorrenza);
        List<Prenotazione> inserite = elenco.getPrenotazioniNonDecorse(null, null);

        assertTrue(conflitti.isEmpty());
        assertEquals(1, inserite.size());
        assertTrue(inserite.get(0).isRicorrente());
    }

    /**
     * @brief Verifica RF11.3 e RF11.4: atomicità dell'inserimento di una serie ricorrente;
     *        in presenza di conflitti di aula o docente su una o più occorrenze, nessuna
     *        prenotazione della serie viene salvata e vengono restituite tutte le date in conflitto.
     */
    @Test
    void testInserisciSerieRicorrenteConflittiMultipliAtomicitaRF11_3_RF11_4() {
        LocalDateTime secondaSettimana = baseFuturaInizio.plusWeeks(1);
        LocalDateTime terzaSettimana = baseFuturaInizio.plusWeeks(2);

        Prenotazione conflittoAula = new Prenotazione(docente2, "Esame", "Esame", secondaSettimana, secondaSettimana.plusHours(2), aula1, null);
        Prenotazione conflittoDocente = new Prenotazione(docente1, "Seminario", "Seminario", terzaSettimana, terzaSettimana.plusHours(2), aula2, null);
        elenco.inserisciPrenotazione(conflittoAula, null);
        elenco.inserisciPrenotazione(conflittoDocente, null);

        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        List<LocalDate> conflitti = elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(3));

        assertEquals(2, conflitti.size());
        assertTrue(conflitti.contains(secondaSettimana.toLocalDate()));
        assertTrue(conflitti.contains(terzaSettimana.toLocalDate()));
        assertEquals(2, elenco.getPrenotazioniNonDecorse(null, null).size());
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio.plusWeeks(3), baseFuturaFine.plusWeeks(3)));
    }

    /**
     * @brief Verifica RF17.3: modifica dell'orario di una prenotazione singola
     *        in sovrapposizione parziale con la propria fascia oraria precedente.
     */
    @Test
    void testModificaPrenotazioneSingolaSovrappostaASeStessaRF17_3() {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(p1, null);

        LocalDateTime nuovoInizio = baseFuturaInizio.plusHours(1);
        LocalDateTime nuovaFine = baseFuturaFine.plusHours(1);
        Prenotazione aggiornata = new Prenotazione(docente1, "IDS", "Lezione", nuovoInizio, nuovaFine, aula1, null);

        List<LocalDate> conflitti = elenco.modificaPrenotazione(p1.getCodice(), aggiornata, false);
        List<Prenotazione> presenti = elenco.getPrenotazioniNonDecorse(null, null);

        assertTrue(conflitti.isEmpty());
        assertEquals(1, presenti.size());
        assertEquals(nuovoInizio, presenti.get(0).getInizio());
        assertEquals(nuovaFine, presenti.get(0).getFine());
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaInizio.plusHours(1)));
    }

    /**
     * @brief Verifica RF17.2: rifiuto della modifica e conservazione dei dati precedenti
     *        se la nuova aula o il docente risultano già impegnati nella stessa fascia oraria.
     */
    @Test
    void testModificaPrenotazioneConflittoAulaEDocenteRF17_2() {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        Prenotazione p2 = new Prenotazione(docente2, "SO", "Lezione", baseFuturaInizio, baseFuturaFine, aula2, null);
        elenco.inserisciPrenotazione(p1, null);
        elenco.inserisciPrenotazione(p2, null);

        Prenotazione conflittoAula = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula2, null);
        List<LocalDate> resAula = elenco.modificaPrenotazione(p1.getCodice(), conflittoAula, false);
        assertEquals(1, resAula.size());
        assertEquals(baseFuturaInizio.toLocalDate(), resAula.get(0));
        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));

        LocalDateTime altroOrario = baseFuturaInizio.plusHours(4);
        Prenotazione p3 = new Prenotazione(docente1, "Reti", "Lezione", altroOrario, altroOrario.plusHours(2), aula2, null);
        elenco.inserisciPrenotazione(p3, null);

        Prenotazione conflittoDocente = new Prenotazione(docente1, "IDS", "Lezione", altroOrario, altroOrario.plusHours(2), aula1, null);
        List<LocalDate> resDocente = elenco.modificaPrenotazione(p1.getCodice(), conflittoDocente, false);
        assertEquals(1, resDocente.size());
        assertEquals(altroOrario.toLocalDate(), resDocente.get(0));
    }

    /**
     * @brief Verifica RF17.4: modifica della sola occorrenza selezionata all'interno
     *        di una serie ricorrente (modificaSerieFutura = false).
     */
    @Test
    void testModificaSerieFuturaSoloSingolaRF17_4() {
        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(2));

        List<Prenotazione> inserite = elenco.getPrenotazioniNonDecorse(null, null);
        Prenotazione seconda = inserite.get(1);
        Prenotazione aggiornata = new Prenotazione(docente1, "IDS", "Lezione", seconda.getInizio().plusHours(2), seconda.getFine().plusHours(2), aula2, null);

        List<LocalDate> conflitti = elenco.modificaPrenotazione(seconda.getCodice(), aggiornata, false);
        List<Prenotazione> dopoModifica = elenco.getPrenotazioniNonDecorse(null, null);

        assertTrue(conflitti.isEmpty());
        assertEquals(3, dopoModifica.size());
        assertEquals(aula1, dopoModifica.get(0).getAula());
        assertEquals(aula2, dopoModifica.get(1).getAula());
        assertEquals(aula1, dopoModifica.get(2).getAula());
    }

    /**
     * @brief Verifica RF17.4: estensione della modifica di aula e orario all'occorrenza
     *        selezionata e a tutte quelle future della serie mantenendo le rispettive date,
     *        senza alterare le occorrenze precedenti.
     */
    @Test
    void testModificaSerieFuturaTutteLeFutureMantenendoPassateRF17_4() {
        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(3));

        List<Prenotazione> inserite = elenco.getPrenotazioniNonDecorse(null, null);
        Prenotazione seconda = inserite.get(1);
        LocalDateTime nuovoInizio = seconda.getInizio().withHour(15).withMinute(0);
        LocalDateTime nuovaFine = seconda.getFine().withHour(17).withMinute(0);
        Prenotazione aggiornata = new Prenotazione(docente1, "IDS", "Lezione", nuovoInizio, nuovaFine, aula2, null);

        List<LocalDate> conflitti = elenco.modificaPrenotazione(seconda.getCodice(), aggiornata, true);
        List<Prenotazione> dopoModifica = elenco.getPrenotazioniNonDecorse(null, null);

        assertTrue(conflitti.isEmpty());
        assertEquals(4, dopoModifica.size());

        assertEquals(aula1, dopoModifica.get(0).getAula());
        assertEquals(10, dopoModifica.get(0).getInizio().getHour());

        for (int i = 1; i < 4; i++) {
            assertEquals(aula2, dopoModifica.get(i).getAula());
            assertEquals(15, dopoModifica.get(i).getInizio().getHour());
            assertEquals(17, dopoModifica.get(i).getFine().getHour());
            assertEquals(inserite.get(i).getInizio().toLocalDate(), dopoModifica.get(i).getInizio().toLocalDate());
        }
    }

    /**
     * @brief Verifica RF17.2 e RF17.4: atomicità della modifica su serie futura;
     *        se una delle occorrenze future genera un conflitto, l'intera serie resta invariata.
     */
    @Test
    void testModificaSerieFuturaConConflittoAtomicitaRF17_2_RF17_4() {
        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(2));

        LocalDateTime terzaSettimana = baseFuturaInizio.plusWeeks(2).withHour(15).withMinute(0);
        Prenotazione blocco = new Prenotazione(docente2, "SO", "Lezione", terzaSettimana, terzaSettimana.plusHours(2), aula2, null);
        elenco.inserisciPrenotazione(blocco, null);

        List<Prenotazione> serie = elenco.getPrenotazioniNonDecorse(aula1, docente1);
        Prenotazione prima = serie.get(0);
        Prenotazione aggiornata = new Prenotazione(docente1, "IDS", "Lezione", prima.getInizio().withHour(15), prima.getFine().withHour(17), aula2, null);

        List<LocalDate> conflitti = elenco.modificaPrenotazione(prima.getCodice(), aggiornata, true);

        assertEquals(1, conflitti.size());
        assertEquals(terzaSettimana.toLocalDate(), conflitti.get(0));
        assertEquals(3, elenco.getPrenotazioniNonDecorse(aula1, docente1).size());
        assertFalse(elenco.isAulaOccupata(aula2, prima.getInizio().withHour(15), prima.getFine().withHour(17)));
    }

    /**
     * @brief Verifica RF17.2 e RF17.4: rifiuto della modifica su serie futura quando lo spostamento
     *        della prima occorrenza su una nuova data la porta a sovrapporsi con un'occorrenza
     *        successiva della stessa serie (conflitto interno tra le occorrenze modificate).
     */
    @Test
    void testModificaSerieFuturaConSovrapposizioneInternaRF17_2_RF17_4() {
        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(2));

        List<Prenotazione> serie = elenco.getPrenotazioniNonDecorse(aula1, docente1);
        Prenotazione prima = serie.get(0);
        Prenotazione seconda = serie.get(1);

        Prenotazione aggiornata = new Prenotazione(
                docente1,
                "IDS",
                "Lezione",
                seconda.getInizio(),
                seconda.getFine(),
                aula1,
                null
        );

        List<LocalDate> conflitti = elenco.modificaPrenotazione(prima.getCodice(), aggiornata, true);

        assertEquals(1, conflitti.size());
        assertEquals(seconda.getInizio().toLocalDate(), conflitti.get(0));

        List<Prenotazione> dopoTentativo = elenco.getPrenotazioniNonDecorse(aula1, docente1);
        assertEquals(3, dopoTentativo.size());
        assertEquals(baseFuturaInizio, dopoTentativo.get(0).getInizio());
        assertEquals(baseFuturaInizio.plusWeeks(1), dopoTentativo.get(1).getInizio());
        assertEquals(baseFuturaInizio.plusWeeks(2), dopoTentativo.get(2).getInizio());
    }

    /**
     * @brief Verifica RF12: tentativo di eliminazione di una prenotazione inesistente
     *        restituisce false lasciando l'elenco invariato.
     */
    @Test
    void testEliminaPrenotazioneInesistenteRF12() {
        assertFalse(elenco.eliminaPrenotazione("CODICE-INESISTENTE", false));
        assertFalse(elenco.eliminaPrenotazione("CODICE-INESISTENTE", true));
    }

    /**
     * @brief Verifica RF12.1: eliminazione di una prenotazione singola e immediata
     *        disponibilità della fascia oraria liberata.
     */
    @Test
    void testEliminaPrenotazioneSingolaELiberaFasciaRF12_1() {
        Prenotazione p = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(p, null);

        assertTrue(elenco.eliminaPrenotazione(p.getCodice(), false));
        assertFalse(elenco.eliminaPrenotazione(p.getCodice(), false));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));

        Prenotazione nuova = new Prenotazione(docente2, "SO", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        assertTrue(elenco.inserisciPrenotazione(nuova, null).isEmpty());
    }

    /**
     * @brief Verifica RF12.1 e RF12.2: eliminazione della singola occorrenza oppure
     *        dell'occorrenza selezionata e di tutte quelle future della serie.
     */
    @Test
    void testEliminaPrenotazioneSerieSingolaEFutureRF12_1_RF12_2() {
        Prenotazione pSerie = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(pSerie, baseFuturaInizio.toLocalDate().plusWeeks(3));

        List<Prenotazione> inserite = elenco.getPrenotazioniNonDecorse(null, null);
        assertEquals(4, inserite.size());

        assertTrue(elenco.eliminaPrenotazione(inserite.get(1).getCodice(), false));
        assertEquals(3, elenco.getPrenotazioniNonDecorse(null, null).size());
        assertFalse(elenco.isAulaOccupata(aula1, inserite.get(1).getInizio(), inserite.get(1).getFine()));

        assertTrue(elenco.eliminaPrenotazione(inserite.get(2).getCodice(), true));
        List<Prenotazione> rimaste = elenco.getPrenotazioniNonDecorse(null, null);
        assertEquals(1, rimaste.size());
        assertEquals(inserite.get(0).getCodice(), rimaste.get(0).getCodice());
    }

    /**
     * @brief Verifica RF14.1 e RF14.3: esclusione delle prenotazioni già decorse,
     *        ordinamento cronologico crescente per data e ora di inizio e applicazione
     *        singola o combinata dei filtri facoltativi per aula e docente.
     */
    @Test
    void testGetPrenotazioniNonDecorseFiltriEOrdinamentoRF14_1_RF14_3() {
        LocalDateTime passataInizio = LocalDateTime.now().minusDays(2);
        LocalDateTime passataFine = passataInizio.plusHours(2);
        LocalDateTime futura1 = baseFuturaInizio.plusDays(5).withHour(9);
        LocalDateTime futura2 = baseFuturaInizio.plusDays(1).withHour(14);
        LocalDateTime futura3 = baseFuturaInizio.plusDays(1).withHour(9);
        LocalDateTime futura4 = baseFuturaInizio.plusDays(3).withHour(11);

        Prenotazione pPassata = new Prenotazione(docente1, "Passata", "Lezione", passataInizio, passataFine, aula1, null);
        Prenotazione pFutura1 = new Prenotazione(docente1, "F1", "Lezione", futura1, futura1.plusHours(2), aula1, null);
        Prenotazione pFutura2 = new Prenotazione(docente2, "F2", "Lezione", futura2, futura2.plusHours(2), aula2, null);
        Prenotazione pFutura3 = new Prenotazione(docente1, "F3", "Lezione", futura3, futura3.plusHours(2), aula2, null);
        Prenotazione pFutura4 = new Prenotazione(docente1, "F4", "Lezione", futura4, futura4.plusHours(2), aula2, null);

        elenco.inserisciPrenotazione(pPassata, null);
        elenco.inserisciPrenotazione(pFutura1, null);
        elenco.inserisciPrenotazione(pFutura2, null);
        elenco.inserisciPrenotazione(pFutura3, null);
        elenco.inserisciPrenotazione(pFutura4, null);

        List<Prenotazione> tutte = elenco.getPrenotazioniNonDecorse(null, null);
        assertEquals(4, tutte.size());
        assertEquals(pFutura3, tutte.get(0));
        assertEquals(pFutura2, tutte.get(1));
        assertEquals(pFutura4, tutte.get(2));
        assertEquals(pFutura1, tutte.get(3));

        List<Prenotazione> perAula = elenco.getPrenotazioniNonDecorse(aula2, null);
        assertEquals(3, perAula.size());
        assertEquals(pFutura3, perAula.get(0));
        assertEquals(pFutura2, perAula.get(1));
        assertEquals(pFutura4, perAula.get(2));

        List<Prenotazione> perDocente = elenco.getPrenotazioniNonDecorse(null, docente1);
        assertEquals(3, perDocente.size());
        assertEquals(pFutura3, perDocente.get(0));
        assertEquals(pFutura4, perDocente.get(1));
        assertEquals(pFutura1, perDocente.get(2));

        List<Prenotazione> entrambi = elenco.getPrenotazioniNonDecorse(aula2, docente1);
        assertEquals(2, entrambi.size());
        assertEquals(pFutura3, entrambi.get(0));
        assertEquals(pFutura4, entrambi.get(1));

        List<Prenotazione> nessunRisultato = elenco.getPrenotazioniNonDecorse(aula1, docente2);
        assertTrue(nessunRisultato.isEmpty());
    }

    /**
     * @brief Verifica RF13.1: controllo dell'occupazione dell'aula su sovrapposizioni
     *        totali, parziali, interne, esterne e non occupazione su fasce consecutive.
     */
    @Test
    void testIsAulaOccupataRF13_1() {
        Prenotazione p = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(p, null);

        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));
        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaInizio.minusHours(1), baseFuturaInizio.plusMinutes(30)));
        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaFine.minusMinutes(30), baseFuturaFine.plusHours(1)));
        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaInizio.plusMinutes(15), baseFuturaFine.minusMinutes(15)));
        assertTrue(elenco.isAulaOccupata(aula1, baseFuturaInizio.minusHours(1), baseFuturaFine.plusHours(1)));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaFine, baseFuturaFine.plusHours(2)));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio.minusHours(2), baseFuturaInizio));
        assertFalse(elenco.isAulaOccupata(aula2, baseFuturaInizio, baseFuturaFine));
    }

    /**
     * @brief Verifica RF3.2: rimozione a cascata di tutte le prenotazioni passate
     *        e future riferite a un docente eliminato dal sistema.
     */
    @Test
    void testEliminaPrenotazioniDocenteRF3_2() {
        LocalDateTime passata = LocalDateTime.now().minusDays(3);
        Prenotazione p1 = new Prenotazione(docente1, "Passata", "Lezione", passata, passata.plusHours(2), aula1, null);
        Prenotazione p2 = new Prenotazione(docente1, "Futura1", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        Prenotazione p3 = new Prenotazione(docente2, "Futura2", "Lezione", baseFuturaInizio, baseFuturaFine, aula2, null);

        elenco.inserisciPrenotazione(p1, null);
        elenco.inserisciPrenotazione(p2, null);
        elenco.inserisciPrenotazione(p3, null);

        elenco.eliminaPrenotazioniDocente(docente1);

        assertFalse(elenco.isAulaOccupata(aula1, passata, passata.plusHours(2)));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));
        assertTrue(elenco.isAulaOccupata(aula2, baseFuturaInizio, baseFuturaFine));
        assertEquals(1, elenco.getPrenotazioniNonDecorse(null, null).size());
    }

    /**
     * @brief Verifica RF8.2: rimozione a cascata di tutte le prenotazioni passate
     *        e future associate a un'aula eliminata dal sistema.
     */
    @Test
    void testEliminaPrenotazioniAulaRF8_2() {
        LocalDateTime passata = LocalDateTime.now().minusDays(3);
        Prenotazione p1 = new Prenotazione(docente1, "Passata", "Lezione", passata, passata.plusHours(2), aula1, null);
        Prenotazione p2 = new Prenotazione(docente2, "Futura1", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        Prenotazione p3 = new Prenotazione(docente1, "Futura2", "Lezione", baseFuturaInizio, baseFuturaFine, aula2, null);

        elenco.inserisciPrenotazione(p1, null);
        elenco.inserisciPrenotazione(p2, null);
        elenco.inserisciPrenotazione(p3, null);

        elenco.eliminaPrenotazioniAula(aula1);

        assertFalse(elenco.isAulaOccupata(aula1, passata, passata.plusHours(2)));
        assertFalse(elenco.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));
        assertTrue(elenco.isAulaOccupata(aula2, baseFuturaInizio, baseFuturaFine));
        assertEquals(1, elenco.getPrenotazioniNonDecorse(null, null).size());
    }

    /**
     * @brief Verifica RF15 e NF1: persistenza tramite serializzazione e deserializzazione
     *        dell'intero contenitore ElencoPrenotazioni.
     */
    @Test
    void testSerializzazioneArchivioRF15() throws Exception {
        Prenotazione p1 = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        elenco.inserisciPrenotazione(p1, baseFuturaInizio.toLocalDate().plusWeeks(1));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(elenco);
        }

        ElencoPrenotazioni caricato;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            caricato = (ElencoPrenotazioni) ois.readObject();
        }

        List<Prenotazione> salvate = caricato.getPrenotazioniNonDecorse(null, null);
        assertEquals(2, salvate.size());
        assertTrue(caricato.isAulaOccupata(aula1, baseFuturaInizio, baseFuturaFine));
        assertTrue(caricato.isAulaOccupata(aula1, baseFuturaInizio.plusWeeks(1), baseFuturaFine.plusWeeks(1)));
    }
     /**
     * @brief Verifica RF17: modificare una prenotazione inesistente lancia
     *        IllegalArgumentException e lascia l'elenco invariato.
     */
    @Test
    void testModificaPrenotazioneInesistenteRF17() {
        Prenotazione aggiornata = new Prenotazione(docente1, "IDS", "Lezione", baseFuturaInizio, baseFuturaFine, aula1, null);
        boolean lanciata = false;

        try {
            elenco.modificaPrenotazione("codice-inesistente", aggiornata, false);
        } catch (IllegalArgumentException e) {
            lanciata = true;
        }

        assertTrue(lanciata);
        assertTrue(elenco.getPrenotazioniNonDecorse(null, null).isEmpty());
    }
}