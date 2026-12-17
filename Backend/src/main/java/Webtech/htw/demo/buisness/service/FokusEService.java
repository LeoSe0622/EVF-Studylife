package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.Fokus;
import Webtech.htw.demo.persistence.entity.TimerE;
import Webtech.htw.demo.persistence.repo.FokusRepo;
import Webtech.htw.demo.persistence.repo.TimerERepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FokusEService {
    @Autowired
    FokusRepo repo;
    @Autowired
    TimerERepo timerRepo;

    // ---------- To-Dos ----------

    // Alle To-Dos holen, die diesem Nutzer gehören
    // (wie getAllOwnedBy im ThingService vom Prof: findAll() und dann in Java filtern)
    public List<Fokus> getAllTodos(String owner) {
        List<Fokus> alle = new ArrayList<>();
        for (Fokus todo : repo.findAll()) {
            // owner.equals(...) statt todo.getOwner().equals(...), weil alte Einträge owner = null haben
            if (owner.equals(todo.getOwner())) {
                alle.add(todo);
            }
        }
        return alle;
    }

    // Neuen einzelnen To-Do-Eintrag für diesen Nutzer anlegen
    public Fokus todoHinzufuegen(String text, String owner) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("To-Do darf nicht leer sein");
        }
        return repo.save(new Fokus(text, owner));
    }

    // Eintrag abhaken bzw. wieder auf offen setzen
    public Fokus todoAbhaken(Long id) {
        Fokus todo = repo.findById(id).orElseThrow(() -> new RuntimeException());

        todo.setErledigt(!todo.isErledigt());
        return repo.save(todo);
    }

    // Eintrag löschen
    public void todoLoeschen(Long id) {
        repo.deleteById(id);
    }

    // ---------- Timer ----------

    // Alle Timer holen, die diesem Nutzer gehören (gleiches Muster wie bei den To-Dos)
    public List<TimerE> getAllTimer(String owner) {
        List<TimerE> alle = new ArrayList<>();
        for (TimerE timer : timerRepo.findAll()) {
            if (owner.equals(timer.getOwner())) {
                alle.add(timer);
            }
        }
        return alle;
    }

    // Neuen Timer für diesen Nutzer festlegen
    public TimerE timerHinzufuegen(String name, int minuten, String owner) {
        if (minuten <= 0) {
            throw new IllegalArgumentException("Minuten müssen größer als 0 sein");
        }
        return timerRepo.save(new TimerE(name, minuten, owner));
    }

    // Timer löschen
    public void timerLoeschen(Long id) {
        timerRepo.deleteById(id);
    }
}
