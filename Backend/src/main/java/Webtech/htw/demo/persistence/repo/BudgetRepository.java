package Webtech.htw.demo.persistence.repo;

import Webtech.htw.demo.persistence.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

// String statt Long, weil der Primary Key jetzt die E-Mail (owner) ist
public interface BudgetRepository extends JpaRepository<Budget, String> {
}