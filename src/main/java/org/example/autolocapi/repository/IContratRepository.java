package org.example.autolocapi.repository;
import org.example.autolocapi.domain.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository <Contrat, Long > {
    List<Contrat> findByReservation_DateFinBetween(LocalDate aujourdHui, LocalDate dans48Heures);
}
