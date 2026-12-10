
package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.domain.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    // Keyword 2 : réservations d'un client et d'un véhicule
    // entre deux dates, triées par dateFin décroissante
    List<Reservation>
    findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId,
            Long vehiculeId,
            LocalDate debut,
            LocalDate fin
    );

    // Anciennes méthodes conservées
    List<Reservation> findByDateDebutAndDateFinAndContratIsNull(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<Reservation> findByDateFinLessThanEqualAndStatutNot(
            LocalDate aujourdHui,
            StatutReservation statutReservation
    );
}
