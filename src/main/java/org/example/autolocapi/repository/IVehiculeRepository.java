
package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Vehicule;
import org.example.autolocapi.domain.CategorieVehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // Ancienne méthode conservée
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // JPQL 1 : véhicules disponibles pour une ville,
    // catégorie et période données
    @Query("""
        SELECT v FROM Vehicule v
        WHERE LOWER(v.agence.ville) = LOWER(:ville)
        AND v.categorie = :categorie
        AND v.statut = org.example.autolocapi.domain.StatutVehicule.DISPONIBLE
        AND NOT EXISTS (
            SELECT r.idReservation
            FROM Reservation r
            WHERE r.vehicule = v
            AND (r.statut IS NULL OR
                 r.statut <> org.example.autolocapi.domain.StatutReservation.ANNULEE)
            AND r.dateDebut <= :fin
            AND r.dateFin >= :debut
        )
        ORDER BY v.idVehicule
    """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin
    );
}
