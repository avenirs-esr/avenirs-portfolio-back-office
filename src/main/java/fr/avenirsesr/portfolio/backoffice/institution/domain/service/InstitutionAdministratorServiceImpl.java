package fr.avenirsesr.portfolio.backoffice.institution.domain.service;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.ExternalUserNotStaffException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionAdministratorRoleGrantException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotPrimaryException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionAdministratorRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.input.service.LoggedInExternalUserService;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client.AvenirsSecurityClient;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.error.domain.exception.FieldValidationException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.security.domain.exception.UserNotAuthorizedException;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import fr.avenirsesr.portfolio.common.validation.domain.utils.FieldValidationUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class InstitutionAdministratorServiceImpl implements InstitutionAdministratorService {

  private final InstitutionAdministratorRepository institutionAdministratorRepository;
  private final InstitutionRepository institutionRepository;
  private final ExternalUserRepository externalUserRepository;
  private final LoggedInExternalUserService loggedInExternalUserService;
  private final AvenirsSecurityClient avenirsSecurityClient;

  @Override
  public List<ExternalUser> getInstitutionAdministrators(UUID institutionId) {
    FieldValidationUtils.requireNotNull("institutionId", institutionId);
    institutionRepository.findById(institutionId).orElseThrow(InstitutionNotFoundException::new);

    List<InstitutionAdministrator> administrators =
        institutionAdministratorRepository.findByInstitution(institutionId);
    List<UUID> userIds =
        administrators.stream()
            .map(InstitutionAdministrator::getExternalUserId)
            .distinct()
            .toList();
    Map<UUID, ExternalUser> users =
        externalUserRepository.findAllById(userIds).stream()
            .collect(Collectors.toMap(ExternalUser::getId, Function.identity()));
    return administrators.stream()
        .map(
            administrator -> {
              ExternalUser user = users.get(administrator.getExternalUserId());
              if (user == null) {
                throw new ExternalUserNotFoundException();
              }
              return user;
            })
        .toList();
  }

  @Override
  public List<ExternalUser> addInstitutionAdministrators(
      UUID institutionId, List<UUID> externalUserIds) {
    FieldValidationUtils.requireNotNull("institutionId", institutionId);
    FieldValidationUtils.requireNotNull("externalUserIds", externalUserIds);

    if (externalUserIds.isEmpty()) {
      throw new FieldValidationException(EErrorCode.NOT_BLANK, "externalUserIds");
    }

    UUID createdBy = loggedInExternalUserService.getLoggedInExternalUser().getId();

    List<UUID> distinctIds = externalUserIds.stream().distinct().toList();

    List<Institution> institutions = resolvePrimaryInstitution(List.of(institutionId));

    List<ExternalUser> users = externalUserRepository.findAllById(distinctIds);
    if (users.size() != distinctIds.size()) {
      throw new ExternalUserNotFoundException();
    }

    users.forEach(this::requireStaff);

    List<ExternalUser> designatedUsers = new ArrayList<>();

    for (ExternalUser user : users) {
      UUID userId = user.getId();

      List<UUID> existingInstitutionIds =
          institutionAdministratorRepository.findInstitutionIdsByUser(userId);
      boolean firstDesignation = existingInstitutionIds.isEmpty();

      if (firstDesignation) {
        grantAdminRole(user);
      }

      persistMissingDesignations(
          userId, institutions, createdBy, new HashSet<>(existingInstitutionIds));
      designatedUsers.add(user);
    }

    return designatedUsers;
  }

  @Override
  public List<Institution> designate(UUID userId, List<UUID> institutionIds) {
    FieldValidationUtils.requireNotNull("userId", userId);
    FieldValidationUtils.requireNotNull("institutionIds", institutionIds);

    if (institutionIds.isEmpty()) {
      throw new FieldValidationException(EErrorCode.INSTITUTION_ID_NULL);
    }

    List<UUID> distinctIds = institutionIds.stream().distinct().toList();

    ExternalUser user =
        externalUserRepository.findById(userId).orElseThrow(ExternalUserNotFoundException::new);

    requireStaff(user);

    List<UUID> existingInstitutionIds =
        institutionAdministratorRepository.findInstitutionIdsByUser(userId);

    boolean firstDesignation = existingInstitutionIds.isEmpty();

    List<Institution> institutions = resolvePrimaryInstitution(distinctIds);

    UUID createdBy = loggedInExternalUserService.getLoggedInExternalUser().getId();

    Set<UUID> assignedInstitutionIds = new HashSet<>(existingInstitutionIds);

    if (firstDesignation) {
      grantAdminRole(user);
    }

    List<Institution> newlyDesignated =
        persistMissingDesignations(userId, institutions, createdBy, assignedInstitutionIds);

    List<UUID> administeredIds =
        Stream.concat(
                existingInstitutionIds.stream(), newlyDesignated.stream().map(Institution::getId))
            .distinct()
            .toList();
    return administeredInstitutions(administeredIds);
  }

  @Override
  public List<UUID> administeredInstitutionIds() {
    return administeredInstitutionIds(
        loggedInExternalUserService.getLoggedInExternalUser().getId());
  }

  @Override
  public List<UUID> administeredInstitutionIds(String eppn) {
    return administeredInstitutionIds(
        externalUserRepository
            .findByEppn(eppn)
            .orElseThrow(ExternalUserNotFoundException::new)
            .getId());
  }

  private List<UUID> administeredInstitutionIds(UUID userId) {
    Set<UUID> accessibleIds =
        new LinkedHashSet<>(institutionAdministratorRepository.findInstitutionIdsByUser(userId));

    if (accessibleIds.isEmpty()) {
      return List.of();
    }

    List<UUID> currentLevelIds = List.copyOf(accessibleIds);

    while (!currentLevelIds.isEmpty()) {
      currentLevelIds =
          institutionRepository.findAllByParentIds(currentLevelIds).stream()
              .map(Institution::getId)
              .filter(accessibleIds::add)
              .toList();
    }

    return List.copyOf(accessibleIds);
  }

  @Override
  public void requireAdministered(List<UUID> institutionIds) {
    Set<UUID> scope = new HashSet<>(administeredInstitutionIds());
    if (scope.isEmpty() || !scope.containsAll(institutionIds)) {
      throw new UserNotAuthorizedException();
    }
  }

  private void requireStaff(ExternalUser user) {
    if (!user.getCategories().contains(EUserCategory.STAFF)) {
      log.warn(
          "User {} is not STAFF and cannot be designated as institution administrator",
          user.getId());
      throw new ExternalUserNotStaffException();
    }
  }

  private List<Institution> resolvePrimaryInstitution(List<UUID> institutionIds) {
    List<Institution> institutions = institutionRepository.findAllById(institutionIds);

    if (institutions.size() != institutionIds.size()) {
      throw new InstitutionNotFoundException();
    }

    if (!institutions.stream()
        .allMatch(institution -> institution.getType() == EInstitutionType.PRIMARY)) {
      log.warn("Some institutions are not PRIMARY and cannot have an administrator");
      throw new InstitutionNotPrimaryException();
    }

    return institutions;
  }

  private List<Institution> persistMissingDesignations(
      UUID userId,
      List<Institution> institutions,
      UUID createdBy,
      Set<UUID> existingInstitutionIds) {
    List<Institution> toDesignate =
        institutions.stream()
            .filter(institution -> !existingInstitutionIds.contains(institution.getId()))
            .toList();

    toDesignate.forEach(
        institution ->
            institutionAdministratorRepository.save(
                InstitutionAdministrator.create(userId, institution, createdBy)));

    return toDesignate;
  }

  private void grantAdminRole(ExternalUser user) {
    try {
      avenirsSecurityClient.grantAdminRole(user.getEppn());
      log.info("Granted the administrator role to user {}", user.getId());
    } catch (RuntimeException e) {
      log.error(
          "Failed to grant the administrator role to user {} removing the designation created in"
              + " this operation",
          user.getId(),
          e);
      throw new InstitutionAdministratorRoleGrantException();
    }
  }

  private List<Institution> administeredInstitutions(List<UUID> institutionIds) {
    return institutionRepository.findAllById(institutionIds);
  }
}
