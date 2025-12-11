package com.example.reservation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Transient;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    ReservationService(ReservationRepository reservationRepository) {
        this.repository = reservationRepository;
    }

    public Reservation getReservationById(Long id) {
        ReservationEntity reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation by id " + id));
        return extractReservation(reservationEntity);
    }

    public List<Reservation> findAllReservations() {
        return repository.findAll().stream()
                .map(this::extractReservation)
                .toList();
    }

    public Reservation createReservation(Reservation reservation) {
        if (reservation.id() != null) {
            throw new IllegalStateException("New reservation should be without id, but get " + reservation.id());
        }
        if (reservation.status() != null)
            throw new IllegalArgumentException("Status should be empty");

        var entityToSave = new ReservationEntity(
                null,
                reservation.userId(),
                reservation.roomId(),
                reservation.startTime(),
                reservation.endTime(),
                ReservationStatus.PENDING
        );

        var savedEntity = repository.save(entityToSave);
        return extractReservation(savedEntity);
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation with id " + id));

        if(reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot modify reservation: status=" + reservationEntity.getStatus());
        }

        var reservationToSave = new ReservationEntity(
                reservationEntity.getId(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startTime(),
                reservationToUpdate.endTime(),
                ReservationStatus.PENDING
        );

        var saved = repository.save(reservationToSave);
        return extractReservation(saved);
    }

    @Transactional
    public void cancelReservation(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Not found reservation with id " + id);
        }
        repository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("Successfully canceled reservation: id={}", id);
    }

    public Reservation approveReservation(Long id) {
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation with id " + id));

        if (reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot approve reservation: status " + reservationEntity.getStatus());
        }

        var isConflict = isReservationConflict(reservationEntity);

        if (isConflict){
            throw new IllegalStateException("Cannot approve reservation because of conflict");
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return extractReservation(reservationEntity);
    }

    private boolean isReservationConflict(ReservationEntity reservationToVerify) {
        List<ReservationEntity> allReservations = repository.findAll();
        for (ReservationEntity existingReserve : allReservations) {
            if(reservationToVerify.getId().equals(existingReserve.getId())) {
                continue;
            }
            if(!reservationToVerify.getRoomId().equals(existingReserve.getRoomId())) {
                continue;
            }
            if(!existingReserve.getStatus().equals(ReservationStatus.APPROVED)) {
                continue;
            }
            if(reservationToVerify.getStartTime().isBefore(existingReserve.getEndTime())
                && existingReserve.getStartTime().isBefore(reservationToVerify.getEndTime())) {
                return true;
            }
        }
        return false;
    }

    private Reservation extractReservation(ReservationEntity entity) {
        return new Reservation(
                entity.getId(),
                entity.getUserId(),
                entity.getRoomId(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getStatus()
        );
    }
}

