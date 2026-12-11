package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.ArtikelEService;
import Webtech.htw.demo.persistence.entity.ArtikelE;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ArtikelEController {
    @Autowired
    ArtikelEService service;

    Logger logger;

    @PostMapping("/ArtikelE")
    public ArtikelE createArtikel(@RequestBody ArtikelE artikel){
        logger.info("Es wird ein Artikel" + artikel.getName() + " erstellt");

        return service.save(artikel);
    }

    @GetMapping("/artikel/{id}")
    public ArtikelE getArtikelE(@PathVariable String id){
        Long artikelId = Long.parseLong(id);
        return service.get(artikelId);
    }
    @GetMapping("/artikel")
    public List<ArtikelE> getAllArtikelE(){
        return service.getAll();
    }
}
