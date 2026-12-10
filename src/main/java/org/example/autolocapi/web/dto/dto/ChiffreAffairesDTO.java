
package org.example.autolocapi.web.dto.dto;

import java.math.BigDecimal;

public record ChiffreAffairesDTO(
        Long agenceId,
        String nomAgence,
        BigDecimal chiffreAffaires
) {
}
