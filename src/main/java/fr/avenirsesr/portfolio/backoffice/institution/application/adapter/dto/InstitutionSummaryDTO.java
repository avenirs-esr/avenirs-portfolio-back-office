package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

@Schema(requiredProperties = {"id", "name", "uai", "type", "createdAt", "updatedAt"})
public record InstitutionSummaryDTO(
    UUID id,
    String name,
    String sigle,
    String uai,
    String siret,
    @Schema(ref = "#/components/schemas/EInstitutionType") EInstitutionType type,
    String parentUAI,
    Instant createdAt,
    Instant updatedAt) {

  public static InstitutionSummaryDTO from(Institution institution) {
    return new InstitutionSummaryDTO(
        institution.getId(),
        institution.getName(),
        institution.getSigle(),
        institution.getUai(),
        institution.getSiret(),
        institution.getType(),
        institution.getParent().map(Institution::getUai).orElse(null),
        institution.getCreatedAt(),
        institution.getUpdatedAt());
  }
}
