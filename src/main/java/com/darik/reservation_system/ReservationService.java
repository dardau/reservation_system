package com.darik.reservation_system;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    // Вспомогательный метод — переводит Entity в Reservation
    private Reservation toDomainReservation(ReservationEntity entity) {
        return new Reservation(
                entity.getId(),
                entity.getUserId(),
                entity.getRoomId(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getStatus()
        );
    }

    public Reservation getReservationById(Long id) {
        ReservationEntity reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Not found reservation by id = " + id
                ));
        return toDomainReservation(reservationEntity);
    }

    public List<Reservation> findAllReservation() {
        return repository.findAll().stream()
                .map(this::toDomainReservation)
                .toList();
    }

    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.getId() != null) {
            throw new IllegalArgumentException("Id should be empty");
        }

        ReservationEntity entity = new ReservationEntity();
        entity.setUserId(reservationToCreate.getUserId());
        entity.setRoomId(reservationToCreate.getRoomId());
        entity.setStartDate(reservationToCreate.getStartDate());
        entity.setEndDate(reservationToCreate.getEndDate());
        entity.setStatus(ReservationStatus.PENDING);

        return toDomainReservation(repository.save(entity));
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        ReservationEntity reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Not found reservation by id = " + id
                ));

        if (reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot modify reservation: status=" + reservationEntity.getStatus());
        }

        var reservation = new ReservationEntity();
        reservation.setId(reservationEntity.getId());
        reservation.setUserId(reservationToUpdate.getUserId());
        reservation.setRoomId(reservationToUpdate.getRoomId());
        reservation.setStartDate(reservationToUpdate.getStartDate());
        reservation.setEndDate(reservationToUpdate.getEndDate());
        reservation.setStatus(ReservationStatus.PENDING);

        var updatedReservation = repository.save(reservation);
        return toDomainReservation(updatedReservation);
    }

    public void deleteReservation(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Not found reservation by id = " + id);
        }
        repository.deleteById(id);
    }

    public Reservation approveReservation(Long id) {
        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Not found reservation by id = " + id
                ));

        if (entity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot approve reservation: status=" + entity.getStatus());
        }

        entity.setStatus(ReservationStatus.APPROVED);
        return toDomainReservation(repository.save(entity));
    }
}