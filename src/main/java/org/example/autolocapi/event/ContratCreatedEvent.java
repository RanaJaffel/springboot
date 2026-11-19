package org.example.autolocapi.event;

import java.math.BigDecimal;

public record ContratCreatedEvent(
        Long idContrat,
        BigDecimal montantTotal
) {}