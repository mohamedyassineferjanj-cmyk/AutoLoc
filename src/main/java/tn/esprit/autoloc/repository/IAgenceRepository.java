package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // 4. WHERE ville = ?
    List<Agence> findByVille(String ville);

    // 7. WHERE nom LIKE '%?'
    List<Agence> findByNomEndingWith(String suffixe);

    // ======================= Atelier JPQL =======================

    // 3. Nombre de véhicules de chaque agence : chaque ligne = [idAgence, nom, nbVehicules].
    // LEFT JOIN : une agence sans véhicule apparaît avec 0 (avec JOIN simple, elle disparaîtrait).
    @Query("SELECT a.idAgence, a.nom, COUNT(v) "
         + "FROM Agence a LEFT JOIN a.vehicules v "
         + "GROUP BY a.idAgence, a.nom")
    List<Object[]> countVehiculesByAgence();
}
