
package org.example.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.example.autolocapi.domain.Contrat;
import org.example.autolocapi.repository.IContratRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    // Tous les jours ouvrables à 07h00
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void verifierContratsProchesEcheance() {

        LocalDate aujourdHui = LocalDate.now();
        LocalDate dans48Heures = aujourdHui.plusDays(2);

        List<Contrat> contrats =
                contratRepository.findByReservation_DateFinBetween(
                        aujourdHui,
                        dans48Heures
                );

        if (contrats.isEmpty()) {
            System.out.println(
                    "Aucun contrat proche de son échéance."
            );
            return;
        }

        System.out.println(
                "Nombre de contrats proches de l'échéance : "
                        + contrats.size()
        );

        for (Contrat contrat : contrats) {
            System.out.println(
                    "ALERTE : Contrat ID = "
                            + contrat.getIdContrat()
                            + " | Date d'échéance = "
                            + contrat.getReservation().getDateFin()
            );
        }
    }
}
