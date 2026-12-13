/**
 * @file DocenteTest.java
 * @brief Test di unità della classe Docente.
 */
package it.unisa.ids.logic;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di costruttore, setter, controllo dell'email, equals e ordinamento 
 *          della classe docente. (Rf1, RF2, RF4.1, RF5.2)
 * 
 */

public class DocenteTest {

    private Docente prova;

    @BeforeEach
    public void setUp() throws EmailNonValidaException{
        prova = new Docente("p.prova4@unisa.it", "Pasquale", "Prova");
    }

    /**
     * RF1.1: Il costruttore memorizza correttamente email, nome e cognome.
     */
    @Test
    public void testCostruttore(){
        assertEquals("Pasquale", prova.getNome());
        assertEquals("Prova", prova.getCognome());
        assertEquals("p.prova4@unisa.it", prova.getEmail());
    }

    /**
     * RF1.2: un'email che non termina con @unisa.it non è accettata dal costruttore.
     */
    @Test
    public void testCostruttoreEmailNonValida(){
        boolean eccezione = false;
        try{
            new Docente("p.prova2@studenti.unisa.it", "Paolo", "Prova");
        }catch(EmailNonValidaException e) {
            eccezione = true;
        }
        assertTrue(eccezione);
    }

    /**
     * RF2: nome e cognome si possono modificare.
     */
    @Test
    public void testSetNomeCognome(){
        prova.setNome("Pippo");
        prova.setCognome("Provola");
        assertEquals("Pippo", prova.getNome());
        assertEquals("Provola", prova.getCognome());
    }

    /**
     * RF2.3: La mail si puo modificare solo con un'altra mail @unisa.it
     */
    @Test 
    public void testSetEmailNonValida(){
        boolean eccezione = false;
        try{
            prova.setEmail("prova@gmail.com");
            prova.setEmail("prova@unisa.com");
        }catch(EmailNonValidaException a){
            eccezione = true;
        }
        assertTrue(eccezione);
        assertEquals("p.prova4@unisa.it", prova.getEmail());
    }

    /**
     * RF1.3: Due docenti con la stessa mail sono lo stesso docente anche con nome diverso
     */
    @Test
    public void testStessaMail() throws EmailNonValidaException {
        Docente secondo = new Docente("p.prova4@unisa.it", "Pippo", "Provola");
        assertEquals(prova, secondo);
        assertEquals(prova.hashCode(), secondo.hashCode());
    }

    /**
     * Docenti con la mial diversa sono diversi; null e altri tipi non sono uguali
     */
    @Test
    public void testMailDiversa() throws EmailNonValidaException{
        assertNotEquals(prova, new Docente("a.pr@unisa.it", "Pippo", "Provola"));
        assertNotEquals(prova, null);
        assertNotEquals(prova, "p.prova4@unisa.it");;
    }

    /**
     * RF4.1, RF5.2: Ordine alfabetico per cognomi
     */
    @Test
    public void testOrdineCognome() throws EmailNonValidaException{
        Docente app = new Docente("p.rocco@unisa.it", "Antonio", "Rocco");
        assertTrue(app.compareTo(prova) > 0);//app (cognome: rocco) viene dopo di prova (cognome: prova)
        assertTrue(prova.compareTo(app) < 0);//prova (cognome: prova) viene prima di app (cognome: rocco)
    }

    /**
     * RF4.1, RF5.2: Testa il secondo criterio di ordinamento, il nome
     */
    @Test
    public void testOrdineNome() throws EmailNonValidaException{
        Docente app = new Docente("p.rocco@unisa.it", "Antonio", "Apollo");
        assertTrue(app.compareTo(prova) < 0);// app (Nome: Antonio) viene prima di prova (Nome: Pasquale)
        assertTrue(prova.compareTo(app) > 0);// prova (Nome: Pasquale) viene dopo di app (Nome: Antonio)
    }

    /**
     * RF1.2: l'email in maiuscolo è accettata e salvata in minuscolo,
     * sia nel costruttore sia in setEmail.
     */
    @Test
    public void testEmailMaiuscola() throws EmailNonValidaException {
        Docente app = new Docente("M.Bianchi@UNISA.IT", "Mario", "Bianchi");
        assertEquals("m.bianchi@unisa.it", app.getEmail());
        app.setEmail("  Mario.Bianchi@Unisa.It ");
        assertEquals("mario.bianchi@unisa.it", app.getEmail());
    }

    /**
     * RF4.1, RF5.2: docenti omonimi, decide l'email (coerente con equals).
     */
    @Test
    public void testOrdineSpareggioEmail() throws EmailNonValidaException {
        Docente rossi1 = new Docente("a.rossi@unisa.it", "Mario", "Rossi");
        Docente rossi2 = new Docente("b.rossi@unisa.it", "Mario", "Rossi");
        assertTrue(rossi1.compareTo(rossi2) < 0);
        assertTrue(rossi2.compareTo(rossi1) > 0);
        assertEquals(0, rossi1.compareTo(new Docente("a.rossi@unisa.it", "Mario", "Rossi")));
    }

    /**
     * Nome e cognome vengono salvati con l'iniziale maiuscola,
     * sia nel costruttore sia nei setter.
     */
    @Test
    public void testInizialeMaiuscola() throws EmailNonValidaException {
        Docente app = new Docente("g.verdi@unisa.it", "giuseppe", " verdi ");
        assertEquals("Giuseppe", app.getNome());
        assertEquals("Verdi", app.getCognome());
        app.setNome("anna maria");
        app.setCognome("de luca");
        assertEquals("Anna maria", app.getNome());
        assertEquals("De luca", app.getCognome());
    }

    /**
     * RF1.2: email malformate vengono rifiutate anche se terminano con @unisa.it.
     */
    @Test
    public void testEmailMalformata() {
        String[] sbagliate = {"@unisa.it", "mario rossi@unisa.it", "a@b@unisa.it", "m.rossi@unisa.it.com"};
        for (String email : sbagliate) {
            boolean eccezioneLanciata = false;
            try {
                new Docente(email, "Mario", "Rossi");
            } catch (EmailNonValidaException e) {
                eccezioneLanciata = true;
            }
            assertTrue(eccezioneLanciata);
        }
    }
}
