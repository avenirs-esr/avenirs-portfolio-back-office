package fr.avenirsesr.portfolio.backoffice.institution.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalSource;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.ExternalUserNotStaffException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionAdministratorRoleGrantException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotPrimaryException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionAdministratorRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.input.service.LoggedInExternalUserService;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client.AvenirsSecurityClient;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.error.domain.exception.FieldValidationException;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class InstitutionAdministratorServiceImplTest {

  @Mock private InstitutionAdministratorRepository institutionAdministratorRepository;
  @Mock private InstitutionRepository institutionRepository;
  @Mock private ExternalUserRepository externalUserRepository;
  @Mock private LoggedInExternalUserService loggedInExternalUserService;
  @Mock private AvenirsSecurityClient roleGranter;

  @InjectMocks private InstitutionAdministratorServiceImpl service;

  private static ExternalUser staffUser() {
    return externalUser(Set.of(EUserCategory.STAFF));
  }

  private static ExternalUser studentUser() {
    return externalUser(Set.of(EUserCategory.STUDENT));
  }

  private static ExternalUser externalUser(Set<EUserCategory> categories) {
    return ExternalUser.create(
        "ethan.perrin@university.com",
        "TEACH-EP-09",
        EExternalSource.BACK_OFFICE,
        "0350001A",
        categories,
        "ethan.perrin@university.com",
        "Ethan",
        "Perrin",
        EUserStatus.ACTIVE);
  }

  private static Institution primaryInstitution(UUID id) {
    return institution(id, EInstitutionType.PRIMARY);
  }

  private static Institution secondaryInstitution(UUID id) {
    return institution(id, EInstitutionType.SECONDARY);
  }

  private static Institution institution(UUID id, EInstitutionType type) {
    return Institution.create(
        id, "Université de Rennes", "UR", "0350001A", "13000550100015", type, null);
  }

  @Nested
  class WhenAddingInstitutionAdministrators {

    @Test
    void shouldPersistEachNewAssignmentAndIgnoreDuplicateUserIds() {
      BddLogger.given("two staff users, including one already administering another institution");
      UUID institutionId = UUID.randomUUID();
      Institution institution = primaryInstitution(institutionId);
      ExternalUser first = staffUser();
      ExternalUser second =
          ExternalUser.create(
              "camille@example.test",
              "second-admin",
              EExternalSource.BACK_OFFICE,
              "0350001A",
              Set.of(EUserCategory.STAFF),
              "camille@example.test",
              "Camille",
              "Martin",
              EUserStatus.ACTIVE);
      ExternalUser creator = staffUser();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(creator);
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(institution));
      when(externalUserRepository.findAllById(List.of(first.getId(), second.getId())))
          .thenReturn(List.of(first, second));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(first.getId()))
          .thenReturn(List.of());
      when(institutionAdministratorRepository.findInstitutionIdsByUser(second.getId()))
          .thenReturn(List.of(UUID.randomUUID()));

      BddLogger.when("adding the users with a duplicate ID");
      List<ExternalUser> result =
          service.addInstitutionAdministrators(
              institutionId, List.of(first.getId(), second.getId(), first.getId()));

      BddLogger.then("each assignment is saved and only the first user receives the role");
      assertThat(result).containsExactly(first, second);
      ArgumentCaptor<InstitutionAdministrator> assignments =
          ArgumentCaptor.forClass(InstitutionAdministrator.class);
      verify(institutionAdministratorRepository, times(2)).save(assignments.capture());
      assertThat(assignments.getAllValues())
          .extracting(InstitutionAdministrator::getExternalUserId)
          .containsExactly(first.getId(), second.getId());
      assertThat(assignments.getAllValues())
          .allSatisfy(
              assignment -> {
                assertThat(assignment.getInstitution().getId()).isEqualTo(institutionId);
                assertThat(assignment.getCreatedBy()).isEqualTo(creator.getId());
              });
      verify(roleGranter, times(1)).grantAdminRole(first.getEppn());
      verify(roleGranter, never()).grantAdminRole(second.getEppn());
    }

    @Test
    void shouldNotSaveOrGrantRoleForExistingAssignment() {
      UUID institutionId = UUID.randomUUID();
      ExternalUser user = staffUser();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(primaryInstitution(institutionId)));
      when(externalUserRepository.findAllById(List.of(user.getId()))).thenReturn(List.of(user));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(user.getId()))
          .thenReturn(List.of(institutionId));

      assertThat(service.addInstitutionAdministrators(institutionId, List.of(user.getId())))
          .containsExactly(user);
      verify(institutionAdministratorRepository, never()).save(any());
      verifyNoInteractions(roleGranter);
    }

    @Test
    void shouldRejectMissingOrEmptyArgumentsBeforeAccessingRepositories() {
      UUID institutionId = UUID.randomUUID();
      assertThrows(
          FieldValidationException.class,
          () -> service.addInstitutionAdministrators(null, List.of(UUID.randomUUID())));
      assertThrows(
          FieldValidationException.class,
          () -> service.addInstitutionAdministrators(institutionId, null));
      assertThrows(
          FieldValidationException.class,
          () -> service.addInstitutionAdministrators(institutionId, List.of()));
      verifyNoInteractions(
          institutionRepository,
          externalUserRepository,
          institutionAdministratorRepository,
          loggedInExternalUserService,
          roleGranter);
    }

    @Test
    void shouldRejectUnknownInstitution() {
      UUID institutionId = UUID.randomUUID();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId))).thenReturn(List.of());

      assertThrows(
          InstitutionNotFoundException.class,
          () -> service.addInstitutionAdministrators(institutionId, List.of(UUID.randomUUID())));
      verifyNoInteractions(externalUserRepository, institutionAdministratorRepository, roleGranter);
    }

    @Test
    void shouldRejectSecondaryInstitution() {
      UUID institutionId = UUID.randomUUID();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(secondaryInstitution(institutionId)));

      assertThrows(
          InstitutionNotPrimaryException.class,
          () -> service.addInstitutionAdministrators(institutionId, List.of(UUID.randomUUID())));
      verifyNoInteractions(externalUserRepository, institutionAdministratorRepository, roleGranter);
    }

    @Test
    void shouldRejectMissingUserBeforeWritingAssignments() {
      UUID institutionId = UUID.randomUUID();
      ExternalUser user = staffUser();
      UUID missingId = UUID.randomUUID();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(primaryInstitution(institutionId)));
      when(externalUserRepository.findAllById(List.of(user.getId(), missingId)))
          .thenReturn(List.of(user));

      assertThrows(
          ExternalUserNotFoundException.class,
          () ->
              service.addInstitutionAdministrators(
                  institutionId, List.of(user.getId(), missingId)));
      verifyNoInteractions(institutionAdministratorRepository, roleGranter);
    }

    @Test
    void shouldRejectNonStaffUser() {
      UUID institutionId = UUID.randomUUID();
      ExternalUser user = studentUser();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(primaryInstitution(institutionId)));
      when(externalUserRepository.findAllById(List.of(user.getId()))).thenReturn(List.of(user));

      assertThrows(
          ExternalUserNotStaffException.class,
          () -> service.addInstitutionAdministrators(institutionId, List.of(user.getId())));
      verifyNoInteractions(institutionAdministratorRepository, roleGranter);
    }

    @Test
    void shouldValidateAllUsersBeforeGrantingAnyRoles() {
      UUID institutionId = UUID.randomUUID();
      ExternalUser staff = staffUser();
      ExternalUser student = studentUser();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(primaryInstitution(institutionId)));
      when(externalUserRepository.findAllById(List.of(staff.getId(), student.getId())))
          .thenReturn(List.of(staff, student));

      assertThrows(
          ExternalUserNotStaffException.class,
          () ->
              service.addInstitutionAdministrators(
                  institutionId, List.of(staff.getId(), student.getId())));
      verifyNoInteractions(institutionAdministratorRepository, roleGranter);
    }

    @Test
    void shouldNotSaveAssignmentWhenRoleGrantFails() {
      UUID institutionId = UUID.randomUUID();
      ExternalUser user = staffUser();
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      when(institutionRepository.findAllById(List.of(institutionId)))
          .thenReturn(List.of(primaryInstitution(institutionId)));
      when(externalUserRepository.findAllById(List.of(user.getId()))).thenReturn(List.of(user));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(user.getId()))
          .thenReturn(List.of());
      doThrow(new RuntimeException("access-control unavailable"))
          .when(roleGranter)
          .grantAdminRole(user.getEppn());

      assertThrows(
          InstitutionAdministratorRoleGrantException.class,
          () -> service.addInstitutionAdministrators(institutionId, List.of(user.getId())));
      verify(institutionAdministratorRepository, never()).save(any());
    }
  }

  @Nested
  class WhenDesignatingAStaffUserToPrimaryInstitution {

    @Test
    void shouldPersistEachDesignationAndGrantTheroleonFirstDesignation() {
      BddLogger.given("a staff user, two primary institution, no prior designation");
      UUID userId = UUID.randomUUID();
      UUID rennesId = UUID.randomUUID();
      UUID bordeauxId = UUID.randomUUID();
      Institution rennes = primaryInstitution(rennesId);
      Institution bordeaux = primaryInstitution(bordeauxId);

      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of());
      when(institutionRepository.findAllById(List.of(rennesId, bordeauxId)))
          .thenReturn(List.of(rennes, bordeaux));
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());

      BddLogger.when("designating the user to both institutions");
      List<Institution> administered = service.designate(userId, List.of(rennesId, bordeauxId));

      BddLogger.then("both designations are saved, the role is granted once, all are returned");
      verify(institutionAdministratorRepository, times(2))
          .save(any(InstitutionAdministrator.class));
      verify(roleGranter).grantAdminRole(staffUser().getEppn());
      assertThat(administered).containsExactly(rennes, bordeaux);
    }

    @Test
    void shouldIgnoreAnAlreadyExistingDesignationAndNotGrantAgain() {
      BddLogger.given("a staff user already administrating one of the two institutions");
      UUID userId = UUID.randomUUID();
      UUID rennesId = UUID.randomUUID();
      UUID bordeauxId = UUID.randomUUID();
      Institution rennes = primaryInstitution(rennesId);
      Institution bordeaux = primaryInstitution(bordeauxId);
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of(rennesId));
      when(institutionRepository.findAllById(List.of(rennesId, bordeauxId)))
          .thenReturn(List.of(rennes, bordeaux));
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      BddLogger.when("designating the user to both institutions");
      List<Institution> administered = service.designate(userId, List.of(rennesId, bordeauxId));

      BddLogger.then("only the missing designation is saved and the role is not granted again");
      verify(institutionAdministratorRepository, times(1))
          .save(any(InstitutionAdministrator.class));
      verify(roleGranter, never()).grantAdminRole(any());
      assertThat(administered).containsExactly(rennes, bordeaux);
    }
  }

  @Nested
  class WhenTheUserCannotBeDesignated {

    @Test
    void shouldThrowWhenTheUserDoesNotExist() {
      BddLogger.given(" an unknown user");

      UUID userId = UUID.randomUUID();

      when(externalUserRepository.findById(userId)).thenReturn(Optional.empty());
      BddLogger.when("designating them");
      BddLogger.then("an external user not found error is raised and nothing is written");

      assertThrows(
          ExternalUserNotFoundException.class,
          () -> service.designate(userId, List.of(UUID.randomUUID())));

      verifyNoInteractions(institutionAdministratorRepository, institutionRepository, roleGranter);
    }

    @Test
    void shouldThrowWhenTheUserIsNotStaff() {
      BddLogger.given("a non-staff user");
      UUID userId = UUID.randomUUID();
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(studentUser()));

      BddLogger.when("designating them");
      BddLogger.then("a not-staff error is raised and nothing is written");
      assertThrows(
          ExternalUserNotStaffException.class,
          () -> service.designate(userId, List.of(UUID.randomUUID())));
      verify(institutionAdministratorRepository, never()).save(any());
      verify(roleGranter, never()).grantAdminRole(any());
    }
  }

  @Nested
  class WhenAnInstitutionIsInvalid {

    @Test
    void shouldWriteNothingWhenInstitutionIsUnknown() {
      BddLogger.given("a staff user, one primary and one unknown institution");
      UUID userId = UUID.randomUUID();
      UUID knownId = UUID.randomUUID();
      UUID unknownId = UUID.randomUUID();
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of());
      when(institutionRepository.findAllById(List.of(knownId, unknownId)))
          .thenReturn(List.of(primaryInstitution(knownId)));

      BddLogger.when("designating the user to both");
      BddLogger.then("an institution not found error is raised and nothing is written");
      assertThrows(
          InstitutionNotFoundException.class,
          () -> service.designate(userId, List.of(knownId, unknownId)));
      verify(institutionAdministratorRepository, never()).save(any());
      verify(roleGranter, never()).grantAdminRole(any());
    }

    @Test
    void shouldWriteNothingWhenAnInstitutionIsSecondary() {
      BddLogger.given("a staff user, one primary and one secondary institution");
      UUID userId = UUID.randomUUID();
      UUID primaryId = UUID.randomUUID();
      UUID secondaryId = UUID.randomUUID();
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of());
      when(institutionRepository.findAllById(List.of(primaryId, secondaryId)))
          .thenReturn(List.of(primaryInstitution(primaryId), secondaryInstitution(secondaryId)));

      BddLogger.when("designating the user to both");
      BddLogger.then("a not-primary error is raised and nothing is written");
      assertThrows(
          InstitutionNotPrimaryException.class,
          () -> service.designate(userId, List.of(primaryId, secondaryId)));
      verify(institutionAdministratorRepository, never()).save(any());
      verify(roleGranter, never()).grantAdminRole(any());
    }
  }

  @Nested
  class WhenTheRoleGrantFails {
    @Test
    void shouldNotPersistDesignationsWhenTheGrantFails() {
      BddLogger.given("a valid first designation whose role grant will fail");
      UUID userId = UUID.randomUUID();
      String login = staffUser().getEppn();
      UUID rennesId = UUID.randomUUID();
      UUID bordeauxId = UUID.randomUUID();
      when(externalUserRepository.findById(userId)).thenReturn(Optional.of(staffUser()));
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of());
      when(institutionRepository.findAllById(List.of(rennesId, bordeauxId)))
          .thenReturn(List.of(primaryInstitution(rennesId), primaryInstitution(bordeauxId)));
      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser());
      doThrow(new RuntimeException("access-control unavailable"))
          .when(roleGranter)
          .grantAdminRole(login);

      BddLogger.when("designating the user");
      BddLogger.then("the table writes are compensated and the failure is propagated");
      assertThrows(
          InstitutionAdministratorRoleGrantException.class,
          () -> service.designate(userId, List.of(rennesId, bordeauxId)));
      verify(roleGranter).grantAdminRole(login);
      verify(institutionAdministratorRepository, never()).save(any(InstitutionAdministrator.class));
    }
  }

  @Nested
  class WhenRetrievingAdministeredInstitutionIds {

    @Test
    void shouldReturnEmptyListWhenUserHasNoAdministeredInstitution() {
      UUID userId = UUID.randomUUID();
      ExternalUser staffUser = mock(ExternalUser.class);
      when(staffUser.getId()).thenReturn(userId);

      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of());

      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser);
      List<UUID> result = service.administeredInstitutionIds();

      assertThat(result).isEmpty();

      verify(institutionRepository, never()).findAllByParentIds(anyList());
    }

    @Test
    void shouldReturnAdministeredInstitutionWhenNoChildrenExist() {
      UUID userId = UUID.randomUUID();
      UUID primaryId = UUID.randomUUID();

      ExternalUser staffUser = mock(ExternalUser.class);
      when(staffUser.getId()).thenReturn(userId);

      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser);

      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of(primaryId));

      when(institutionRepository.findAllByParentIds(List.of(primaryId))).thenReturn(List.of());

      List<UUID> result = service.administeredInstitutionIds();

      assertThat(result).containsExactly(primaryId);
    }

    @Test
    void shouldReturnPrimaryInstitutionAndAllItsDescendants() {
      UUID userId = UUID.randomUUID();
      UUID primaryId = UUID.randomUUID();
      UUID secondaryId = UUID.randomUUID();
      UUID thirdInstitutionId = UUID.randomUUID();
      ExternalUser staffUser = mock(ExternalUser.class);
      when(staffUser.getId()).thenReturn(userId);

      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser);
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of(primaryId));

      when(institutionRepository.findAllByParentIds(List.of(primaryId)))
          .thenReturn(List.of(secondaryInstitution(secondaryId)));

      when(institutionRepository.findAllByParentIds(List.of(secondaryId)))
          .thenReturn(List.of(secondaryInstitution(thirdInstitutionId)));

      when(institutionRepository.findAllByParentIds(List.of(thirdInstitutionId)))
          .thenReturn(List.of());

      List<UUID> result = service.administeredInstitutionIds();

      assertThat(result).containsExactly(primaryId, secondaryId, thirdInstitutionId);
    }

    @Test
    void shouldReturnPrimaryAndSecondaryInstitutions() {
      UUID userId = UUID.randomUUID();
      UUID primaryId = UUID.randomUUID();
      UUID secondaryId1 = UUID.randomUUID();
      UUID secondaryId2 = UUID.randomUUID();
      ExternalUser staffUser = mock(ExternalUser.class);
      when(staffUser.getId()).thenReturn(userId);

      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser);
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of(primaryId));

      when(institutionRepository.findAllByParentIds(List.of(primaryId)))
          .thenReturn(
              List.of(secondaryInstitution(secondaryId1), secondaryInstitution(secondaryId2)));

      when(institutionRepository.findAllByParentIds(List.of(secondaryId1, secondaryId2)))
          .thenReturn(List.of());

      List<UUID> result = service.administeredInstitutionIds();

      assertThat(result).containsExactly(primaryId, secondaryId1, secondaryId2);
    }

    @Test
    void shouldNotReturnDuplicateInstitutionIds() {
      UUID userId = UUID.randomUUID();
      UUID primaryId = UUID.randomUUID();
      UUID secondaryId = UUID.randomUUID();
      ExternalUser staffUser = mock(ExternalUser.class);
      when(staffUser.getId()).thenReturn(userId);

      when(loggedInExternalUserService.getLoggedInExternalUser()).thenReturn(staffUser);
      when(institutionAdministratorRepository.findInstitutionIdsByUser(userId))
          .thenReturn(List.of(primaryId, secondaryId));

      when(institutionRepository.findAllByParentIds(List.of(primaryId, secondaryId)))
          .thenReturn(List.of(secondaryInstitution(secondaryId)));

      List<UUID> result = service.administeredInstitutionIds();

      assertThat(result).containsExactly(primaryId, secondaryId);
    }
  }

  @Nested
  class WhenGettingInstitutionAdministrators {

    @Test
    void shouldReturnAdministratorsForTheInstitution() {
      BddLogger.given("an institution with two administrator assignments");
      UUID institutionId = UUID.randomUUID();
      Institution institution = primaryInstitution(institutionId);
      ExternalUser first = staffUser();
      ExternalUser second = staffUser();
      InstitutionAdministrator firstAssignment =
          InstitutionAdministrator.create(first.getId(), institution, UUID.randomUUID());
      InstitutionAdministrator secondAssignment =
          InstitutionAdministrator.create(second.getId(), institution, UUID.randomUUID());
      when(institutionRepository.findById(institutionId)).thenReturn(Optional.of(institution));
      when(institutionAdministratorRepository.findByInstitution(institutionId))
          .thenReturn(List.of(firstAssignment, secondAssignment));
      when(externalUserRepository.findAllById(List.of(first.getId(), second.getId())))
          .thenReturn(List.of(second, first));

      BddLogger.when("getting the institution administrators");
      List<ExternalUser> result = service.getInstitutionAdministrators(institutionId);

      BddLogger.then("the users are returned in assignment order");
      assertThat(result)
          .extracting(ExternalUser::getId)
          .containsExactly(first.getId(), second.getId());
      verify(institutionAdministratorRepository).findByInstitution(institutionId);
    }

    @Test
    void shouldRejectMissingAdministratorUser() {
      BddLogger.given("an assignment referencing an unknown external user");
      UUID institutionId = UUID.randomUUID();
      Institution institution = primaryInstitution(institutionId);
      UUID externalUserId = UUID.randomUUID();
      when(institutionRepository.findById(institutionId)).thenReturn(Optional.of(institution));
      when(institutionAdministratorRepository.findByInstitution(institutionId))
          .thenReturn(
              List.of(
                  InstitutionAdministrator.create(externalUserId, institution, UUID.randomUUID())));
      when(externalUserRepository.findAllById(List.of(externalUserId))).thenReturn(List.of());

      BddLogger.when("getting the institution administrators");
      BddLogger.then("the missing user is reported");
      assertThrows(
          ExternalUserNotFoundException.class,
          () -> service.getInstitutionAdministrators(institutionId));
    }

    @Test
    void shouldRejectUnknownInstitutionId() {
      BddLogger.given("an unknown institution ID");
      UUID institutionId = UUID.randomUUID();
      when(institutionRepository.findById(institutionId)).thenReturn(Optional.empty());

      BddLogger.when("getting its administrators");
      BddLogger.then("the institution is reported as missing without querying assignments");
      assertThrows(
          InstitutionNotFoundException.class,
          () -> service.getInstitutionAdministrators(institutionId));
      verifyNoInteractions(institutionAdministratorRepository);
    }

    @Test
    void shouldRejectNullInstitutionId() {
      BddLogger.given("a missing institution ID");

      BddLogger.when("getting its administrators");
      BddLogger.then("the ID is rejected without querying the repository");
      assertThrows(
          FieldValidationException.class, () -> service.getInstitutionAdministrators(null));
      verifyNoInteractions(institutionRepository);
      verifyNoInteractions(institutionAdministratorRepository);
    }
  }
}
