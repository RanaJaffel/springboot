package org.example.autolocapi.repository;

import org.example.autolocapi.domain.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);
}