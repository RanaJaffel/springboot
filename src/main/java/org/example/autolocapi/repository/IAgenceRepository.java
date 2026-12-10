
package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Agence;
import org.example.autolocapi.web.dto.dto.ChiffreAffairesDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Keyword 3 : agences ayant un contrat supérieur au montant
    List<Agence>
    findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montant
    );

    // JPQL 2 : chiffre d'affaires par agence
    @Query("""
        SELECT new org.example.autolocapi.web.dto.dto.ChiffreAffairesDTO(
            a.idAgence,
            a.nom,
            SUM(c.montantTotal)
        )
        FROM Agence a
        LEFT JOIN a.vehicules v
        LEFT JOIN v.reservations r
        LEFT JOIN r.contrat c
        GROUP BY a.idAgence, a.nom
        ORDER BY a.idAgence
    """)
    List<ChiffreAffairesDTO> chiffreAffairesParAgence();
}
