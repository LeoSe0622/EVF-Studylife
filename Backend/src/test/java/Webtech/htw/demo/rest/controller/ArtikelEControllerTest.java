package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.ArtikelEService;
import Webtech.htw.demo.persistence.entity.ArtikelE;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
class ArtikelEControllerTest {

    @Autowired
    ArtikelEController controller;      // echter Controller

    @MockitoBean
    ArtikelEService service;            // Service als Mock

    @Test
    void createArtikelGibtGespeichertenArtikelZurueck() {
        // Vorbereiten: Der Service gibt den Artikel nach dem Speichern zurück
        ArtikelE artikel = new ArtikelE("Milch");
        doReturn(artikel).when(service).save(artikel);

        // Ausführen
        ArtikelE gespeichert = controller.createArtikel(artikel);

        // Prüfen
        assertEquals("Milch", gespeichert.getName());
    }

    @Test
    void getArtikelEHoltArtikelMitDerId() {
        // Vorbereiten: Der Service findet unter der ID 42 einen Artikel
        ArtikelE artikel = new ArtikelE("Brot");
        artikel.setId(42L);
        doReturn(artikel).when(service).get(42L);

        // Ausführen: Die ID kommt als Text, so wie aus der URL /artikel/42
        ArtikelE geholt = controller.getArtikelE("42");

        // Prüfen
        assertEquals("Brot", geholt.getName());
    }

    @Test
    void getAllArtikelEHoltAlleArtikel() {
        // Vorbereiten: Der Service hat zwei Artikel
        ArtikelE artikel1 = new ArtikelE("Milch");
        ArtikelE artikel2 = new ArtikelE("Brot");
        doReturn(List.of(artikel1, artikel2)).when(service).getAll();

        // Ausführen
        List<ArtikelE> alle = controller.getAllArtikelE();

        // Prüfen
        assertEquals(2, alle.size());
        assertEquals("Milch", alle.get(0).getName());
    }
}
