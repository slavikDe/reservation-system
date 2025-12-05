package com.example.reservation;

import org.springframework.stereotype.Service;
import tools.jackson.databind.cfg.MapperBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReservationService {

    private HashMap<Long, Reservation> reservationsMap;
    private final AtomicLong idCounter;

    ReservationService(MapperBuilder mapperBuilder) {
        reservationsMap = new HashMap<>();
        idCounter = new AtomicLong();
    }

    public Reservation getReservationById(Long id) {
        return reservationsMap.get(id);
    }

    public List<Reservation> findAllReservations() {
        return reservationsMap.values().stream().toList();
    }

    public Reservation createReservation(Reservation reservation) {
        if (reservation._id() != null) {
            throw new NoSuchElementException("Reservation with that id " + reservation._id() + " already exists");
        }
        if (reservation.status() != ReservationStatus.PENDING)
            throw new IllegalArgumentException("New reservation cant have status " + ReservationStatus.PENDING);

        var createdReservation = new Reservation(
                idCounter.getAndIncrement(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startTime(),
                reservation.endTime(),
                ReservationStatus.PENDING
        );
        reservationsMap.put(createdReservation._id(), createdReservation);
        return createdReservation;
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        if (!reservationsMap.containsKey(id)) {
            throw new NoSuchElementException("Reservation with id " + id + " does not exist");
        }
        var reservation = reservationsMap.get(id);
        var updatedReservation = new Reservation(
                reservation._id(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startTime(),
                reservationToUpdate.endTime(),
                reservationToUpdate.status()
        );
        reservationsMap.put(reservation._id(), updatedReservation);
        return updatedReservation;
    }

    public void deleteReservation(Long id) {
        if (!reservationsMap.containsKey(id)) {
            throw new NoSuchElementException("Reservation with id " + id + " does not exist");
        }
        reservationsMap.remove(id);
    }

    public Reservation approveReservation(Long id) {
        if (!reservationsMap.containsKey(id)) {
            throw new NoSuchElementException("Reservation with id " + id + " does not exist");
        }
        var reservation = reservationsMap.get(id);
        if (reservation.status() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot approve reservation: status " + reservation.status());
        }
        if (isReservationConflict(reservation)) {
            throw new IllegalStateException("Cannot approve reservation because of conflict");
        }
        var approvedReservation = new Reservation(
                reservation._id(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startTime(),
                reservation.endTime(),
                ReservationStatus.PENDING
        );
        reservationsMap.put(reservation._id(), approvedReservation);
        return approvedReservation;
    }

    private boolean isReservationConflict(Reservation reservationToVerify) {
        for (Reservation existingReserve : reservationsMap.values()) {
            if(reservationToVerify._id().equals(existingReserve._id())) {
                continue;
            }
            if(!reservationToVerify.roomId().equals(existingReserve.roomId())) {
                continue;
            }
            if(!existingReserve.status().equals(ReservationStatus.APPROVED)) {
                continue;
            }
            if(reservationToVerify.startTime().isBefore(existingReserve.endTime())
                && existingReserve.startTime().isBefore(reservationToVerify.endTime())) {
                return true;
            }
        }
        return false;
    }


}



































