package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(requiredProperties = {"externalUserId", "firstName", "lastName", "email"})
public record InstitutionAdministratorUserDTO(
    UUID externalUserId, String firstName, String lastName, String email) {}
