package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.BudgetEService;
import Webtech.htw.demo.persistence.entity.Budget;
import Webtech.htw.demo.persistence.entity.BudgetHistorie;
import Webtech.htw.demo.rest.model.BudgetDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
class BudgetControllerTest {

    @Autowired
    BudgetController controller;    // echter Controller

    @MockitoBean
    BudgetEService service;         // Service als Mock

    // Hilfsmethode: Budget von demo@test.de mit einem Betrag
    private Budget budgetMit(double amount) {
        Budget budget = new Budget("demo@test.de");
        budget.setAmount(amount);
        return budget;
    }

    // Hilfsmethode: DTO wie vom Frontend, inklusive owner
    private BudgetDto dtoMit(double amount) {
        BudgetDto dto = new BudgetDto();
        dto.setAmount(amount);
        dto.setOwner("demo@test.de");   // E-Mail, die das Frontend im Body mitschickt
        return dto;
    }

    @Test
    void getBudgetHoltBudgetDesOwners() {
        // Vorbereiten: Der Service hat für demo@test.de ein Budget von 120 €
        doReturn(budgetMit(120.0)).when(service).get("demo@test.de");

        // Ausführen: Im echten Betrieb kommt der owner als ?owner=... in der Adresse mit
        Budget budget = controller.getBudget("demo@test.de");

        // Prüfen
        assertEquals("demo@test.de", budget.getOwner());
        assertEquals(120.0, budget.getAmount());
    }

    @Test
    void setBudgetGibtOwnerUndBetragWeiter() {
        // Vorbereiten: Der Mock antwortet nur, wenn der Controller Betrag und owner richtig weitergibt
        doReturn(budgetMit(250.5)).when(service).save(250.5, "demo@test.de");

        // Ausführen
        Budget budget = controller.setBudget(dtoMit(250.5));

        // Prüfen
        assertEquals(250.5, budget.getAmount());
    }

    @Test
    void setBudgetMitNegativemBetragWirftFehler() {
        // Vorbereiten: Der Service lehnt negative Beträge ab
        doThrow(new IllegalArgumentException("Betrag darf nicht negativ sein"))
                .when(service).save(-10.0, "demo@test.de");

        // Ausführen + Prüfen: Der Controller reicht den Fehler weiter
        assertThrows(IllegalArgumentException.class, () -> controller.setBudget(dtoMit(-10.0)));
    }

    @Test
    void ausgabeAbziehenGibtOwnerUndBetragWeiter() {
        // Vorbereiten
        doReturn(budgetMit(57.2)).when(service).einkauf(42.8, "demo@test.de");

        // Ausführen
        Budget budget = controller.ausgabeAbziehen(dtoMit(42.8));

        // Prüfen
        assertEquals(57.2, budget.getAmount());
    }

    @Test
    void ausgabeAbziehenMitUngueltigemBetragWirftFehler() {
        // Vorbereiten: Der Service lehnt 0 € ab
        doThrow(new IllegalArgumentException("Betrag muss größer als 0 sein"))
                .when(service).einkauf(0.0, "demo@test.de");

        // Ausführen + Prüfen
        assertThrows(IllegalArgumentException.class, () -> controller.ausgabeAbziehen(dtoMit(0.0)));
    }

    @Test
    void getHistorieHoltHistorieDesOwners() {
        // Vorbereiten: Der Service hat für demo@test.de zwei Abzüge
        BudgetHistorie neuer = new BudgetHistorie(42.8, 57.2, LocalDateTime.of(2026, 12, 17, 17, 45), "demo@test.de");
        BudgetHistorie alter = new BudgetHistorie(10.0, 100.0, LocalDateTime.of(2026, 12, 16, 12, 0), "demo@test.de");
        doReturn(List.of(neuer, alter)).when(service).getHistorie("demo@test.de");

        // Ausführen: owner wie bei ?owner=... übergeben
        List<BudgetHistorie> historie = controller.getHistorie("demo@test.de");

        // Prüfen
        assertEquals(2, historie.size());
        assertEquals(42.8, historie.get(0).getBetrag());
        assertEquals(57.2, historie.get(0).getRestBudget());
    }

    @Test
    void getHistorieOhneAbzuegeIstLeer() {
        // Vorbereiten
        doReturn(List.of()).when(service).getHistorie("demo@test.de");

        // Ausführen + Prüfen
        assertTrue(controller.getHistorie("demo@test.de").isEmpty());
    }
}