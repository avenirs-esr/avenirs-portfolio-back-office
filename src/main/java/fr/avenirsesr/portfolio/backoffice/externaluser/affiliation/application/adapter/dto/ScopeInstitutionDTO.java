package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(requiredProperties = {"id", "title"})
public record ScopeInstitutionDTO(UUID id, String title) {}
