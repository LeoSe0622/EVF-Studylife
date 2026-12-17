package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.entity.ListenEintragE;
import Webtech.htw.demo.persistence.repo.ArtikelERepo;
import Webtech.htw.demo.persistence.repo.ListenEintragERepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest
class ListenEintragEServiceTest {

    @Autowired
    ListenEintragEService service;      // echter Service

    @MockitoBean
    ListenEintragERepo repo;            // Repo als Mock

    @MockitoBean
    ArtikelERepo artikelRepo;           // Repo als Mock

    @Test
    void getListeHoltNurEintraegeDesOwners() {
        // Vorbereiten: Auf der Einkaufsliste liegen ein eigener und ein fremder Eintrag.
        // Der 4. Wert im Konstruktor ist der owner (E-Mail des Okta-Nutzers).
        ListenEintragE eigener = new ListenEintragE(new ArtikelE("Milch"), 2, "EINKAUF", "demo@test.de");
        ListenEintragE fremder = new ListenEintragE(new ArtikelE("Bier"), 6, "EINKAUF", "fremd@test.de");
        doReturn(List.of(eigener, fremder)).when(repo).findByListe("EINKAUF");

        // Ausführen: Liste für den Nutzer demo@test.de holen
        List<ListenEintragE> einkaufsliste = service.getListe("EINKAUF", "demo@test.de");

        // Prüfen: Der Service hat den fremden Eintrag herausgefiltert, nur der eigene kommt zurück
        assertEquals(1, einkaufsliste.size());
        assertEquals("Milch", einkaufsliste.get(0).getArtikel().getName());
    }

    @Test
    void hinzufuegenLegtEintragAufEinkaufslisteAn() {
        // Vorbereiten: Die Repos geben beim Speichern genau das zurück, was der Service ihnen gibt.
        // any(...) heißt: egal welcher Artikel bzw. Eintrag, der Service erstellt ihn ja erst selbst.
        doAnswer(aufruf -> aufruf.getArgument(0)).when(artikelRepo).save(any(ArtikelE.class));
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(ListenEintragE.class));

        // Ausführen: Der owner kommt als 3. Parameter mit (im echten Betrieb vom Frontend)
        ListenEintragE eintrag = service.hinzufuegen("Brot", 1, "demo@test.de");

        // Prüfen: Der Service hat den Eintrag richtig zusammengebaut
        assertEquals("Brot", eintrag.getArtikel().getName());
        assertEquals(1, eintrag.getMenge());
        assertEquals("EINKAUF", eintrag.getListe());
        // Der Eintrag gehört dem Nutzer, der ihn angelegt hat
        assertEquals("demo@test.de", eintrag.getOwner());
    }

    @Test
    void abhakenSchiebtEintragAufVorratsliste() {
        // Vorbereiten: Das Repo findet unter der ID 1 einen Eintrag auf der Einkaufsliste
        // (owner ist hier egal, abhaken arbeitet nur mit der ID)
        ListenEintragE eintrag = new ListenEintragE(new ArtikelE("Käse"), 1, "EINKAUF", "demo@test.de");
        doReturn(Optional.of(eintrag)).when(repo).findById(1L);

        // Ausführen
        service.abhaken(1L);

        // Prüfen: Der Eintrag ist jetzt auf der Vorratsliste und wurde gespeichert
        assertEquals("STOCK", eintrag.getListe());
        verify(repo).save(eintrag);
    }

    @Test
    void abschliessenSchiebtAlleEintraegeAufVorratsliste() {
        // Vorbereiten: zwei Einträge auf der Einkaufsliste (owner ist hier egal)
        ListenEintragE eintrag1 = new ListenEintragE(new ArtikelE("Äpfel"), 6, "EINKAUF", "demo@test.de");
        ListenEintragE eintrag2 = new ListenEintragE(new ArtikelE("Butter"), 1, "EINKAUF", "demo@test.de");
        doReturn(Optional.of(eintrag1)).when(repo).findById(1L);
        doReturn(Optional.of(eintrag2)).when(repo).findById(2L);

        // Ausführen
        service.abschließen(List.of(1L, 2L));

        // Prüfen: Beide Einträge sind jetzt auf der Vorratsliste
        assertEquals("STOCK", eintrag1.getListe());
        assertEquals("STOCK", eintrag2.getListe());
    }

    @Test
    void loeschenLoeschtEintragImRepo() {
        // Ausführen
        service.löschen(1L);

        // Prüfen: Der Service hat das Repo zum Löschen aufgerufen
        verify(repo).deleteById(1L);
    }

    @Test
    void favoritHinzufuegenLegtFavoritAn() {
        // Vorbereiten: wie bei hinzufuegen, die Repos geben zurück, was sie bekommen
        doAnswer(aufruf -> aufruf.getArgument(0)).when(artikelRepo).save(any(ArtikelE.class));
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(ListenEintragE.class));

        // Ausführen: Der owner kommt als 3. Parameter mit
        ListenEintragE favorit = service.favoritHinzufuegen("Kaffee", 1, "demo@test.de");

        // Prüfen: Der Eintrag ist ein Favorit
        assertEquals("Kaffee", favorit.getArtikel().getName());
        assertEquals(1, favorit.getMenge());
        assertEquals("FAVORIT", favorit.getListe());
        // Der Favorit gehört dem Nutzer, der ihn angelegt hat
        assertEquals("demo@test.de", favorit.getOwner());
    }
}
