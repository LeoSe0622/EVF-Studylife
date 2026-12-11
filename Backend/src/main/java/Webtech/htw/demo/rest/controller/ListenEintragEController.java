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
    public List<ListenEintragE> getEinkaufsliste() {
        L.info("Einkaufsliste wird geholt");
        return service.getListe("EINKAUF");
    }

    @GetMapping("/stockliste")
    public List<ListenEintragE> getStockliste() {
        L.info("Vorratsliste wird geholt");
        return service.getListe("STOCK");
    }

    @PostMapping("/einkaufsliste")
    public ListenEintragE hinzufuegen(@RequestBody EintragDTO dto) {
        L.info("Eintrag wird der liste hinzugefügt:" + dto);
        return service.hinzufuegen(dto.getName(), dto.getMenge());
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
    public List<ListenEintragE> getFavoriten() {
        L.info("Ein Favorit wird geholt");
        return service.getListe("FAVORIT");
    }

    @PostMapping("/favoriten")
    public ListenEintragE favoritHinzufuegen(@RequestBody EintragDTO dto) {
        L.info("Ein Favorit wird hinzugefügt,id:" + dto);
        return service.favoritHinzufuegen(dto.getName(), dto.getMenge());
    }

}
