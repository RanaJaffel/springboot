
package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Keyword 1 : contrats d'un client par nom et prénom
    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(
            String nom, String prenom
    );

    // JPQL 3 : contrats arrivant à échéance
    @Query("""
        SELECT c FROM Contrat c
        JOIN c.reservation r
        WHERE c.valide = true
        AND r.statut = org.example.autolocapi.domain.StatutReservation.CONFIRMEE
        AND r.dateFin BETWEEN :debut AND :fin
        ORDER BY r.dateFin ASC
    """)
    List<Contrat> findContratsEcheance(
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin
    );

    // Ancienne méthode conservée
    List<Contrat> findByReservation_DateFinBetween(
            LocalDate aujourdHui,
            LocalDate dans48Heures
    );
}
