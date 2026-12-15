# Sistema di Prenotazione Aule - Gruppo 06

Applicazione desktop JavaFX per gestire docenti, aule e prenotazioni
di un dipartimento universitario (Ingegneria del Software, 2026/27).

## Gruppo
- Vincenzo Pirozzi
- Armando Purgante
- Simone Porzio
- Francesco Marrazzo

## Documenti di progetto
- [Requisiti/Requisiti v1.3.pdf](Requisiti/Requisiti%20v1.3.pdf) – specifica dei requisiti (versione 1.3.0)
- [design/Design v1.3.pdf](design/Design%20v1.3.pdf) – documento di design (versione 1.3.0)
- [docs/html/index.html](docs/html/index.html) – documentazione del codice generata con Doxygen

## Funzionalità principali
- Gestione di docenti e aule: inserimento, modifica, rimozione, ricerca ed elenco ordinato.
- Prenotazioni singole e ricorrenti (settimanali), con controllo dei conflitti di aula e di docente.
- In caso di conflitto, proposta di aule alternative libere nella stessa fascia oraria, con capienza almeno pari a quella dell'aula scelta (RF16).
- Ricerca delle aule libere in una data e fascia oraria, con capienza minima.
- Modifica e annullamento di una prenotazione singola o di una serie ricorrente dalla data scelta in poi.
- Salvataggio automatico dell'archivio dopo ogni operazione confermata.

## Ipotesi di progetto
Regole scelte dal gruppo, descritte nei requisiti:
- l'email del docente deve avere la forma `nome@unisa.it` e viene salvata in minuscolo;
- nome e cognome del docente vengono salvati con l'iniziale maiuscola;
- una prenotazione non può iniziare nel passato;
- una serie ricorrente è "tutto o niente": se anche una sola data è in conflitto, la serie non viene registrata e vengono mostrate le date in conflitto;
- al primo avvio, o se `archivio.dat` non è leggibile, l'applicazione parte con un archivio vuoto (NF3).

## Requisiti
- Java 17 o superiore
- Maven 3.8 o superiore
- Doxygen 1.18.0 (solo per rigenerare la documentazione)

## Comandi
Dalla cartella principale del repository:

| Comando | Cosa fa |
|---|---|
| `mvn compile` | Compila il progetto |
| `mvn test` | Esegue i test JUnit |
| `mvn -Dtest=AulaTest test` | Esegue una sola classe di test |
| `mvn javafx:run` | Avvia l'applicazione |
| `doxygen Doxyfile` | Rigenera la documentazione in `docs/html` |

L'archivio viene salvato nel file `archivio.dat`, nella cartella da cui si avvia l'app.

## Dati di esempio
Per provare l'interfaccia con docenti, aule e prenotazioni già inseriti
(le date partono dal giorno successivo, quindi le prenotazioni sono sempre future):

```bash
mvn test-compile
java -cp target/classes:target/test-classes it.unisa.ids.PopolaArchivio
mvn javafx:run
```

Su Windows il separatore del classpath è `;`:

```bash
java -cp "target/classes;target/test-classes" it.unisa.ids.PopolaArchivio
```

Il programma sovrascrive `archivio.dat` e alla fine indica due prenotazioni
da provare per vedere un conflitto di aula (con aule alternative) e un conflitto di docente.

## Test
100 test JUnit 5 sulle classi del package `logic`:

| Classe di test | Test |
|---|---|
| `AulaTest` | 8 |
| `DocenteTest` | 12 |
| `PrenotazioneTest` | 12 |
| `ElencoDocentiTest` | 16 |
| `ElencoAuleTest` | 14 |
| `ElencoPrenotazioniTest` | 22 |
| `ArchivioTest` | 11 |
| `MemoriaFileTest` | 5 |

La corrispondenza tra requisiti e test è nella colonna "Caso di test" della tracciabilità dei requisiti.

## Struttura del repository
- `Requisiti/` – documento di specifica dei requisiti e diagramma dei casi d'uso
- `design/` – documento di design, diagrammi delle classi e di sequenza, mock-up
- `src/main/java/it/unisa/ids/` – codice:
  - `App` – avvio dell'applicazione
  - `logic` – model: entità, elenchi, `Archivio`, persistenza (`Memoria`, `MemoriaFile`)
  - `controller` – i quattro controller delle schermate e le classi di supporto `Finestre`, `Salvataggio` e `LettoreCampi`
- `src/main/resources/it/unisa/ids/` – le quattro schermate FXML (view)
- `src/test/java/` – test JUnit; `it/unisa/ids/PopolaArchivio.java` crea i dati di esempio (non è un test)
- `Doxyfile` – configurazione di Doxygen
- `docs/html/index.html` – documentazione Doxygen
