
package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Client;
import org.example.autolocapi.web.dto.dto.ClientReservationsDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    // Ancienne méthode conservée
    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(
            String nom, String prenom
    );

    // JPQL 4 : top 5 clients par nombre de réservations
    @Query("""
        SELECT new org.example.autolocapi.web.dto.dto.ClientReservationsDTO(
            c.idClient,
            c.nom,
            c.prenom,
            COUNT(r)
        )
        FROM Client c
        JOIN c.reservations r
        GROUP BY c.idClient, c.nom, c.prenom
        ORDER BY COUNT(r) DESC, c.idClient ASC
    """)
    List<ClientReservationsDTO> topClients(Pageable pageable);
}
