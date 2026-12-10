
package org.example.autolocapi.web.controller;

import org.example.autolocapi.domain.CategorieVehicule;
import org.example.autolocapi.service.RequeteService;
import org.example.autolocapi.web.dto.dto.*;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/requetes")
public class RequeteController {

    private final RequeteService requeteService;

    public RequeteController(RequeteService requeteService) {
        this.requeteService = requeteService;
    }

    // ==========================
    // KEYWORD 1
    // ==========================

    @GetMapping("/keyword/contrats-client")
    public List<ContratResponseDTO> contratsClient(
            @RequestParam String nom,
            @RequestParam String prenom) {

        return requeteService.contratsClient(nom, prenom);
    }

    // ==========================
    // KEYWORD 2
    // ==========================

    @GetMapping("/keyword/reservations-client-vehicule")
    public List<ReservationResponseDTO> reservationsClient(
            @RequestParam Long clientId,
            @RequestParam Long vehiculeId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return requeteService.reservationsClient(
                clientId, vehiculeId, debut, fin
        );
    }

    // ==========================
    // KEYWORD 3
    // ==========================

    @GetMapping("/keyword/agences-montant")
    public List<AgenceResponseDTO> agencesMontant(
            @RequestParam BigDecimal montant) {

        return requeteService.agencesMontant(montant);
    }

    // ==========================
    // JPQL 1
    // ==========================

    @GetMapping("/jpql/vehicules-disponibles")
    public List<VehiculeResponseDTO> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate debut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin) {

        return requeteService.vehiculesDisponibles(
                ville, categorie, debut, fin
        );
    }

    // ==========================
    // JPQL 2
    // ==========================

    @GetMapping("/jpql/chiffre-affaires")
    public List<ChiffreAffairesDTO> chiffreAffaires() {

        return requeteService.chiffreAffaires();
    }

    // ==========================
    // JPQL 3
    // ==========================

    @GetMapping("/jpql/contrats-echeance")
    public List<ContratResponseDTO> contratsEcheance(
            @RequestParam int heures) {

        return requeteService.contratsEcheance(heures);
    }

    // ==========================
    // JPQL 4
    // ==========================

    @GetMapping("/jpql/top-clients")
    public List<ClientReservationsDTO> topClients() {

        return requeteService.topClients();
    }
}
