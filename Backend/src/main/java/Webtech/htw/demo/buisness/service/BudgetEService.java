package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.Budget;
import Webtech.htw.demo.persistence.entity.BudgetHistorie;
import Webtech.htw.demo.persistence.repo.BudgetHistorieRepo;
import Webtech.htw.demo.persistence.repo.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BudgetEService {

    @Autowired
    BudgetRepository repo;

    @Autowired
    BudgetHistorieRepo historieRepo;

    // Budget dieses Nutzers holen. Gibt es noch keins, wird eins mit 0 angelegt.
    // Statt der festen id 1 wird jetzt die E-Mail (owner) als Schlüssel benutzt.
    public Budget get(String owner) {
        Budget budget = repo.findById(owner).orElse(null);

        if (budget == null) {
            budget = new Budget(owner);
            budget.setAmount(0);
            budget = repo.save(budget);
        }
        return budget;
    }

    // Budget dieses Nutzers auf einen neuen Betrag setzen und speichern
    // (kein Abzug, deshalb kein Eintrag in der Historie)
    public Budget save(double neuerAmount, String owner) {
        if (neuerAmount < 0) {
            throw new IllegalArgumentException("Betrag darf nicht negativ sein");
        }

        Budget budget = get(owner);
        budget.setAmount(neuerAmount);
        return repo.save(budget);
    }

    // Kosten eines Einkaufs vom Budget dieses Nutzers abziehen und in der Historie merken
    public Budget einkauf(double userAmount, String owner) {
        if (userAmount <= 0) {
            throw new IllegalArgumentException("Betrag muss größer als 0 sein");
        }

        Budget budget = get(owner);
        budget.setAmount(budget.getAmount() - userAmount);
        Budget gespeichert = repo.save(budget);

        historieRepo.save(new BudgetHistorie(userAmount, gespeichert.getAmount(), LocalDateTime.now(), owner));
        return gespeichert;
    }

    // Alle Abzüge dieses Nutzers, neueste zuerst
    public List<BudgetHistorie> getHistorie(String owner) {
        return historieRepo.findByOwnerOrderByDatumDesc(owner);
    }
}