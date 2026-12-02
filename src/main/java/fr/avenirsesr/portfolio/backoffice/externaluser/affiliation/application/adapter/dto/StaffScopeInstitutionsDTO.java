package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(requiredProperties = {"primary", "secondary"})
public record StaffScopeInstitutionsDTO(
    List<ScopeInstitutionDTO> primary, List<ScopeInstitutionDTO> secondary) {}
