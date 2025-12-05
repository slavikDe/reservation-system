package com.example.reservation;

import java.time.LocalDate;

public record Reservation(
        Long _id,
        Long userId,
        Long roomId,
        LocalDate startTime,
        LocalDate endTime,
        ReservationStatus status
) {
}
