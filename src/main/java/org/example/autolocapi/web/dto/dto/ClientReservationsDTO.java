
package org.example.autolocapi.web.dto.dto;

public record ClientReservationsDTO(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations
) {}
