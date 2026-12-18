package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.Fokus;
import Webtech.htw.demo.persistence.entity.TimerE;
import Webtech.htw.demo.persistence.repo.FokusRepo;
import Webtech.htw.demo.persistence.repo.TimerERepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
class FokusEServiceTest {

    @Autowired
    FokusEService service;      // echter Service

    @MockitoBean
    FokusRepo repo;             // Repo als Mock

    @MockitoBean
    TimerERepo timerRepo;       // Repo als Mock

    // ---------- To-Dos ----------

    @Test
    void getAllTodosHoltNurTodosDesOwners() {
        // Vorbereiten: ein eigenes, ein fremdes und ein altes To-Do ohne owner (null)
        Fokus eigenes = new Fokus("Mathe", "demo@test.de");
        Fokus fremdes = new Fokus("Englisch", "fremd@test.de");
        Fokus altes = new Fokus("Physik", null);
        doReturn(List.of(eigenes, fremdes, altes)).when(repo).findAll();

        // Ausführen
        List<Fokus> todos = service.getAllTodos("demo@test.de");

        // Prüfen: Nur das eigene To-Do kommt zurück
        assertEquals(1, todos.size());
        assertEquals("Mathe", todos.get(0).getText());
    }

    @Test
    void getAllTodosOhneTodosIstLeer() {
        // Vorbereiten
        doReturn(List.of()).when(repo).findAll();

        // Ausführen + Prüfen
        assertTrue(service.getAllTodos("demo@test.de").isEmpty());
    }

    @Test
    void todoHinzufuegenLegtTodoFuerOwnerAn() {
        // Vorbereiten: Das Repo gibt beim Speichern zurück, was es bekommt
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Fokus.class));

        // Ausführen
        Fokus todo = service.todoHinzufuegen("Mathe Blatt 3", "demo@test.de");

        // Prüfen: Neues To-Do ist offen und gehört dem Nutzer
        assertEquals("Mathe Blatt 3", todo.getText());
        assertEquals("demo@test.de", todo.getOwner());
        assertFalse(todo.isErledigt());
    }

    @Test
    void todoHinzufuegenMitLeeremTextWirftFehler() {
        // Ausführen + Prüfen
        assertThrows(IllegalArgumentException.class, () -> service.todoHinzufuegen("   ", "demo@test.de"));
        verify(repo, never()).save(any());
    }

    @Test
    void todoHinzufuegenMitNullWirftFehler() {
        // Ausführen + Prüfen
        assertThrows(IllegalArgumentException.class, () -> service.todoHinzufuegen(null, "demo@test.de"));
        verify(repo, never()).save(any());
    }

    @Test
    void todoAbhakenSetztOffenesTodoAufErledigt() {
        // Vorbereiten: Das Repo findet unter der ID 1 ein offenes To-Do
        Fokus todo = new Fokus("Mathe", "demo@test.de");
        doReturn(Optional.of(todo)).when(repo).findById(1L);
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Fokus.class));

        // Ausführen
        Fokus abgehakt = service.todoAbhaken(1L);

        // Prüfen
        assertTrue(abgehakt.isErledigt());
    }

    @Test
    void todoAbhakenSetztErledigtesTodoWiederAufOffen() {
        // Vorbereiten: Das To-Do ist schon erledigt
        Fokus todo = new Fokus("Mathe", "demo@test.de");
        todo.setErledigt(true);
        doReturn(Optional.of(todo)).when(repo).findById(1L);
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Fokus.class));

        // Ausführen
        Fokus offen = service.todoAbhaken(1L);

        // Prüfen
        assertFalse(offen.isErledigt());
    }

    @Test
    void todoAbhakenMitFalscherIdWirftFehler() {
        // Vorbereiten: Das Repo findet unter der ID 99 nichts
        doReturn(Optional.empty()).when(repo).findById(99L);

        // Ausführen + Prüfen
        assertThrows(RuntimeException.class, () -> service.todoAbhaken(99L));
        verify(repo, never()).save(any());
    }

    @Test
    void todoLoeschenLoeschtTodoImRepo() {
        // Ausführen
        service.todoLoeschen(1L);

        // Prüfen
        verify(repo).deleteById(1L);
    }

    // ---------- Timer ----------

    @Test
    void getAllTimerHoltNurTimerDesOwners() {
        // Vorbereiten: ein eigener und ein fremder Timer
        TimerE eigener = new TimerE("Lernen", 25, "demo@test.de");
        TimerE fremder = new TimerE("Pause", 5, "fremd@test.de");
        doReturn(List.of(eigener, fremder)).when(timerRepo).findAll();

        // Ausführen
        List<TimerE> timer = service.getAllTimer("demo@test.de");

        // Prüfen
        assertEquals(1, timer.size());
        assertEquals(25, timer.get(0).getMinuten());
    }

    @Test
    void timerHinzufuegenLegtTimerFuerOwnerAn() {
        // Vorbereiten
        doAnswer(aufruf -> aufruf.getArgument(0)).when(timerRepo).save(any(TimerE.class));

        // Ausführen
        TimerE timer = service.timerHinzufuegen("Lernen", 25, "demo@test.de");

        // Prüfen
        assertEquals("Lernen", timer.getName());
        assertEquals(25, timer.getMinuten());
        assertEquals("demo@test.de", timer.getOwner());
    }

    @Test
    void timerHinzufuegenMitNullMinutenWirftFehler() {
        // Ausführen + Prüfen
        assertThrows(IllegalArgumentException.class, () -> service.timerHinzufuegen("Lernen", 0, "demo@test.de"));
        verify(timerRepo, never()).save(any());
    }

    @Test
    void timerHinzufuegenMitNegativenMinutenWirftFehler() {
        // Ausführen + Prüfen
        assertThrows(IllegalArgumentException.class, () -> service.timerHinzufuegen("Lernen", -5, "demo@test.de"));
        verify(timerRepo, never()).save(any());
    }

    @Test
    void timerLoeschenLoeschtTimerImRepo() {
        // Ausführen
        service.timerLoeschen(3L);

        // Prüfen
        verify(timerRepo).deleteById(3L);
    }
}