package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {

    List<Reservation> findAll();

    Reservation findById(Long id);

    Reservation create(Reservation reservation);

    Reservation update(Long id, Reservation reservation);

    void deleteById(Long id);

    // ----- Activité DTO -----

    List<ReservationResponseDto> getAllReservations();

    List<ReservationResponseDto> getReservationsByClient(Long idClient);

    // ----- Atelier Keyword -----

    List<ReservationResponseDto> findByDateDebutApres(LocalDate date);   // 14

    List<ReservationResponseDto> findByDateFinAvant(LocalDate date);     // 15

    // ----- Atelier JPQL -----

    List<ReservationResponseDto> getReservationsByClientJpql(Long idClient);   // 2
}
