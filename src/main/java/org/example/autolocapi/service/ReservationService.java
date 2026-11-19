package org.example.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.example.autolocapi.domain.Client;
import org.example.autolocapi.domain.Contrat;
import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.domain.StatutReservation;
import org.example.autolocapi.domain.Vehicule;
import org.example.autolocapi.exception.ResourceNotFoundException;
import org.example.autolocapi.mappers.ContratMapper;
import org.example.autolocapi.mappers.ReservationMapper;
import org.example.autolocapi.repository.IClientRepository;
import org.example.autolocapi.repository.IContratRepository;
import org.example.autolocapi.repository.IReservationRepository;
import org.example.autolocapi.repository.IVehiculeRepository;
import org.example.autolocapi.web.dto.dto.ReservationResponseDTO;
import org.example.autolocapi.web.dto.dto.ReservationWithContratRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;
    private final ContratMapper contratMapper;

    @Override
    public Reservation ajouterReservation(Reservation reservation) {
        if (reservation.getIdReservation() != null) {
            throw new IllegalArgumentException(
                    "L'identifiant doit être null lors de la création."
            );
        }

        verifierDates(reservation);

        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reservation", id)
                );
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation modifierReservation(
            Long id, Reservation reservation) {

        Reservation existante = getReservationById(id);

        verifierDates(reservation);

        existante.setDateDebut(reservation.getDateDebut());
        existante.setDateFin(reservation.getDateFin());
        existante.setStatut(reservation.getStatut());
        existante.setVehicule(reservation.getVehicule());
        existante.setClient(reservation.getClient());
        existante.setContrat(reservation.getContrat());

        return reservationRepository.save(existante);
    }

    @Override
    public void supprimerReservation(Long id) {
        Reservation reservation = getReservationById(id);
        reservationRepository.delete(reservation);
    }

    // ------------------------------------------------------------------
    // Services d'affectation
    // ------------------------------------------------------------------


    @Transactional
    public ReservationResponseDTO affecterReservationAClient(
            Long idReservation, String nom, String prenom) {

        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le prénom du client sont obligatoires.");
        }

        Reservation reservation = getReservationById(idReservation);

        List<Client> clients = clientRepository
                .findByNomIgnoreCaseAndPrenomIgnoreCase(nom.trim(), prenom.trim());

        if (clients.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Client introuvable : " + prenom + " " + nom);
        }
        if (clients.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs clients correspondent à " + prenom + " " + nom
                            + " : affectation ambiguë.");
        }

        reservation.setClient(clients.get(0));

        return reservationMapper.toResponseDTO(
                reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO) {

        if (requestDTO == null
                || requestDTO.getClientId() == null
                || requestDTO.getVehiculeId() == null
                || requestDTO.getContrat() == null) {
            throw new IllegalArgumentException(
                    "Le client, le véhicule et le contrat sont obligatoires.");
        }

        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Client", requestDTO.getClientId()));

        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", requestDTO.getVehiculeId()));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut() != null
                ? requestDTO.getStatut()
                : StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);

        verifierDates(reservation);

        Reservation reservationSauvee = reservationRepository.save(reservation);

        Contrat contrat = contratMapper.toEntity(requestDTO.getContrat());
        contrat.setReservation(reservationSauvee);

        if (contrat.getMontantTotal() == null) {
            contrat.setMontantTotal(ContratCalculator.calculerMontant(
                    vehicule,
                    reservationSauvee.getDateDebut(),
                    reservationSauvee.getDateFin()));
        }

        Contrat contratSauve = contratRepository.save(contrat);
        reservationSauvee.setContrat(contratSauve);

        return reservationMapper.toResponseDTO(reservationSauvee);
    }

    private void verifierDates(Reservation reservation) {
        if (reservation.getDateDebut() != null
                && reservation.getDateFin() != null
                && reservation.getDateFin()
                .isBefore(reservation.getDateDebut())) {

            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être avant la date de début."
            );
        }
    }
}