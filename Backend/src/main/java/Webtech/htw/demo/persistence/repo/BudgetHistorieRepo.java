package Webtech.htw.demo.persistence.repo;

import Webtech.htw.demo.persistence.entity.BudgetHistorie;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BudgetHistorieRepo extends CrudRepository<BudgetHistorie, Long> {

    // Spring baut die Abfrage aus dem Methodennamen: nur Einträge dieses Nutzers, neueste zuerst
    List<BudgetHistorie> findByOwnerOrderByDatumDesc(String owner);
}