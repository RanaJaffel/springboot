
package org.example.autolocapi.service;

import org.example.autolocapi.domain.CategorieVehicule;
import org.example.autolocapi.domain.Contrat;
import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.domain.Agence;
import org.example.autolocapi.domain.Vehicule;

import org.example.autolocapi.repository.IContratRepository;
import org.example.autolocapi.repository.IReservationRepository;
import org.example.autolocapi.repository.IAgenceRepository;
import org.example.autolocapi.repository.IVehiculeRepository;
import org.example.autolocapi.repository.IClientRepository;

import org.example.autolocapi.mappers.ContratMapper;
import org.example.autolocapi.mappers.ReservationMapper;
import org.example.autolocapi.mappers.AgenceMapper;
import org.example.autolocapi.mappers.VehiculeMapper;

import org.example.autolocapi.web.dto.dto.*;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RequeteService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;

    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    public RequeteService(
            IContratRepository contratRepository,
            IReservationRepository reservationRepository,
            IAgenceRepository agenceRepository,
            IVehiculeRepository vehiculeRepository,
            IClientRepository clientRepository,
            ContratMapper contratMapper,
            ReservationMapper reservationMapper,
            AgenceMapper agenceMapper,
            VehiculeMapper vehiculeMapper
    ) {
        this.contratRepository = contratRepository;
        this.reservationRepository = reservationRepository;
        this.agenceRepository = agenceRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.clientRepository = clientRepository;
        this.contratMapper = contratMapper;
        this.reservationMapper = reservationMapper;
        this.agenceMapper = agenceMapper;
        this.vehiculeMapper = vehiculeMapper;
    }

    // ==========================
    // KEYWORD 1
    // Contrats par nom et prénom
    // ==========================

    public List<ContratResponseDTO> contratsClient(
            String nom, String prenom) {

        List<Contrat> contrats =
                contratRepository
                        .findByReservation_Client_NomAndReservation_Client_Prenom(
                                nom, prenom
                        );

        return contrats.stream()
                .map(contratMapper::toResponseDTO)
                .toList();
    }

    // ==========================
    // KEYWORD 2
    // Réservations par client,
    // véhicule et période
    // ==========================

    public List<ReservationResponseDTO> reservationsClient(
            Long clientId,
            Long vehiculeId,
            LocalDate debut,
            LocalDate fin) {

        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être supérieure à la date de début"
            );
        }

        List<Reservation> reservations =
                reservationRepository
                        .findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                                clientId, vehiculeId, debut, fin
                        );

        return reservations.stream()
                .map(reservationMapper::toResponseDTO)
                .toList();
    }

    // ==========================
    // KEYWORD 3
    // Agences par montant contrat
    // ==========================

    public List<AgenceResponseDTO> agencesMontant(
            BigDecimal montant) {

        List<Agence> agences =
                agenceRepository
                        .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
                                montant
                        );

        return agences.stream()
                .map(agenceMapper::toResponseDTO)
                .toList();
    }

    // ==========================
    // JPQL 1
    // Véhicules disponibles
    // ==========================

    public List<VehiculeResponseDTO> vehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate debut,
            LocalDate fin) {

        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException(
                    "Période invalide"
            );
        }

        List<Vehicule> vehicules =
                vehiculeRepository.findVehiculesDisponibles(
                        ville, categorie, debut, fin
                );

        return vehicules.stream()
                .map(vehiculeMapper::toResponseDTO)
                .toList();
    }

    // ==========================
    // JPQL 2
    // Chiffre d'affaires agence
    // ==========================

    public List<ChiffreAffairesDTO> chiffreAffaires() {

        return agenceRepository.chiffreAffairesParAgence();
    }

    // ==========================
    // JPQL 3
    // Contrats sous N heures
    // ==========================

    public List<ContratResponseDTO> contratsEcheance(
            int heures) {

        if (heures <= 0) {
            throw new IllegalArgumentException(
                    "Le nombre d'heures doit être positif"
            );
        }

        LocalDateTime maintenant = LocalDateTime.now();

        LocalDate debut;

        if (maintenant.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            debut = maintenant.toLocalDate();
        } else {
            debut = maintenant.toLocalDate().plusDays(1);
        }

        LocalDate fin =
                maintenant.plusHours(heures).toLocalDate();

        if (fin.isBefore(debut)) {
            return List.of();
        }

        List<Contrat> contrats =
                contratRepository.findContratsEcheance(debut, fin);

        return contrats.stream()
                .map(contratMapper::toResponseDTO)
                .toList();
    }

    // ==========================
    // JPQL 4
    // Top 5 clients
    // ==========================

    public List<ClientReservationsDTO> topClients() {

        return clientRepository.topClients(
                PageRequest.of(0, 5)
        );
    }
}
