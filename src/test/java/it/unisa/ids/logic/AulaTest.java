/**
* @file AulaTest.java
* @brief Test di unità della classe Aula.
*/

package it.unisa.ids.logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


/**
 * @brief Verifica costruttore, set, equals, ordinamento della classe @ref Aula.java (RF6, RF7, RF9.3)
 */

public class AulaTest {

    private Aula prova;

    @BeforeEach
    public void setUp(){
        prova = new Aula("P1","Aula A","E",1,100);
    }

    /**RF6 il costruttore memorizza i dati dell'aula.*/
    @Test
    public void testCostruttore(){
        assertEquals("P1", prova.getCodice());
        assertEquals("Aula A", prova.getNome());
        assertEquals("E", prova.getEdificio());
        assertEquals(1, prova.getPiano());
        assertEquals(100, prova.getCapienza());
    }

    /**RF7.1 Si possono modificare solo nome e capienza*/
    @Test
    public void testSetter(){
        prova.setNome("Aula A");
        prova.setCapienza(50);
        assertEquals("Aula A", prova.getNome());
        assertEquals(50, prova.getCapienza());
    }

    /**Si controlla che vengano elaborati due hash code uguali se le alue hanno lo stesso codice*/
    @Test
    public void testEqualStessoCodice(){
        Aula stessa = new Aula("P1", "Altro nome", "F", 2, 30);
        assertEquals(prova, stessa);
        assertEquals(prova.hashCode(), stessa.hashCode());
    }

    /** Aule con codice diverso sono diverse; null e altri tipi non sono uguali. */
    @Test
    public void testEqualsDiversa() {
        assertNotEquals(prova, new Aula("P4", "Aula P3", "E", 1, 100));
        assertNotEquals(prova, null);
        assertNotEquals(prova, "P3");
    }

     /** RF9.3: edifici diversi, l'ordine è alfabetico per edificio. */
    @Test
    public void testCompareToEdificio() {
        Aula inA = new Aula("A1", "A1", "A", 0, 500);
        assertTrue(inA.compareTo(prova) < 0);   // "A" viene prima di "E"
        assertTrue(prova.compareTo(inA) > 0);
    }

      /** RF9.3: stesso edificio, l'ordine è per capienza crescente. */
    @Test
    public void testCompareToCapienza() {
        Aula piccola = new Aula("P1", "P1", "E", 0, 30);
        assertTrue(piccola.compareTo(prova) < 0);
    }

    /** RF9.3: ordinando una lista si ottiene edificio, poi capienza. */
    @Test
    public void testOrdinamentoLista() {
        Aula a1 = new Aula("A1", "A1", "A", 0, 200);
        Aula a2 = new Aula("A2", "A2", "A", 0, 50);
        List<Aula> lista = new ArrayList<>(List.of(prova, a1, a2));
        Collections.sort(lista);
        assertEquals(List.of(a2, a1, prova), lista);
    }
}
