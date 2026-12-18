package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.FokusEService;
import Webtech.htw.demo.persistence.entity.Fokus;
import Webtech.htw.demo.persistence.entity.TimerE;
import Webtech.htw.demo.rest.model.FokusDTO;
import Webtech.htw.demo.rest.model.TimerDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest
class FokusControllerTest {

    @Autowired
    FokusController controller;     // echter Controller

    @MockitoBean
    FokusEService service;          // Service als Mock

    // ---------- To-Dos ----------

    @Test
    void getTodosHoltTodosDesOwners() {
        // Vorbereiten: Der Service hat für demo@test.de ein To-Do
        Fokus todo = new Fokus("Mathe", "demo@test.de");
        doReturn(List.of(todo)).when(service).getAllTodos("demo@test.de");

        // Ausführen: Im echten Betrieb kommt der owner als ?owner=... in der Adresse mit
        List<Fokus> todos = controller.getTodos("demo@test.de");

        // Prüfen
        assertEquals(1, todos.size());
        assertEquals("Mathe", todos.get(0).getText());
    }

    @Test
    void todoHinzufuegenGibtOwnerAusDtoWeiter() {
        // Vorbereiten: das DTO, das sonst als JSON vom Frontend kommt
        FokusDTO dto = new FokusDTO();
        dto.setText("Mathe Blatt 3");
        dto.setOwner("demo@test.de");   // E-Mail, die das Frontend im Body mitschickt
        Fokus todo = new Fokus("Mathe Blatt 3", "demo@test.de");
        // Der Mock antwortet nur, wenn der Controller Text und owner richtig weitergibt
        doReturn(todo).when(service).todoHinzufuegen("Mathe Blatt 3", "demo@test.de");

        // Ausführen
        Fokus neu = controller.todoHinzufuegen(dto);

        // Prüfen
        assertEquals("Mathe Blatt 3", neu.getText());
        assertEquals("demo@test.de", neu.getOwner());
    }

    @Test
    void todoAbhakenGibtAbgehaktesTodoZurueck() {
        // Vorbereiten: Der Service hakt das To-Do mit der ID 1 ab
        Fokus todo = new Fokus("Mathe", "demo@test.de");
        todo.setErledigt(true);
        doReturn(todo).when(service).todoAbhaken(1L);

        // Ausführen
        Fokus abgehakt = controller.todoAbhaken(1L);

        // Prüfen
        assertTrue(abgehakt.isErledigt());
    }

    @Test
    void todoLoeschenRuftServiceAuf() {
        // Ausführen
        controller.todoLoeschen(1L);

        // Prüfen: Der Controller hat den Service mit der richtigen ID aufgerufen
        verify(service).todoLoeschen(1L);
    }

    // ---------- Timer ----------

    @Test
    void getTimerHoltTimerDesOwners() {
        // Vorbereiten
        TimerE timer = new TimerE("Lernen", 25, "demo@test.de");
        doReturn(List.of(timer)).when(service).getAllTimer("demo@test.de");

        // Ausführen
        List<TimerE> alle = controller.getTimer("demo@test.de");

        // Prüfen
        assertEquals(1, alle.size());
        assertEquals(25, alle.get(0).getMinuten());
    }

    @Test
    void timerHinzufuegenGibtOwnerAusDtoWeiter() {
        // Vorbereiten: DTO wie vom Frontend, inklusive owner
        TimerDTO dto = new TimerDTO();
        dto.setName("Lernen");
        dto.setMinuten(25);
        dto.setOwner("demo@test.de");
        TimerE timer = new TimerE("Lernen", 25, "demo@test.de");
        doReturn(timer).when(service).timerHinzufuegen("Lernen", 25, "demo@test.de");

        // Ausführen
        TimerE neu = controller.timerHinzufuegen(dto);

        // Prüfen
        assertEquals("Lernen", neu.getName());
        assertEquals(25, neu.getMinuten());
    }

    @Test
    void timerLoeschenRuftServiceAuf() {
        // Ausführen
        controller.timerLoeschen(3L);

        // Prüfen
        verify(service).timerLoeschen(3L);
    }
}