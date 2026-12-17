package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.ListenEintragEService;
import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.entity.ListenEintragE;
import Webtech.htw.demo.rest.model.EintragDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest
class ListenEintragEControllerTest {

    @Autowired
    ListenEintragEController controller;    // echter Controller

    @MockitoBean
    ListenEintragEService service;          // Service als Mock

    @Test
    void getEinkaufslisteHoltEinkaufsliste() {
        // Vorbereiten: Der Service hat für demo@test.de einen Eintrag auf der Einkaufsliste.
        // Der 4. Wert im Konstruktor ist der owner (E-Mail des Okta-Nutzers).
        ListenEintragE eintrag = new ListenEintragE(new ArtikelE("Milch"), 2, "EINKAUF", "demo@test.de");
        doReturn(List.of(eintrag)).when(service).getListe("EINKAUF", "demo@test.de");

        // Ausführen: Im echten Betrieb kommt der owner als ?owner=... in der Adresse mit
        List<ListenEintragE> einkaufsliste = controller.getEinkaufsliste("demo@test.de");

        // Prüfen: Der Controller hat den owner an den Service weitergegeben und dessen Ergebnis zurückgegeben
        assertEquals(1, einkaufsliste.size());
        assertEquals("Milch", einkaufsliste.get(0).getArtikel().getName());
    }

    @Test
    void getStocklisteHoltVorratsliste() {
        // Vorbereiten: Der Service hat für demo@test.de einen Eintrag auf der Vorratsliste
        ListenEintragE eintrag = new ListenEintragE(new ArtikelE("Nudeln"), 3, "STOCK", "demo@test.de");
        doReturn(List.of(eintrag)).when(service).getListe("STOCK", "demo@test.de");

        // Ausführen: owner wie bei ?owner=... übergeben
        List<ListenEintragE> vorratsliste = controller.getStockliste("demo@test.de");

        // Prüfen
        assertEquals(1, vorratsliste.size());
        assertEquals("Nudeln", vorratsliste.get(0).getArtikel().getName());
    }

    @Test
    void hinzufuegenGibtNeuenEintragZurueck() {
        // Vorbereiten: das DTO, das sonst als JSON vom Frontend kommt.
        // Im echten Betrieb füllt Spring das DTO aus dem JSON, im Test machen wir das von Hand.
        EintragDTO dto = new EintragDTO();
        dto.setName("Brot");
        dto.setMenge(1);
        dto.setOwner("demo@test.de");   // E-Mail, die das Frontend im Body mitschickt
        ListenEintragE eintrag = new ListenEintragE(new ArtikelE("Brot"), 1, "EINKAUF", "demo@test.de");
        // Der Mock antwortet nur, wenn der Controller den owner aus dem DTO richtig weitergibt
        doReturn(eintrag).when(service).hinzufuegen("Brot", 1, "demo@test.de");

        // Ausführen
        ListenEintragE neu = controller.hinzufuegen(dto);

        // Prüfen
        assertEquals("Brot", neu.getArtikel().getName());
        assertEquals(1, neu.getMenge());
    }

    @Test
    void abhakenRuftServiceAuf() {
        // Ausführen
        controller.abhaken(1L);

        // Prüfen: Der Controller hat den Service mit der richtigen ID aufgerufen
        verify(service).abhaken(1L);
    }

    @Test
    void einkaufAbschliessenRuftServiceAuf() {
        // Vorbereiten
        List<Long> ids = List.of(1L, 2L);

        // Ausführen
        controller.einkaufAbschliessen(ids);

        // Prüfen
        verify(service).abschließen(ids);
    }

    @Test
    void loeschenRuftServiceAuf() {
        // Ausführen
        controller.loeschen(1L);

        // Prüfen
        verify(service).löschen(1L);
    }

    @Test
    void getFavoritenHoltFavoriten() {
        // Vorbereiten: Der Service hat für demo@test.de einen Favoriten
        ListenEintragE favorit = new ListenEintragE(new ArtikelE("Kaffee"), 1, "FAVORIT", "demo@test.de");
        doReturn(List.of(favorit)).when(service).getListe("FAVORIT", "demo@test.de");

        // Ausführen: owner wie bei ?owner=... übergeben
        List<ListenEintragE> favoriten = controller.getFavoriten("demo@test.de");

        // Prüfen
        assertEquals(1, favoriten.size());
        assertEquals("Kaffee", favoriten.get(0).getArtikel().getName());
    }

    @Test
    void favoritHinzufuegenGibtNeuenFavoritenZurueck() {
        // Vorbereiten: DTO wie vom Frontend, inklusive owner
        EintragDTO dto = new EintragDTO();
        dto.setName("Tee");
        dto.setMenge(2);
        dto.setOwner("demo@test.de");   // E-Mail, die das Frontend im Body mitschickt
        ListenEintragE favorit = new ListenEintragE(new ArtikelE("Tee"), 2, "FAVORIT", "demo@test.de");
        // Der Mock antwortet nur, wenn der Controller den owner aus dem DTO richtig weitergibt
        doReturn(favorit).when(service).favoritHinzufuegen("Tee", 2, "demo@test.de");

        // Ausführen
        ListenEintragE neu = controller.favoritHinzufuegen(dto);

        // Prüfen
        assertEquals("Tee", neu.getArtikel().getName());
        assertEquals("FAVORIT", neu.getListe());
    }
}
