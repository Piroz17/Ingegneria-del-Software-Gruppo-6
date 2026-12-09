# Sistema di Prenotazione Aule - Gruppo 06

Applicazione desktop JavaFX per gestire docenti, aule e prenotazioni
di un dipartimento universitario (Ingegneria del Software, 2026/27).

## Gruppo
- Vincenzo Pirozzi
- Armando Purgante
- Simone Porzio
- Francesco Marrazzo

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
| `mvn javafx:run` | Avvia l'applicazione |
| `doxygen Doxyfile` | Rigenera la documentazione in `docs/html` |

L'archivio viene salvato nel file `archivio.dat`, nella cartella da cui si avvia l'app.

## Struttura del repository
- `Requisiti/` – documento di specifica dei requisiti e diagramma dei casi d'uso
- `design/` – documento di design, diagrammi delle classi e di sequenza, mock-up
- `src/main/java/it/unisa/ids/` – codice: `logic` (model), `controller`, `App`
- `src/test/java/` – test JUnit
- `docs/html/index.html` – documentazione Doxygen