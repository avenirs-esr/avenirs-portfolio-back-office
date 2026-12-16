package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.input.ExternalUserService;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.DesignateInstitutionAdministratorRequest;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorDTO;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorUserDTO;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionAdministratorApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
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
  private final ExternalUserService externalUserService;

  @PreAuthorize("hasAuthority('rbac:read')")
  @GetMapping("/{institutionId}/administrators")
  public ResponseEntity<List<InstitutionAdministratorUserDTO>> getInstitutionAdministrators(
      @PathVariable UUID institutionId) {
    log.debug("Received request to get administrators for institution {}", institutionId);
    List<InstitutionAdministrator> administrators =
        institutionAdministratorService.getInstitutionAdministrators(institutionId);
    List<UUID> userIds =
        administrators.stream()
            .map(InstitutionAdministrator::getExternalUserId)
            .distinct()
            .toList();
    Map<UUID, ExternalUser> users =
        externalUserService.getByIds(userIds).stream()
            .collect(Collectors.toMap(ExternalUser::getId, Function.identity()));
    return ResponseEntity.ok(
        administrators.stream()
            .map(
                administrator -> {
                  ExternalUser user = users.get(administrator.getExternalUserId());
                  if (user == null) {
                    throw new ExternalUserNotFoundException();
                  }
                  return InstitutionAdministratorApplicationMapper.toUserDto(user);
                })
            .toList());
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
