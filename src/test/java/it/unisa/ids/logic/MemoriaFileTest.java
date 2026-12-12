/**
 * @file MemoriaFileTest.java
 * @brief Test di unità della classe MemoriaFile.
 */
package it.unisa.ids.logic;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

/**
 * @brief Verifica il salvataggio e il caricamento dell'archivio su file (RF15, NF3)
 */
public class MemoriaFileTest {
    
    /** File usato dal test di salvataggio */
    private static final String FILE_ARCHIVIO = "target/test_archivio.dat";
    
    /** File che non viene mai creato: simula il primo avvio. */
    private static final String FILE_INESISTENTE = "target/test_inesistente.dat";
    
    /** File con contenuto non valido. */
    private static final String FILE_CORROTTO = "target/test_corrotto.dat";
    
    private MemoriaFile memoria;
    
    @BeforeEach
    public void setUp() {
        memoria = new MemoriaFile(FILE_ARCHIVIO);
    }
    
    /** RF15.3: al primo avvio il file non esiste e si parte con un archivio vuoto. */
    @Test
    public void testCaricaSenzaFile() throws IOException {
        MemoriaFile primoAvvio = new MemoriaFile(FILE_INESISTENTE);
        Archivio archivio = primoAvvio.carica();
        assertNotNull(archivio);
        assertTrue(archivio.getElencoAule().getTutteLeAule().isEmpty());
        assertTrue(archivio.getElencoDocenti().getTuttiIDocenti().isEmpty());
    }
    
     /** RF15.1, RF15.2: un archivio salvato si può ricaricare. */
    @Test
    public void testSalvaECarica() throws IOException {
        memoria.salva(new Archivio());
        assertNotNull(memoria.carica());
    }
    
    /** NF3: un file corrotto produce una IOException*/
    @Test
    public void testCaricaFileCorrotto() throws IOException {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(FILE_CORROTTO))) {
            out.writeUTF("questo non e' un archivio");
        }
        MemoriaFile corrotta = new MemoriaFile(FILE_CORROTTO);
        
        boolean eccezioneLanciata = false;
        try{
            corrotta.carica();
        } catch (IOException e) {
            eccezioneLanciata = true;
        }
        assertTrue(eccezioneLanciata);
    }
    
    /** NF3: un file che contiene un oggetto diverso da Archivio produce una IOException. */
    @Test
    public void testCaricaFileConAltroOggetto() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_CORROTTO))) {
            out.writeObject("una stringa al posto dell'archivio");
        }
        MemoriaFile sbagliata = new MemoriaFile(FILE_CORROTTO);
        
        boolean eccezioneLanciata = false;
        try{
            sbagliata.carica();
        } catch (IOException e) {
            eccezioneLanciata = true;
        }
        assertTrue(eccezioneLanciata);
    }
    
    /** RF15.1, RF15.2: aule, docenti e prenotazioni si ritrovano dopo il caricamento. */
    @Test
    public void testSalvaECaricaConDati() throws IOException, EmailNonValidaException {
        Archivio archivio = new Archivio();
        Aula aula = new Aula("A1", "Aula 1", "F3", 1, 100);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione p = new Prenotazione(docente, "Lezione IDS", "Lezione",
            LocalDateTime.of(2099, 3, 1, 9, 0), LocalDateTime.of(2099, 3, 1, 11, 0), aula, null);

        archivio.getElencoAule().inserisciAula(aula);
        archivio.getElencoDocenti().inserisciDocente(docente);
        archivio.getElencoPrenotazioni().inserisciPrenotazione(p, null);

        memoria.salva(archivio);
        Archivio caricato = memoria.carica();

        assertEquals("Aula 1", caricato.getElencoAule().trovaPerCodice("A1").getNome());
        assertEquals("Rossi", caricato.getElencoDocenti().trovaPerEmail("m.rossi@unisa.it").getCognome());
        Prenotazione ricaricata = caricato.getElencoPrenotazioni().getPrenotazioniNonDecorse(null, null).get(0);
        assertTrue(ricaricata.getAula() == caricato.getElencoAule().trovaPerCodice("A1"));
        assertFalse(caricato.getElencoPrenotazioni().inserisciPrenotazione(p, null).isEmpty());
    }
}
