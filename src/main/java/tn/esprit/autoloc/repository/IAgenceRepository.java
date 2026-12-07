package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // 4. WHERE ville = ?
    List<Agence> findByVille(String ville);

    // 7. WHERE nom LIKE '%?'
    List<Agence> findByNomEndingWith(String suffixe);
}
