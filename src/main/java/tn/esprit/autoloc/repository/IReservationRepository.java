package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // @EntityGraph : charge client et véhicule dans la MÊME requête (jointure),
    // au lieu d'une requête supplémentaire par réservation (problème N+1)
    @Override
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findAll();

    // Requête dérivée : WHERE reservation.client_id = ?
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByClient_IdClient(Long idClient);

    // ---------- Atelier Keyword, Partie V : dates ----------

    // 14. WHERE date_debut > ?
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // 15. WHERE date_fin < ?
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByDateFinBefore(LocalDate date);

    // ======================= Atelier JPQL =======================

    // 2. Réservations d'un client.
    // JOIN FETCH charge client et véhicule dans la même requête (pas de requête par réservation).
    // LEFT : une réservation sans véhicule reste dans le résultat.
    @Query("SELECT r FROM Reservation r "
         + "JOIN FETCH r.client c "
         + "LEFT JOIN FETCH r.vehicule "
         + "WHERE c.idClient = :idClient")
    List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);
}
