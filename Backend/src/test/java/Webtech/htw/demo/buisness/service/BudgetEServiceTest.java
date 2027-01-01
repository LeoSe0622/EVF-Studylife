package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.Budget;
import Webtech.htw.demo.persistence.entity.BudgetHistorie;
import Webtech.htw.demo.persistence.repo.BudgetHistorieRepo;
import Webtech.htw.demo.persistence.repo.BudgetRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
class BudgetEServiceTest {

    @Autowired
    BudgetEService service;             // echter Service

    @MockitoBean
    BudgetRepository repo;              // Repo als Mock, keine echte Datenbank

    @MockitoBean
    BudgetHistorieRepo historieRepo;    // Repo als Mock

    // Hilfsmethode: Budget von demo@test.de mit einem Betrag
    private Budget budgetMit(double amount) {
        Budget budget = new Budget("demo@test.de");
        budget.setAmount(amount);
        return budget;
    }

    @Test
    void getHoltVorhandenesBudgetDesOwners() {
        // Vorbereiten: Das Repo findet unter der E-Mail ein Budget mit 100 €
        doReturn(Optional.of(budgetMit(100.0))).when(repo).findById("demo@test.de");

        // Ausführen
        Budget budget = service.get("demo@test.de");

        // Prüfen: Das vorhandene Budget kommt zurück, es wird nichts neu angelegt
        assertEquals(100.0, budget.getAmount());
        verify(repo, never()).save(any());
    }

    @Test
    void getLegtNeuesBudgetMitNullAnWennKeinsDa() {
        // Vorbereiten: Das Repo findet nichts und gibt beim Speichern zurück, was es bekommt
        doReturn(Optional.empty()).when(repo).findById("neu@test.de");
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Budget.class));

        // Ausführen
        Budget budget = service.get("neu@test.de");

        // Prüfen: Neues Budget mit 0 € für genau diesen Nutzer
        assertEquals("neu@test.de", budget.getOwner());
        assertEquals(0.0, budget.getAmount());
        verify(repo).save(any(Budget.class));
    }

    @Test
    void saveSetztNeuenBetrag() {
        // Vorbereiten
        doReturn(Optional.of(budgetMit(50.0))).when(repo).findById("demo@test.de");
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Budget.class));

        // Ausführen
        Budget budget = service.save(250.5, "demo@test.de");

        // Prüfen
        assertEquals(250.5, budget.getAmount());
    }

    @Test
    void saveMitNullIstErlaubt() {
        // Vorbereiten: Es gibt schon ein Budget mit 50 €
        Budget vorhanden = budgetMit(50.0);
        doReturn(Optional.of(vorhanden)).when(repo).findById("demo@test.de");
        doReturn(vorhanden).when(repo).save(vorhanden);

        // Ausführen
        Budget budget = service.save(0, "demo@test.de");

        // Prüfen
        assertEquals(0.0, budget.getAmount());
    }

    @Test
    void saveMitNegativemBetragWirftFehler() {
        // Ausführen + Prüfen: Der Service muss einen Fehler werfen und darf nichts speichern
        assertThrows(IllegalArgumentException.class, () -> service.save(-1, "demo@test.de"));
        verify(repo, never()).save(any());
    }

    @Test
    void saveSchreibtNichtInHistorie() {
        // Vorbereiten
        doReturn(Optional.of(budgetMit(50.0))).when(repo).findById("demo@test.de");
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Budget.class));

        // Ausführen: Budget neu setzen ist kein Abzug
        service.save(200.0, "demo@test.de");

        // Prüfen: In der Historie landet nichts
        verify(historieRepo, never()).save(any());
    }

    @Test
    void einkaufZiehtBetragVomBudgetAb() {
        // Vorbereiten
        doReturn(Optional.of(budgetMit(100.0))).when(repo).findById("demo@test.de");
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Budget.class));

        // Ausführen
        Budget budget = service.einkauf(42.8, "demo@test.de");

        // Prüfen: 0.001 Toleranz, weil double nicht exakt rechnet
        assertEquals(57.2, budget.getAmount(), 0.001);
    }

    @Test
    void einkaufDarfBudgetNegativMachen() {
        // Vorbereiten: Es gibt schon ein Budget mit 10 €
        Budget vorhanden = budgetMit(10.0);
        doReturn(Optional.of(vorhanden)).when(repo).findById("demo@test.de");
        doReturn(vorhanden).when(repo).save(vorhanden);

        // Ausführen
        Budget budget = service.einkauf(25.0, "demo@test.de");

        // Prüfen
        assertEquals(-15.0, budget.getAmount(), 0.001);
    }

    @Test
    void einkaufSpeichertEintragInHistorie() {
        // Vorbereiten
        doReturn(Optional.of(budgetMit(100.0))).when(repo).findById("demo@test.de");
        doAnswer(aufruf -> aufruf.getArgument(0)).when(repo).save(any(Budget.class));

        // Ausführen
        service.einkauf(30.0, "demo@test.de");

        // Prüfen: Der Captor fängt den Eintrag ab, den der Service ins Historie-Repo speichert
        ArgumentCaptor<BudgetHistorie> captor = ArgumentCaptor.forClass(BudgetHistorie.class);
        verify(historieRepo).save(captor.capture());
        BudgetHistorie eintrag = captor.getValue();

        assertEquals(30.0, eintrag.getBetrag());
        assertEquals(70.0, eintrag.getRestBudget(), 0.001);
        assertEquals("demo@test.de", eintrag.getOwner());
        assertNotNull(eintrag.getDatum());
    }

    @Test
    void einkaufMitNullOderNegativWirftFehler() {
        // Ausführen + Prüfen: Fehler, und weder Budget noch Historie werden gespeichert
        assertThrows(IllegalArgumentException.class, () -> service.einkauf(0, "demo@test.de"));
        assertThrows(IllegalArgumentException.class, () -> service.einkauf(-5, "demo@test.de"));
        verify(repo, never()).save(any());
        verify(historieRepo, never()).save(any());
    }

    @Test
    void getHistorieHoltHistorieDesOwners() {
        // Vorbereiten: Das Repo hat für demo@test.de zwei Abzüge
        BudgetHistorie neuer = new BudgetHistorie(10.0, 90.0, LocalDateTime.of(2026, 12, 17, 12, 0), "demo@test.de");
        BudgetHistorie alter = new BudgetHistorie(5.0, 100.0, LocalDateTime.of(2026, 12, 16, 12, 0), "demo@test.de");
        doReturn(List.of(neuer, alter)).when(historieRepo).findByOwnerOrderByDatumDesc("demo@test.de");

        // Ausführen
        List<BudgetHistorie> historie = service.getHistorie("demo@test.de");

        // Prüfen
        assertEquals(2, historie.size());
        assertEquals(10.0, historie.get(0).getBetrag());
    }

    @Test
    void getHistorieOhneAbzuegeIstLeer() {
        // Vorbereiten
        doReturn(List.of()).when(historieRepo).findByOwnerOrderByDatumDesc("demo@test.de");

        // Ausführen + Prüfen
        assertTrue(service.getHistorie("demo@test.de").isEmpty());
    }
}