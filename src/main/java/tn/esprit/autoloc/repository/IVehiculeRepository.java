package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Atelier Keyword : uniquement des méthodes dérivées (aucune @Query, aucun SQL natif).
 * Spring Data lit le NOM de la méthode et génère la requête au démarrage.
 */
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ---------- Partie I : recherches simples (égalité) ----------

    // 1. WHERE marque = ?
    List<Vehicule> findByMarque(String marque);

    // 2. WHERE categorie = ?
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // 3. WHERE statut = ?   (appelée avec StatutVehicule.DISPONIBLE dans le service)
    List<Vehicule> findByStatut(StatutVehicule statut);

    // ---------- Partie II : recherches partielles ----------

    // 5. WHERE UPPER(marque) LIKE UPPER('%?%')   (Containing + IgnoreCase : "cit" trouve "Citroen")
    List<Vehicule> findByMarqueContainingIgnoreCase(String fragment);

    // 6. WHERE modele LIKE '?%'
    List<Vehicule> findByModeleStartingWith(String prefixe);

    // ---------- Partie III : comparaisons numériques ----------

    // 8. WHERE tarif_journalier > ?
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    // 9. WHERE tarif_journalier < ?
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    // 10. WHERE tarif_journalier >= ?
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    // ---------- Partie IV : combinaison de critères ----------

    // 11. WHERE marque = ? AND statut = ?
    List<Vehicule> findByMarqueAndStatut(String marque, StatutVehicule statut);

    // 12. WHERE categorie = ? OR categorie = ?
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);

    // 13. WHERE marque = ? AND tarif_journalier < ?
    List<Vehicule> findByMarqueAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    // ---------- Partie VI : tri ----------

    // 17. WHERE statut = ? ORDER BY tarif_journalier ASC
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    // 18. ORDER BY tarif_journalier DESC   ("All" + "By" vide : pas de condition WHERE)
    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    // ======================= Atelier JPQL =======================
    // JPQL : on interroge les ENTITÉS et leurs attributs Java (v.agence.idAgence),
    // pas les tables et colonnes SQL (vehicule.agence_id).

    // 1. Véhicules d'une agence donnée, renvoyés en DTO.
    // "SELECT new" : JPQL appelle le constructeur de VehiculeDto pour chaque ligne.
    // - le nom de la classe doit être COMPLET (avec le package) ;
    // - l'ordre (marque, immatriculation, modele) doit être celui du constructeur.
    // Avantage : seules ces 3 colonnes sont lues en base, pas tout le véhicule.
    @Query("SELECT new tn.esprit.autoloc.web.dto.VehiculeDto(v.marque, v.immatriculation, v.modele) "
            + "FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
    List<VehiculeDto> getVehiculesByAgence(@Param("idAgence") Long idAgence);
}