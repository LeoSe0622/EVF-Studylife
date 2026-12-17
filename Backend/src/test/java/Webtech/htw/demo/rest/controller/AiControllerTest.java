package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.GeminiService;
import Webtech.htw.demo.buisness.service.ListenEintragEService;
import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.entity.ListenEintragE;
import Webtech.htw.demo.rest.model.RezeptDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
class AiControllerTest {

    @Autowired
    AiController controller;                // echter Controller

    @MockitoBean
    ListenEintragEService listenService;    // Service als Mock

    @MockitoBean
    GeminiService geminiService;            // Gemini als Mock, es geht keine echte Anfrage raus

    @Test
    void leereVorratslisteGibtHinweisZurueck() {
        // Vorbereiten: Die Vorratsliste von demo@test.de ist leer
        doReturn(List.of()).when(listenService).getListe("STOCK", "demo@test.de");

        // Ausführen: Der owner kommt zuerst (im echten Betrieb als ?owner=... in der Adresse),
        // danach das RezeptDTO mit dem Wunsch-Text aus dem Body
        ResponseEntity<RezeptDTO> antwort = controller.rezeptVorschlagen("demo@test.de", new RezeptDTO(""));

        // Prüfen
        assertEquals(HttpStatus.OK, antwort.getStatusCode());
        assertEquals("Deine Vorratsliste ist leer. Füge zuerst Vorräte hinzu.", antwort.getBody().text());
    }

    @Test
    void geminiAntwortetMitRezept() {
        // Vorbereiten: ein Vorrat von demo@test.de, und "Gemini" antwortet mit einem Rezept.
        // anyString() heißt: egal welcher Prompt geschickt wird
        ListenEintragE vorrat = new ListenEintragE(new ArtikelE("Nudeln"), 2, "STOCK", "demo@test.de");
        doReturn(List.of(vorrat)).when(listenService).getListe("STOCK", "demo@test.de");
        doReturn("Nudeln mit Tomatensoße").when(geminiService).ask(anyString());

        // Ausführen: Rezept nur aus den Vorräten von demo@test.de
        ResponseEntity<RezeptDTO> antwort = controller.rezeptVorschlagen("demo@test.de", new RezeptDTO("vegetarisch"));

        // Prüfen
        assertEquals(HttpStatus.OK, antwort.getStatusCode());
        assertEquals("Nudeln mit Tomatensoße", antwort.getBody().text());
    }

    @Test
    void geminiAntwortetLeerGibtFehlermeldung() {
        // Vorbereiten: ein Vorrat von demo@test.de, aber "Gemini" liefert keinen Text
        ListenEintragE vorrat = new ListenEintragE(new ArtikelE("Reis"), 1, "STOCK", "demo@test.de");
        doReturn(List.of(vorrat)).when(listenService).getListe("STOCK", "demo@test.de");
        doReturn("").when(geminiService).ask(anyString());

        // Ausführen
        ResponseEntity<RezeptDTO> antwort = controller.rezeptVorschlagen("demo@test.de", new RezeptDTO(""));

        // Prüfen: Status 503 und die passende Meldung
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, antwort.getStatusCode());
        assertEquals("Es konnte kein Rezept erstellt werden. Bitte versuche es nochmal.", antwort.getBody().text());
    }

    @Test
    void geminiFehlerGibtFehlermeldung() {
        // Vorbereiten: ein Vorrat von demo@test.de, aber "Gemini" wirft einen Fehler (z. B. überlastet)
        ListenEintragE vorrat = new ListenEintragE(new ArtikelE("Reis"), 1, "STOCK", "demo@test.de");
        doReturn(List.of(vorrat)).when(listenService).getListe("STOCK", "demo@test.de");
        doThrow(new RuntimeException("overloaded")).when(geminiService).ask(anyString());

        // Ausführen
        ResponseEntity<RezeptDTO> antwort = controller.rezeptVorschlagen("demo@test.de", new RezeptDTO(""));

        // Prüfen: Status 503 und die passende Meldung
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, antwort.getStatusCode());
        assertEquals("Der Rezeptvorschlag ist gerade nicht verfügbar. Bitte versuche es in einer Minute nochmal.", antwort.getBody().text());
    }
}
