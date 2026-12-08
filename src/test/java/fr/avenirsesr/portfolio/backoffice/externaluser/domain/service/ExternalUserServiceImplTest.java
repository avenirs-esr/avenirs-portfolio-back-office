package fr.avenirsesr.portfolio.backoffice.externaluser.domain.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUserData;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUserImportSummary;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalSource;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalUserRole;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExternalUserServiceImplTest {

  private static final UUID EXTERNAL_USER_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  private static final String EPPN = "lucas.tessier@university.com";
  private static final String UNKNOWN_EPPN = "unknown@university.com";
  private static final String FIRST_NAME = "Lucas";
  private static final String LAST_NAME = "Tessier";
  private static final String EMAIL = "lucas.tessier@university.com";
  private static final Set<EUserCategory> CATEGORIES = Set.of(EUserCategory.STUDENT);
  private static final String EXTERNAL_ID = "PEG-0001";
  private static final EExternalSource SOURCE = EExternalSource.BACK_OFFICE;
  private static final String INSTITUTION_UAI = "0350001A";

  @Mock private ExternalUserRepository externalUserRepository;

  @InjectMocks private ExternalUserServiceImpl service;

  @BeforeEach
  void setupCommonStubs() {
    lenient()
        .when(externalUserRepository.save(any(ExternalUser.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Nested
  class GivenExternalUserService {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("an external user service");
    }

    @Nested
    class WhenImportingExternalUserWithStatus {

      private ExternalUser result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("importing an external user with explicit status");

        result =
            service.importExternalUser(
                EPPN,
                FIRST_NAME,
                LAST_NAME,
                EMAIL,
                CATEGORIES,
                EXTERNAL_ID,
                INSTITUTION_UAI,
                EUserStatus.ACTIVE);
      }

      @Test
      void thenItShouldCreateExternalUser() {
        BddLogger.then("it should create external user");

        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());

        assertEquals(EPPN, result.getEppn());
        assertEquals(FIRST_NAME, result.getFirstName());
        assertEquals(LAST_NAME, result.getLastName());
        assertEquals(EMAIL, result.getEmail());
        assertEquals(CATEGORIES, result.getCategories());
        assertEquals(EXTERNAL_ID, result.getExternalId());
        assertEquals(SOURCE, result.getSource());
        assertEquals(INSTITUTION_UAI, result.getInstitutionUAI());
        assertEquals(EUserStatus.ACTIVE, result.getStatus());
      }

      @Test
      void thenItShouldSaveExternalUser() {
        BddLogger.then("it should save external user");

        ArgumentCaptor<ExternalUser> captor = ArgumentCaptor.forClass(ExternalUser.class);

        verify(externalUserRepository).save(captor.capture());
        verifyNoMoreInteractions(externalUserRepository);

        ExternalUser savedExternalUser = captor.getValue();

        assertEquals(result, savedExternalUser);
        assertEquals(EPPN, savedExternalUser.getEppn());
        assertEquals(FIRST_NAME, savedExternalUser.getFirstName());
        assertEquals(LAST_NAME, savedExternalUser.getLastName());
        assertEquals(EMAIL, savedExternalUser.getEmail());
        assertEquals(CATEGORIES, savedExternalUser.getCategories());
        assertEquals(EXTERNAL_ID, savedExternalUser.getExternalId());
        assertEquals(SOURCE, savedExternalUser.getSource());
        assertEquals(EUserStatus.ACTIVE, savedExternalUser.getStatus());
      }
    }

    @Nested
    class WhenImportingExternalUserWithoutStatus {

      private ExternalUser result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("importing an external user without status");

        result =
            service.importExternalUser(
                EPPN, FIRST_NAME, LAST_NAME, EMAIL, CATEGORIES, EXTERNAL_ID, INSTITUTION_UAI, null);
      }

      @Test
      void thenItShouldDefaultStatusToActive() {
        BddLogger.then("it should default status to active");

        assertNotNull(result);
        assertEquals(EUserStatus.ACTIVE, result.getStatus());

        ArgumentCaptor<ExternalUser> captor = ArgumentCaptor.forClass(ExternalUser.class);

        verify(externalUserRepository).save(captor.capture());
        verifyNoMoreInteractions(externalUserRepository);

        assertEquals(EUserStatus.ACTIVE, captor.getValue().getStatus());
      }
    }

    @Nested
    class WhenImportingInactiveExternalUser {

      private ExternalUser result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("importing an inactive external user");

        result =
            service.importExternalUser(
                EPPN,
                FIRST_NAME,
                LAST_NAME,
                EMAIL,
                CATEGORIES,
                EXTERNAL_ID,
                INSTITUTION_UAI,
                EUserStatus.INACTIVE);
      }

      @Test
      void thenItShouldKeepInactiveStatus() {
        BddLogger.then("it should keep inactive status");

        assertEquals(EUserStatus.INACTIVE, result.getStatus());

        ArgumentCaptor<ExternalUser> captor = ArgumentCaptor.forClass(ExternalUser.class);

        verify(externalUserRepository).save(captor.capture());
        verifyNoMoreInteractions(externalUserRepository);

        assertEquals(EUserStatus.INACTIVE, captor.getValue().getStatus());
      }
    }

    @Nested
    class WhenGettingAllExternalUsers {

      private ExternalUser externalUser;
      private List<ExternalUser> result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("getting all external users");

        externalUser = externalUser();

        when(externalUserRepository.findAll(null, null)).thenReturn(List.of(externalUser));

        result = service.getAllExternalUsers(null, null);
      }

      @Test
      void thenItShouldReturnAllExternalUsers() {
        BddLogger.then("it should return all external users");

        assertEquals(List.of(externalUser), result);

        verify(externalUserRepository).findAll(null, null);
        verifyNoMoreInteractions(externalUserRepository);
      }
    }

    @Nested
    class WhenGettingExternalUserById {

      @Nested
      class AndExternalUserExists {

        private ExternalUser externalUser;
        private Optional<ExternalUser> result;

        @BeforeEach
        void setupWhen() {
          BddLogger.when("getting external user by id");
          BddLogger.and("external user exists");

          externalUser = externalUser();

          when(externalUserRepository.findById(EXTERNAL_USER_ID))
              .thenReturn(Optional.of(externalUser));

          result = service.getById(EXTERNAL_USER_ID);
        }

        @Test
        void thenItShouldReturnExternalUser() {
          BddLogger.then("it should return external user");

          assertTrue(result.isPresent());
          assertEquals(externalUser, result.orElseThrow());

          verify(externalUserRepository).findById(EXTERNAL_USER_ID);
          verifyNoMoreInteractions(externalUserRepository);
        }
      }

      @Nested
      class AndExternalUserDoesNotExist {

        private Optional<ExternalUser> result;

        @BeforeEach
        void setupWhen() {
          BddLogger.when("getting external user by id");
          BddLogger.and("external user does not exist");

          when(externalUserRepository.findById(EXTERNAL_USER_ID)).thenReturn(Optional.empty());

          result = service.getById(EXTERNAL_USER_ID);
        }

        @Test
        void thenItShouldReturnEmpty() {
          BddLogger.then("it should return empty");

          assertTrue(result.isEmpty());

          verify(externalUserRepository).findById(EXTERNAL_USER_ID);
          verifyNoMoreInteractions(externalUserRepository);
        }
      }
    }

    @Nested
    class WhenGettingExternalUserByEppn {

      @Nested
      class AndExternalUserExists {

        private ExternalUser externalUser;
        private Optional<ExternalUser> result;

        @BeforeEach
        void setupWhen() {
          BddLogger.when("getting external user by eppn");
          BddLogger.and("external user exists");

          externalUser = externalUser();

          when(externalUserRepository.findByEppn(EPPN)).thenReturn(Optional.of(externalUser));

          result = service.getByEppn(EPPN);
        }

        @Test
        void thenItShouldReturnExternalUser() {
          BddLogger.then("it should return external user");

          assertTrue(result.isPresent());
          assertEquals(externalUser, result.orElseThrow());

          verify(externalUserRepository).findByEppn(EPPN);
          verifyNoMoreInteractions(externalUserRepository);
        }
      }

      @Nested
      class AndExternalUserDoesNotExist {

        private Optional<ExternalUser> result;

        @BeforeEach
        void setupWhen() {
          BddLogger.when("getting external user by eppn");
          BddLogger.and("external user does not exist");

          when(externalUserRepository.findByEppn(UNKNOWN_EPPN)).thenReturn(Optional.empty());

          result = service.getByEppn(UNKNOWN_EPPN);
        }

        @Test
        void thenItShouldReturnEmpty() {
          BddLogger.then("it should return empty");

          assertTrue(result.isEmpty());

          verify(externalUserRepository).findByEppn(UNKNOWN_EPPN);
          verifyNoMoreInteractions(externalUserRepository);
        }
      }
    }

    @Nested
    class WhenRepositoryFails {

      private RuntimeException exception;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("repository fails while saving external user");

        exception = new RuntimeException("Unable to save external user");

        doThrow(exception).when(externalUserRepository).save(any(ExternalUser.class));
      }

      @Test
      void thenItShouldPropagateException() {
        BddLogger.then("it should propagate exception");

        RuntimeException result =
            assertThrows(
                RuntimeException.class,
                () ->
                    service.importExternalUser(
                        EPPN,
                        FIRST_NAME,
                        LAST_NAME,
                        EMAIL,
                        CATEGORIES,
                        EXTERNAL_ID,
                        INSTITUTION_UAI,
                        EUserStatus.ACTIVE));

        assertEquals(exception, result);

        verify(externalUserRepository).save(any(ExternalUser.class));
        verifyNoMoreInteractions(externalUserRepository);
      }
    }

    @Nested
    class WhenImportingExternalUsersFromRoles {

      private ExternalUserImportSummary result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("importing external users declared with roles");

        when(externalUserRepository.findByEppn(anyString())).thenReturn(Optional.empty());

        result =
            service.createAll(
                List.of(
                    externalUserData("teacher@university.com", EExternalUserRole.TEACHER),
                    externalUserData("suio@university.com", EExternalUserRole.SUIO),
                    externalUserData("student@university.com", EExternalUserRole.STUDENT),
                    externalUserData(
                        "teacher.student@university.com",
                        EExternalUserRole.TEACHER,
                        EExternalUserRole.STUDENT),
                    externalUserData("no.role@university.com")));
      }

      @Test
      void thenItShouldMapTeacherAndSuioToStaffAndStudentToStudent() {
        BddLogger.then("it should map TEACHER and SUIO to STAFF, and STUDENT to STUDENT");

        assertTrue(result.updated().isEmpty());
        assertTrue(result.failed().isEmpty());
        assertEquals(5, result.created().size());

        assertEquals(Set.of(EUserCategory.STAFF), categoriesOf(result, "teacher@university.com"));
        assertEquals(Set.of(EUserCategory.STAFF), categoriesOf(result, "suio@university.com"));
        assertEquals(Set.of(EUserCategory.STUDENT), categoriesOf(result, "student@university.com"));
        assertEquals(
            Set.of(EUserCategory.STAFF, EUserCategory.STUDENT),
            categoriesOf(result, "teacher.student@university.com"));
        assertEquals(Set.of(), categoriesOf(result, "no.role@university.com"));
      }
    }

    @Nested
    class WhenUpdatingExternalUsersFromRoles {

      private ExternalUser existingExternalUser;
      private List<ExternalUser> result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("updating an external user declared with a role");

        existingExternalUser = externalUser();

        when(externalUserRepository.findByEppn(EPPN)).thenReturn(Optional.of(existingExternalUser));

        result = service.updateAll(List.of(externalUserData(EPPN, EExternalUserRole.SUIO)));
      }

      @Test
      void thenItShouldMapTheRoleToTheStaffCategory() {
        BddLogger.then("it should map the role to the staff category");

        assertEquals(1, result.size());
        assertEquals(Set.of(EUserCategory.STAFF), result.getFirst().getCategories());
        assertEquals(Set.of(EUserCategory.STAFF), existingExternalUser.getCategories());
      }
    }

    @Nested
    class WhenActivatingAnExternalUserForTheFirstTime {

      private ExternalUser existingExternalUser;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("activating an external user never activated before");

        existingExternalUser = externalUser();
        when(externalUserRepository.findByEppn(EPPN)).thenReturn(Optional.of(existingExternalUser));

        service.activateByEppn(EPPN);
      }

      @Test
      void thenItShouldRecordTheActivationDate() {
        BddLogger.then("it should record the activation date and save the external user");

        assertNotNull(existingExternalUser.getActivatedAt());
        assertEquals(EUserStatus.ACTIVE, existingExternalUser.getStatus());
        verify(externalUserRepository).save(existingExternalUser);
      }
    }

    @Nested
    class WhenActivatingAnAlreadyActivatedExternalUser {

      private static final Instant FIRST_ACTIVATION = Instant.parse("2026-02-01T08:00:00Z");

      private ExternalUser existingExternalUser;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("activating an external user already activated");

        existingExternalUser = externalUser(FIRST_ACTIVATION);
        when(externalUserRepository.findByEppn(EPPN)).thenReturn(Optional.of(existingExternalUser));

        service.activateByEppn(EPPN);
      }

      @Test
      void thenItShouldKeepTheFirstActivationDate() {
        BddLogger.then("it should keep the first activation date, without saving");

        assertEquals(FIRST_ACTIVATION, existingExternalUser.getActivatedAt());
        verify(externalUserRepository, never()).save(any(ExternalUser.class));
      }
    }
  }

  private static ExternalUserData externalUserData(String eppn, EExternalUserRole... roles) {
    return new ExternalUserData(
        eppn, FIRST_NAME, LAST_NAME, EMAIL, Set.of(roles), EXTERNAL_ID, INSTITUTION_UAI);
  }

  private static Set<EUserCategory> categoriesOf(ExternalUserImportSummary summary, String eppn) {
    return summary.created().stream()
        .filter(externalUser -> eppn.equals(externalUser.getEppn()))
        .findFirst()
        .orElseThrow()
        .getCategories();
  }

  private ExternalUser externalUser() {
    return externalUser(null);
  }

  private ExternalUser externalUser(Instant activatedAt) {
    return ExternalUser.toDomain(
        EXTERNAL_USER_ID,
        Instant.parse("2026-01-01T00:00:00Z"),
        Instant.parse("2026-01-01T00:00:00Z"),
        EPPN,
        EXTERNAL_ID,
        SOURCE,
        INSTITUTION_UAI,
        CATEGORIES,
        EMAIL,
        FIRST_NAME,
        LAST_NAME,
        EUserStatus.ACTIVE,
        activatedAt);
  }
}
