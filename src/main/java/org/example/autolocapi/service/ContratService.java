package org.example.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.example.autolocapi.domain.Contrat;
import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.exception.ResourceNotFoundException;
import org.example.autolocapi.mappers.ContratMapper;
import org.example.autolocapi.repository.IContratRepository;
import org.example.autolocapi.repository.IReservationRepository;
import org.example.autolocapi.web.dto.dto.ContratResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratService implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public Contrat create(Contrat contrat) {
        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant");
        }

        verifierMontant(contrat);

        return contratRepository.save(contrat);
    }

    @Override
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id));
    }

    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat contrat) {
        Contrat existant = findById(id);

        verifierMontant(contrat);

        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.getValide());
        existant.setReservation(contrat.getReservation());

        return contratRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }

        contratRepository.deleteById(id);
    }

    // ------------------------------------------------------------------
    // Service d'affectation
    // ------------------------------------------------------------------

    @Override
    @Transactional
    public ContratResponseDTO affecterContratAReservation(
            LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {

        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                    "Les dates de signature, de début et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas précéder la date de début");
        }

        List<Reservation> candidates = reservationRepository
                .findByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin);

        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune réservation sans contrat trouvée du "
                            + dateDebut + " au " + dateFin);
        }
        if (candidates.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs réservations sans contrat correspondent à cette période : "
                            + "affectation ambiguë");
        }

        Reservation reservation = candidates.get(0);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setValide(Boolean.TRUE);
        contrat.setMontantTotal(ContratCalculator.calculerMontant(
                reservation.getVehicule(), dateDebut, dateFin));
        contrat.setReservation(reservation);

        Contrat contratSauve = contratRepository.save(contrat);
        reservation.setContrat(contratSauve);

        return contratMapper.toResponseDTO(contratSauve);
    }

    private void verifierMontant(Contrat contrat) {
        BigDecimal montant = contrat.getMontantTotal();

        if (montant != null && montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le montant total du contrat ne peut pas être négatif");
        }
    }
}