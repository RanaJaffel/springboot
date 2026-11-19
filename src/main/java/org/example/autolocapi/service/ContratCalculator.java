package org.example.autolocapi.service;

import org.example.autolocapi.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class ContratCalculator {

    private ContratCalculator() {
    }

    public static BigDecimal calculerMontant(Vehicule vehicule,
                                             LocalDate dateDebut,
                                             LocalDate dateFin) {
        if (vehicule == null
                || vehicule.getTarifJournalier() == null
                || dateDebut == null
                || dateFin == null) {
            return BigDecimal.ZERO;
        }

        long nbJours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
        return vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(nbJours));
    }
}