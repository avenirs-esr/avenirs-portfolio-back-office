package fr.avenirsesr.portfolio.backoffice.statistic.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.avenirsesr.portfolio.backoffice.group.domain.exception.GroupNotFoundException;
import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicatorCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.DeploymentIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.StatisticUserCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository.StatisticIndicatorRepository;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatisticIndicatorServiceImplTest {

  private static final UUID INSTITUTION_ID = UUID.randomUUID();
  private static final UUID PROGRAM_ID = UUID.randomUUID();
  private static final Set<EUserStatus> NOT_REMOVED =
      Set.of(EUserStatus.ACTIVE, EUserStatus.INACTIVE);

  @Mock private StatisticIndicatorRepository statisticIndicatorRepository;
  @Mock private InstitutionRepository institutionRepository;
  @Mock private GroupRepository groupRepository;
  @InjectMocks private StatisticIndicatorServiceImpl service;

  @Nested
  class GivenAnExistingInstitution {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("an existing institution");
      when(institutionRepository.findById(INSTITUTION_ID))
          .thenReturn(Optional.of(Mockito.mock(Institution.class)));
    }

    @Nested
    class WhenComputingTheDeploymentIndicators {

      private DeploymentIndicators result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("computing the deployment indicators of the institution");
        when(statisticIndicatorRepository.countInstitutions(INSTITUTION_ID)).thenReturn(2L);
        when(statisticIndicatorRepository.countGroupsByType(INSTITUTION_ID))
            .thenReturn(Map.of(EGroupType.PROGRAM, 5L));
        when(statisticIndicatorRepository.countUsers(affiliated(EUserCategory.STUDENT)))
            .thenReturn(120L);
        when(statisticIndicatorRepository.countUsers(affiliated(EUserCategory.STAFF)))
            .thenReturn(15L);

        result = service.deployment(INSTITUTION_ID);
      }

      @Test
      void thenStudentsAndStaffShouldBeCountedWithoutTheRemovedUsers() {
        BddLogger.then("students and staff are counted by category, removed users excluded");
        assertThat(result.institutions()).isEqualTo(2);
        assertThat(result.students()).isEqualTo(120);
        assertThat(result.staff()).isEqualTo(15);
      }

      @Test
      void thenEveryGroupTypeShouldBeReturned() {
        BddLogger.then("every group type is returned, zero included, and programs is its PROGRAM");
        assertThat(result.groups()).containsOnlyKeys(EGroupType.values());
        assertThat(result.groups())
            .allSatisfy(
                (type, count) -> assertThat(count).isEqualTo(type == EGroupType.PROGRAM ? 5L : 0L));
        assertThat(result.programs()).isEqualTo(5);
      }

      private StatisticUserCriteria affiliated(EUserCategory category) {
        return new StatisticUserCriteria(
            INSTITUTION_ID, null, category, NOT_REMOVED, null, false, null);
      }
    }

    @Nested
    class WhenComputingTheAccountIndicatorsUntilADate {

      private AccountIndicators result;

      @BeforeEach
      void setupWhen() {
        BddLogger.when("computing the account indicators of the students until 2026-03-31");
        Instant endOfDay = Instant.parse("2026-04-01T00:00:00Z");
        when(statisticIndicatorRepository.countUsersByStatus(
                new StatisticUserCriteria(
                    INSTITUTION_ID, null, EUserCategory.STUDENT, Set.of(), endOfDay, false, null)))
            .thenReturn(
                Map.of(
                    EUserStatus.ACTIVE, 70L, EUserStatus.INACTIVE, 10L, EUserStatus.REMOVED, 5L));
        when(statisticIndicatorRepository.countUsers(
                new StatisticUserCriteria(
                    INSTITUTION_ID,
                    null,
                    EUserCategory.STUDENT,
                    NOT_REMOVED,
                    endOfDay,
                    true,
                    endOfDay)))
            .thenReturn(20L);

        result =
            service.accounts(
                new AccountIndicatorCriteria(
                    INSTITUTION_ID, null, EUserCategory.STUDENT, LocalDate.parse("2026-03-31")));
      }

      @Test
      void thenTheAccountsShouldBeSplitByStatus() {
        BddLogger.then(
            "the removed accounts are created ones, but left out of the activation rate");
        assertThat(result).isEqualTo(new AccountIndicators(85, 70, 10, 5, 20, 0.25));
      }
    }
  }

  @Nested
  class GivenNoAccountAtAll {

    @Nested
    class WhenComputingTheAccountIndicators {

      private AccountIndicators result;

      @BeforeEach
      void setupWhen() {
        BddLogger.given("no account at all");
        BddLogger.when("computing the account indicators");
        when(statisticIndicatorRepository.countUsersByStatus(any())).thenReturn(Map.of());
        when(statisticIndicatorRepository.countUsers(any())).thenReturn(0L);

        result = service.accounts(new AccountIndicatorCriteria(null, null, null, null));
      }

      @Test
      void thenEveryCountAndTheRateShouldBeZero() {
        BddLogger.then("every status is zero and the rate is not a division by zero");
        assertThat(result).isEqualTo(new AccountIndicators(0, 0, 0, 0, 0, 0));
      }
    }
  }

  @Nested
  class GivenAnUnknownInstitution {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("an unknown institution");
      when(institutionRepository.findById(INSTITUTION_ID)).thenReturn(Optional.empty());
    }

    @Test
    void thenTheDeploymentIndicatorsShouldBeRejected() {
      BddLogger.when("computing the deployment indicators");
      BddLogger.then("the institution is reported as not found, without counting");
      assertThatThrownBy(() -> service.deployment(INSTITUTION_ID))
          .isInstanceOf(InstitutionNotFoundException.class);
      verify(statisticIndicatorRepository, never()).countInstitutions(any());
    }
  }

  @Nested
  class GivenAnUnknownProgram {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("an unknown program");
      when(groupRepository.findById(PROGRAM_ID)).thenReturn(Optional.empty());
    }

    @Test
    void thenTheAccountIndicatorsShouldBeRejected() {
      BddLogger.when("computing the account indicators of the program");
      BddLogger.then("the program is reported as not found, without counting");
      assertThatThrownBy(
              () -> service.accounts(new AccountIndicatorCriteria(null, PROGRAM_ID, null, null)))
          .isInstanceOf(GroupNotFoundException.class);
      verify(statisticIndicatorRepository, never()).countUsersByStatus(any());
    }
  }

  @Nested
  class GivenAnExistingProgram {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("an existing program");
      when(groupRepository.findById(PROGRAM_ID)).thenReturn(Optional.of(Mockito.mock(Group.class)));
    }

    @Test
    void thenTheAccountsShouldBeCountedInTheProgram() {
      BddLogger.when("computing the account indicators of the program");
      when(statisticIndicatorRepository.countUsersByStatus(any()))
          .thenReturn(Map.of(EUserStatus.ACTIVE, 10L));
      when(statisticIndicatorRepository.countUsers(any())).thenReturn(4L);

      AccountIndicators result =
          service.accounts(new AccountIndicatorCriteria(null, PROGRAM_ID, null, null));

      BddLogger.then("the program filter is passed to the activated accounts count");
      assertThat(result).isEqualTo(new AccountIndicators(10, 10, 0, 0, 4, 0.4));
      verify(statisticIndicatorRepository)
          .countUsers(
              new StatisticUserCriteria(null, PROGRAM_ID, null, NOT_REMOVED, null, true, null));
    }
  }
}
