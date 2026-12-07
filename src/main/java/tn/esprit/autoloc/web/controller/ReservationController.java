package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    // Activité DTO : liste "à plat" avec les infos essentielles du client et du véhicule
    @GetMapping
    public List<ReservationResponseDto> getAllReservations() {
        return reservationService.getAllReservations();
    }

    // Activité DTO : réservations d'un client (404 si le client n'existe pas)
    @GetMapping("/client/{idClient}")
    public List<ReservationResponseDto> getReservationsByClient(@PathVariable("idClient") Long idClient) {
        return reservationService.getReservationsByClient(idClient);
    }

    @GetMapping("/{id}")
    public Reservation findById(@PathVariable("id") Long id) {
        return reservationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation create(@RequestBody Reservation reservation) {
        return reservationService.create(reservation);
    }

    @PutMapping("/{id}")
    public Reservation update(@PathVariable("id") Long id, @RequestBody Reservation reservation) {
        return reservationService.update(id, reservation);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) {
        reservationService.deleteById(id);
    }

    // ======================= Atelier Keyword =======================

    // 14. GET /api/reservations/recherche/debut-apres?date=2026-12-05
    @GetMapping("/recherche/debut-apres")
    public List<ReservationResponseDto> findByDateDebutApres(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.findByDateDebutApres(date);
    }

    // 15. GET /api/reservations/recherche/fin-avant?date=2026-12-08
    @GetMapping("/recherche/fin-avant")
    public List<ReservationResponseDto> findByDateFinAvant(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.findByDateFinAvant(date);
    }

    // ======================= Atelier JPQL =======================

    // 2. GET /api/reservations/jpql/client/1
    @GetMapping("/jpql/client/{idClient}")
    public List<ReservationResponseDto> getReservationsByClientJpql(@PathVariable("idClient") Long idClient) {
        return reservationService.getReservationsByClientJpql(idClient);
    }
}
