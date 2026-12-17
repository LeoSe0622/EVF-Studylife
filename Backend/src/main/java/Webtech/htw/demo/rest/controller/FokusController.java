package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.FokusEService;
import Webtech.htw.demo.persistence.entity.Fokus;
import Webtech.htw.demo.persistence.entity.TimerE;
import Webtech.htw.demo.rest.model.FokusDTO;
import Webtech.htw.demo.rest.model.TimerDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FokusController {

    @Autowired
    FokusEService service;

    Logger L = LoggerFactory.getLogger(FokusController.class);;

    // GET /fokus/todos?owner=... -> alle To-Dos dieses Nutzers
    @GetMapping("/fokus/todos")
    public List<Fokus> getTodos(@RequestParam("owner") String owner) {
        L.info("alle todos werden geholt");
        return service.getAllTodos(owner);
    }

    // POST /fokus/todos  Body: { "text": "Mathe Blatt 3", "owner": "..." } -> neuer Eintrag
    @PostMapping("/fokus/todos")
    public Fokus todoHinzufuegen(@RequestBody FokusDTO dto) {
        L.info("todos werden hinzugefügt");
        return service.todoHinzufuegen(dto.getText(), dto.getOwner());
    }

    // PUT /fokus/todos/{id}/abhaken -> erledigt umschalten
    @PutMapping("/fokus/todos/{id}/abhaken")
    public Fokus todoAbhaken(@PathVariable Long id) {
        L.info("todos werden abgehackt");
        return service.todoAbhaken(id);
    }

    // DELETE /fokus/todos/{id} -> Eintrag löschen
    @DeleteMapping("/fokus/todos/{id}")
    public void todoLoeschen(@PathVariable Long id) {
        L.info("Todo wird gelöscht");
        service.todoLoeschen(id);
    }

    // GET /fokus/timer?owner=... -> alle Timer dieses Nutzers
    @GetMapping("/fokus/timer")
    public List<TimerE> getTimer(@RequestParam("owner") String owner) {
        L.info("Timer werden geholt");
        return service.getAllTimer(owner);
    }

    // POST /fokus/timer  Body: { "name": "Lernen", "minuten": 25, "owner": "..." } -> neuer Timer
    @PostMapping("/fokus/timer")
    public TimerE timerHinzufuegen(@RequestBody TimerDTO dto) {
        L.info("Ein Timer wird hinzugefügt");
        return service.timerHinzufuegen(dto.getName(), dto.getMinuten(), dto.getOwner());
    }

    // DELETE /fokus/timer/{id} -> Timer löschen
    @DeleteMapping("/fokus/timer/{id}")
    public void timerLoeschen(@PathVariable Long id) {
        L.info("Timer wird gelöscht");
        service.timerLoeschen(id);
    }
}
