package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.AddInstitutionAdministratorsRequest;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.DesignateInstitutionAdministratorRequest;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorDTO;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorUserDTO;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionAdministratorApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionAdministratorUserApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("back-office/institutions")
public class InstitutionAdministratorController {

  private final InstitutionAdministratorService institutionAdministratorService;

  @PreAuthorize("hasAuthority('rbac:read')")
  @GetMapping("/{institutionId}/administrators")
  public ResponseEntity<List<InstitutionAdministratorUserDTO>> getInstitutionAdministrators(
      @PathVariable UUID institutionId) {
    log.debug("Received request to get administrators for institution {}", institutionId);
    List<ExternalUser> administrators =
        institutionAdministratorService.getInstitutionAdministrators(institutionId);
    return ResponseEntity.ok(
        administrators.stream().map(InstitutionAdministratorUserApplicationMapper::toDto).toList());
  }

  @PreAuthorize("hasAuthority('rbac:assign')")
  @PostMapping("/{institutionId}/administrators")
  public ResponseEntity<List<InstitutionAdministratorUserDTO>> addInstitutionAdministrators(
      @PathVariable UUID institutionId, @RequestBody AddInstitutionAdministratorsRequest request) {
    log.debug(
        "Received request to add users {} as administrators for institution {}",
        request.externalUserIds(),
        institutionId);

    List<ExternalUser> administrators =
        institutionAdministratorService.addInstitutionAdministrators(
            institutionId, request.externalUserIds());

    return ResponseEntity.ok(
        administrators.stream().map(InstitutionAdministratorUserApplicationMapper::toDto).toList());
  }

  @PreAuthorize("hasAuthority('rbac:assign')")
  @PostMapping("/administrators/{userId}")
  public ResponseEntity<List<InstitutionAdministratorDTO>> designateInstitutionAdministrator(
      @PathVariable UUID userId, @RequestBody DesignateInstitutionAdministratorRequest request) {
    log.debug(
        "Received request to designate user {} as administrator of institutions {}",
        userId,
        request.institutionIds());

    List<Institution> administered =
        institutionAdministratorService.designate(userId, request.institutionIds());

    return ResponseEntity.ok(InstitutionAdministratorApplicationMapper.toDTOs(administered));
  }
}
