package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Maintenance;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceRepository extends JpaRepository<Maintenance, Long> {

    // 16. WHERE date_fin BETWEEN ? AND ?   (bornes incluses)
    List<Maintenance> findByDateFinBetween(LocalDate debut, LocalDate fin);
}
