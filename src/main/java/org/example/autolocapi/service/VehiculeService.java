package org.example.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.example.autolocapi.domain.Equipement;
import org.example.autolocapi.domain.Maintenance;
import org.example.autolocapi.domain.StatutVehicule;
import org.example.autolocapi.domain.Vehicule;
import org.example.autolocapi.exception.ResourceNotFoundException;
import org.example.autolocapi.mappers.VehiculeMapper;
import org.example.autolocapi.repository.IEquipementRepository;
import org.example.autolocapi.repository.IMaintenanceRepository;
import org.example.autolocapi.repository.IVehiculeRepository;
import org.example.autolocapi.web.dto.dto.VehiculeResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeService implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public Vehicule create(Vehicule vehicule) {
        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant");
        }

        verifierVehicule(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule findById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        Vehicule existant = findById(id);

        verifierVehicule(vehicule);

        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        existant.setAgence(vehicule.getAgence());
        existant.setEquipements(vehicule.getEquipements());

        return vehiculeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }

        vehiculeRepository.deleteById(id);
    }

    // ------------------------------------------------------------------
    // Services d'affectation
    // ------------------------------------------------------------------

    @Override
    @Transactional
    public VehiculeResponseDTO affecterVehiculeAEquipement(
            Long idVehicule, Long idEquipement) {

        Vehicule vehicule = findById(idVehicule);

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Equipement", idEquipement));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }

        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));

        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }

        return vehiculeMapper.toResponseDTO(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO affecterMaintenanceAvehicule(
            String description, String immatriculation) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La description de la maintenance est obligatoire");
        }
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire");
        }

        Vehicule vehicule = vehiculeRepository
                .findByImmatriculation(immatriculation.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable avec l'immatriculation "
                                + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description.trim());
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.MAINTENANCE);

        return vehiculeMapper.toResponseDTO(vehiculeRepository.save(vehicule));
    }

    private void verifierVehicule(Vehicule vehicule) {
        BigDecimal tarif = vehicule.getTarifJournalier();

        if (tarif != null && tarif.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le tarif journalier ne peut pas être négatif");
        }
    }
}