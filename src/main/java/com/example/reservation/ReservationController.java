package com.example.reservation;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private final ReservationService reservationService;

    private final Logger log = LoggerFactory.getLogger(ReservationController.class);

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        log.info("Getting reservation with id {}", id);
        var searched = reservationService.getReservationById(id);
        if(searched != null) {
            return ResponseEntity.ok()
                    .body(reservationService.getReservationById(id));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("")
    ResponseEntity<List<Reservation>> getAllReservations() {
        log.info("Getting all reservations");
        return ResponseEntity.ok()
                .body(reservationService.findAllReservations());
    }

    @PostMapping("")
    @Valid
    ResponseEntity<Reservation> createReservation(@RequestBody Reservation reservation) {
        log.info("Creating reservation {}", reservation);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(reservation));

    }

    @PutMapping("/{id}")
    @Valid
    ResponseEntity<Reservation> updateReservation(@PathVariable Long id, @RequestBody Reservation reservationBody) {
        log.info("Updating reservation {}", id);
        var updated = reservationService.updateReservation(id, reservationBody);
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }

    @DeleteMapping("/{id}/cancle")
    ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        log.info("Deleting reservation {}", id);
        reservationService.cancelReservation(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(@PathVariable Long id) {
        log.info("Approving reservation {}", id);
        var reservation = reservationService.approveReservation(id);
        return ResponseEntity.status(HttpStatus.OK).body(reservation);
    }
}
