package org.example.autolocapi.service;

import org.example.autolocapi.domain.Reservation;
import org.example.autolocapi.web.dto.dto.ReservationResponseDTO;
import org.example.autolocapi.web.dto.dto.ReservationWithContratRequestDTO;

import java.util.List;

public interface IReservationService {

    Reservation ajouterReservation(Reservation reservation);

    Reservation getReservationById(Long id);

    List<Reservation> getAllReservations();

    Reservation modifierReservation(Long id, Reservation reservation);

    void supprimerReservation(Long id);

    ReservationResponseDTO affecterReservationAClient(Long idReservation,
                                                      String nom,
                                                      String prenom);

    ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO);
}