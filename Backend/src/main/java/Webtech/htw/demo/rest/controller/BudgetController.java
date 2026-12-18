package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.BudgetEService;
import Webtech.htw.demo.persistence.entity.Budget;
import Webtech.htw.demo.persistence.entity.BudgetHistorie;
import Webtech.htw.demo.rest.model.BudgetDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BudgetController {

    @Autowired
    BudgetEService service;

    Logger L = LoggerFactory.getLogger(BudgetController.class);

    // GET /api/budget?owner=... -> aktuelles Budget dieses Nutzers
    @GetMapping("/api/budget")
    public Budget getBudget(@RequestParam("owner") String owner) {
        L.info("das aktuelle Budget wird geholt");
        return service.get(owner);
    }

    // PUT /api/budget  Body: { "amount": 250.50, "owner": "..." } -> Budget überschreiben
    @PutMapping("/api/budget")
    public Budget setBudget(@RequestBody BudgetDto dto) {
        L.info("ein neues Budget wird gesetzt");
        return service.save(dto.getAmount(), dto.getOwner());
    }

    // PUT /api/budget/ausgabe  Body: { "amount": 42.80, "owner": "..." } -> Kosten abziehen
    @PutMapping("/api/budget/ausgabe")
    public Budget ausgabeAbziehen(@RequestBody BudgetDto dto) {
        L.info("Der Einkauf wird vom Budget abgezogen");
        return service.einkauf(dto.getAmount(), dto.getOwner());
    }

    // GET /api/budget/historie?owner=... -> alle Abzüge dieses Nutzers, neueste zuerst
    @GetMapping("/api/budget/historie")
    public List<BudgetHistorie> getHistorie(@RequestParam("owner") String owner) {
        L.info("die Budget-Historie wird geholt");
        return service.getHistorie(owner);
    }
}