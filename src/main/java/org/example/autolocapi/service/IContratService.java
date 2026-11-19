package org.example.autolocapi.service;

import org.example.autolocapi.domain.Contrat;
import org.example.autolocapi.web.dto.dto.ContratResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {

    Contrat create(Contrat contrat);

    Contrat findById(Long id);

    List<Contrat> findAll();

    Contrat update(Long id, Contrat contrat);

    void deleteById(Long id);

    ContratResponseDTO affecterContratAReservation(LocalDate dateSignature,
                                                   LocalDate dateDebut,
                                                   LocalDate dateFin);
}