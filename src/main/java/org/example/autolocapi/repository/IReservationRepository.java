package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFinAndContratIsNull(
            LocalDate dateDebut, LocalDate dateFin);
}