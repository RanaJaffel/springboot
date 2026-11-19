package org.example.autolocapi.service;

import org.example.autolocapi.domain.Vehicule;
import org.example.autolocapi.web.dto.dto.VehiculeResponseDTO;

import java.util.List;

public interface IVehiculeService {

    Vehicule create(Vehicule vehicule);

    Vehicule findById(Long id);

    List<Vehicule> findAll();

    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);

    VehiculeResponseDTO affecterVehiculeAEquipement(Long idVehicule,
                                                    Long idEquipement);

    VehiculeResponseDTO affecterMaintenanceAvehicule(String description,
                                                     String immatriculation);
}