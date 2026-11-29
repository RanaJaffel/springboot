
package org.example.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.domain.StatutReservation;
import org.example.autolocapi.domain.StatutVehicule;
import org.example.autolocapi.domain.Vehicule;
import org.example.autolocapi.repository.IReservationRepository;
import org.example.autolocapi.repository.IVehiculeRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    // Exécution tous les jours à 01h00
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void terminerLocationsExpirees() {

        LocalDate aujourdHui = LocalDate.now();

        // Récupérer les réservations dont la date de fin
        // est arrivée et qui ne sont pas encore terminées.
        List<Reservation> reservations =
                reservationRepository
                        .findByDateFinLessThanEqualAndStatutNot(
                                aujourdHui,
                                StatutReservation.TERMINEE
                        );

        for (Reservation reservation : reservations) {

            // Terminer la réservation
            reservation.setStatut(StatutReservation.TERMINEE);

            // Rendre le véhicule disponible
            Vehicule vehicule = reservation.getVehicule();

            if (vehicule != null
                    && vehicule.getStatut() == StatutVehicule.LOUE) {

                vehicule.setStatut(StatutVehicule.DISPONIBLE);

                vehiculeRepository.save(vehicule);
            }

            reservationRepository.save(reservation);

            System.out.println(
                    "Location terminée : "
                            + reservation.getIdReservation()
            );

            System.out.println(
                    "Véhicule disponible : "
                            + (vehicule != null
                            ? vehicule.getImmatriculation()
                            : "Aucun véhicule")
            );
        }

        System.out.println(
                "Vérification des locations terminée."
        );
    }
}
