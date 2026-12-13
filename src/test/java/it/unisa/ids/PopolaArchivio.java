/**
 * @file PopolaArchivio.java
 * @brief Crea un archivio di esempio per provare l'interfaccia e per la demo.
 */
package it.unisa.ids;

import it.unisa.ids.logic.Archivio;
import it.unisa.ids.logic.Aula;
import it.unisa.ids.logic.Docente;
import it.unisa.ids.logic.ElencoPrenotazioni;
import it.unisa.ids.logic.EmailNonValidaException;
import it.unisa.ids.logic.MemoriaFile;
import it.unisa.ids.logic.Prenotazione;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * @class PopolaArchivio
 * @brief Programma di utilità che scrive un archivio.dat con dati di esempio.
 *
 * Non fa parte dell'applicazione: si trova tra i sorgenti di test e serve solo
 * a preparare dati realistici per provare le schermate e per la demo.
 * Le date sono calcolate a partire da oggi, così le prenotazioni sono sempre
 * future (non decorse, RF14.1) e modificabili.
 *
 * Uso, dalla radice del repository:
 * @code
 * mvn test-compile
 * java -cp target/classes:target/test-classes it.unisa.ids.PopolaArchivio
 * @endcode
 * (su Windows il separatore del classpath è ";" invece di ":").
 * Il file archivio.dat viene sovrascritto.
 */
public class PopolaArchivio {

    /**
     * @brief Crea l'archivio di esempio e lo salva su file.
     *
     * @param args Percorso del file da scrivere (facoltativo, predefinito "archivio.dat").
     * @throws EmailNonValidaException Se un'email di esempio non è valida (non dovrebbe succedere).
     * @throws IOException Se il file non può essere scritto.
     */
    public static void main(String[] args) throws EmailNonValidaException, IOException {
        String percorso = "archivio.dat";
        if (args.length > 0) {
            percorso = args[0];
        }

        Archivio archivio = new Archivio();

        // Docenti (RF1): tra gli altri due omonimi, per vedere l'ordinamento per email
        Docente rossiM = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente rossiM2 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        Docente verdi = new Docente("g.verdi@unisa.it", "Giuseppe", "Verdi");
        Docente esposito = new Docente("a.esposito@unisa.it", "Anna", "Esposito");
        Docente russo = new Docente("f.russo@unisa.it", "Francesca", "Russo");
        archivio.getElencoDocenti().inserisciDocente(rossiM);
        archivio.getElencoDocenti().inserisciDocente(rossiM2);
        archivio.getElencoDocenti().inserisciDocente(bianchi);
        archivio.getElencoDocenti().inserisciDocente(verdi);
        archivio.getElencoDocenti().inserisciDocente(esposito);
        archivio.getElencoDocenti().inserisciDocente(russo);

        // Aule (RF6): più edifici; F1 e F2 hanno la stessa capienza (ordinamento per codice)
        Aula f1 = new Aula("F1", "Aula F1", "Edificio F", 0, 100);
        Aula f2 = new Aula("F2", "Aula F2", "Edificio F", 0, 100);
        Aula f3 = new Aula("F3", "Aula F3", "Edificio F", 1, 60);
        Aula p4 = new Aula("P4", "Aula P4", "Edificio E", 2, 200);
        Aula lab1 = new Aula("LAB1", "Laboratorio 1", "Edificio E", 1, 30);
        Aula magna = new Aula("MAGNA", "Aula Magna", "Edificio A", 0, 400);
        archivio.getElencoAule().inserisciAula(f1);
        archivio.getElencoAule().inserisciAula(f2);
        archivio.getElencoAule().inserisciAula(f3);
        archivio.getElencoAule().inserisciAula(p4);
        archivio.getElencoAule().inserisciAula(lab1);
        archivio.getElencoAule().inserisciAula(magna);

        ElencoPrenotazioni prenotazioni = archivio.getElencoPrenotazioni();
        LocalDate domani = LocalDate.now().plusDays(1);

        // Prenotazioni singole (RF11)
        inserisci(prenotazioni, new Prenotazione(rossiM, "Ingegneria del Software", "Lezione",
                ora(domani, 9, 0), ora(domani, 11, 0), f1, null), null);
        inserisci(prenotazioni, new Prenotazione(bianchi, "Analisi Matematica I", "Esame",
                ora(domani, 14, 0), ora(domani, 17, 0), magna, null), null);
        inserisci(prenotazioni, new Prenotazione(verdi, "Reti di Calcolatori", "Laboratorio",
                ora(domani.plusDays(1), 11, 0), ora(domani.plusDays(1), 13, 0), lab1, null), null);
        inserisci(prenotazioni, new Prenotazione(esposito, "Seminario di orientamento", "Seminario",
                ora(domani.plusDays(2), 10, 0), ora(domani.plusDays(2), 12, 0), p4, null), null);

        // Serie settimanale di 4 settimane (RF11.1): da modificare o eliminare come serie (RF12, RF17)
        inserisci(prenotazioni, new Prenotazione(russo, "Calcolatori Elettronici", "Lezione",
                ora(domani, 11, 0), ora(domani, 13, 0), f2, null), domani.plusWeeks(3));

        salva(archivio, percorso);

        System.out.println("Archivio di esempio scritto in " + percorso);
        System.out.println("Per provare un conflitto (RF11.2, RF16): prenota F1 il " + domani
                + " dalle 10:00 alle 12:00 con qualsiasi docente;");
        System.out.println("per un conflitto di docente (RF11.4): prenota con Rossi Mario (m.rossi) il "
                + domani + " dalle 10:00 alle 11:00 in un'altra aula.");
    }

    /**
     * @brief Inserisce una prenotazione e segnala eventuali conflitti.
     *
     * @param elenco L'elenco delle prenotazioni.
     * @param p La prenotazione (o la prima occorrenza della serie).
     * @param fineRicorrenza Data di fine della serie, oppure null per una prenotazione singola.
     */
    private static void inserisci(ElencoPrenotazioni elenco, Prenotazione p, LocalDate fineRicorrenza) {
        List<LocalDate> conflitti = elenco.inserisciPrenotazione(p, fineRicorrenza);
        if (!conflitti.isEmpty()) {
            System.out.println("Attenzione: prenotazione non inserita, date in conflitto " + conflitti);
        }
    }

    /**
     * @brief Salva l'archivio sul file indicato.
     *
     * @param archivio L'archivio da salvare.
     * @param percorso Il percorso del file.
     * @throws IOException Se il file non può essere scritto.
     */
    private static void salva(Archivio archivio, String percorso) throws IOException {
        new MemoriaFile(percorso).salva(archivio);
    }

    /**
     * @brief Crea data e ora a partire da un giorno e da ore e minuti.
     *
     * @param giorno Il giorno.
     * @param ore Le ore (0-23).
     * @param minuti I minuti (0-59).
     * @return Il LocalDateTime corrispondente.
     */
    private static LocalDateTime ora(LocalDate giorno, int ore, int minuti) {
        return LocalDateTime.of(giorno, LocalTime.of(ore, minuti));
    }
}
