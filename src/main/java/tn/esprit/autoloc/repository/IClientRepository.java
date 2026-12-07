package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    // ======================= Atelier JPQL =======================

    // 4. Nombre de réservations de chaque client : chaque ligne = [idClient, nom, prenom, nbReservations].
    // LEFT JOIN : un client sans réservation apparaît avec 0.
    @Query("SELECT c.idClient, c.nom, c.prenom, COUNT(r) "
         + "FROM Client c LEFT JOIN c.reservations r "
         + "GROUP BY c.idClient, c.nom, c.prenom")
    List<Object[]> countReservationsByClient();
}
