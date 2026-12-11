package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.ArtikelEService;
import Webtech.htw.demo.persistence.entity.ArtikelE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ArtikelEController {
    @Autowired
    ArtikelEService service;

    Logger L = LoggerFactory.getLogger(ArtikelEController.class);;

    @PostMapping("/ArtikelE")
    public ArtikelE createArtikel(@RequestBody ArtikelE artikel){
        L.info("Es wird ein Artikel" + artikel.getName() + " erstellt");

        return service.save(artikel);
    }

    @GetMapping("/artikel/{id}")
    public ArtikelE getArtikelE(@PathVariable String id){
        L.info("Es wird ein Artikel mit der id:" +id  + "geholt");
        Long artikelId = Long.parseLong(id);
        return service.get(artikelId);
    }
    @GetMapping("/artikel")
    public List<ArtikelE> getAllArtikelE(){
        L.info("es werden alle Artikel geholt");
        return service.getAll();
    }
}
