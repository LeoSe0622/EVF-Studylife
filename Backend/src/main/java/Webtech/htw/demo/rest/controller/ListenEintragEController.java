package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.ListenEintragEService;
import Webtech.htw.demo.persistence.entity.ListenEintragE;
import Webtech.htw.demo.rest.model.EintragDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ListenEintragEController {

    @Autowired
    ListenEintragEService service;

    Logger L = LoggerFactory.getLogger(ListenEintragEController.class);;

    @GetMapping("/einkaufsliste")
    public List<ListenEintragE> getEinkaufsliste(@RequestParam("owner") String owner) {
        L.info("Einkaufsliste wird geholt");
        return service.getListe("EINKAUF", owner);
    }

    @GetMapping("/stockliste")
    public List<ListenEintragE> getStockliste(@RequestParam("owner") String owner) {
        L.info("Vorratsliste wird geholt");
        return service.getListe("STOCK", owner);
    }

    @PostMapping("/einkaufsliste")
    public ListenEintragE hinzufuegen(@RequestBody EintragDTO dto) {
        L.info("Eintrag wird der liste hinzugefügt:" + dto);
        return service.hinzufuegen(dto.getName(), dto.getMenge(), dto.getOwner());
    }

    @PutMapping("/eintrag/{id}/abhaken")
    public void abhaken(@PathVariable Long id) {
        L.info("Ein Eintrag wird abgehackt:" + id);
        service.abhaken(id);
    }

    @PutMapping("/einkaufsliste/abschliessen")
    public void einkaufAbschliessen(@RequestBody List<Long> ids) {
        L.info("Einkauf wird abgeschlossen, ids:"+ ids);
        service.abschließen(ids);
    }

    @DeleteMapping("/eintrag/{id}")
    public void loeschen(@PathVariable Long id){
        L.info("Ein Eintrag wird gelöscht, id:"+ id);
        service.löschen(id);
    }

    @GetMapping("/favoriten")
    public List<ListenEintragE> getFavoriten(@RequestParam("owner") String owner) {
        L.info("Ein Favorit wird geholt");
        return service.getListe("FAVORIT", owner);
    }

    @PostMapping("/favoriten")
    public ListenEintragE favoritHinzufuegen(@RequestBody EintragDTO dto) {
        L.info("Ein Favorit wird hinzugefügt,id:" + dto);
        return service.favoritHinzufuegen(dto.getName(), dto.getMenge(), dto.getOwner());
    }

}
