package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.repo.ArtikelERepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
class ArtikelEServiceTest {

    @Autowired
    ArtikelEService service;    // echter Service

    @MockitoBean
    ArtikelERepo repo;          // Repo als Mock, keine echte Datenbank

    @Test
    void saveSpeichertArtikel() {
        // Vorbereiten: Das Repo gibt den Artikel nach dem Speichern zurück
        ArtikelE artikel = new ArtikelE("Milch");
        doReturn(artikel).when(repo).save(artikel);

        // Ausführen
        ArtikelE gespeichert = service.save(artikel);

        // Prüfen
        assertEquals("Milch", gespeichert.getName());
    }

    @Test
    void getHoltArtikelMitDerId() {
        // Vorbereiten: Das Repo findet unter der ID 42 einen Artikel
        ArtikelE artikel = new ArtikelE("Brot");
        artikel.setId(42L);
        doReturn(Optional.of(artikel)).when(repo).findById(42L);

        // Ausführen
        ArtikelE geholt = service.get(42L);

        // Prüfen
        assertEquals("Brot", geholt.getName());
    }

    @Test
    void getMitFalscherIdWirftFehler() {
        // Vorbereiten: Das Repo findet unter der ID 43 nichts
        doReturn(Optional.empty()).when(repo).findById(43L);

        // Ausführen + Prüfen: Der Service muss einen Fehler werfen
        assertThrows(RuntimeException.class, () -> service.get(43L));
    }

    @Test
    void getAllHoltAlleArtikel() {
        // Vorbereiten: Das Repo hat zwei Artikel
        ArtikelE artikel1 = new ArtikelE("Milch");
        ArtikelE artikel2 = new ArtikelE("Brot");
        doReturn(List.of(artikel1, artikel2)).when(repo).findAll();

        // Ausführen
        List<ArtikelE> alle = service.getAll();

        // Prüfen
        assertEquals(2, alle.size());
        assertEquals("Milch", alle.get(0).getName());
        assertEquals("Brot", alle.get(1).getName());
    }
}
