package fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.repository;

import static org.assertj.core.api.Assertions.assertThat;

import fr.avenirsesr.portfolio.backoffice.ContainerConfigurationTest;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliation;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.output.repository.ExternalUserAffiliationRepository;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalSource;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.StatisticUserCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository.StatisticIndicatorRepository;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class StatisticIndicatorDatabaseRepositoryIT extends ContainerConfigurationTest {

  private static final Instant JANUARY = Instant.parse("2026-01-10T09:00:00Z");
  private static final Instant FEBRUARY = Instant.parse("2026-02-10T09:00:00Z");
  private static final Set<EUserStatus> NOT_REMOVED =
      Set.of(EUserStatus.ACTIVE, EUserStatus.INACTIVE);

  @Autowired private StatisticIndicatorRepository repository;
  @Autowired private InstitutionRepository institutionRepository;
  @Autowired private GroupRepository groupRepository;
  @Autowired private ExternalUserRepository externalUserRepository;
  @Autowired private ExternalUserAffiliationRepository affiliationRepository;

  private Institution primary;
  private Institution secondary;
  private Institution otherInstitution;
  private Group program;
  private Group programOption;

  @BeforeEach
  void setupGiven() {
    BddLogger.given(
        "a primary institution with a secondary one and a program with an option, and another"
            + " institution");
    primary = institution("0999001Z", EInstitutionType.PRIMARY, null);
    secondary = institution("0999002Y", EInstitutionType.SECONDARY, primary);
    otherInstitution = institution("0999003X", EInstitutionType.PRIMARY, null);

    program = group("STAT-PROGRAM", primary, EGroupType.PROGRAM, null);
    programOption = group("STAT-OPTION", primary, EGroupType.PROGRAM_OPTION, program);
    group("STAT-OTHER-PROGRAM", otherInstitution, EGroupType.PROGRAM, null);

    BddLogger.given("students and staff of every status affiliated to them");
    user("student.option", EUserStatus.ACTIVE, JANUARY)
        .affiliatedTo(primary, programOption, EUserCategory.STUDENT);
    user("student.secondary", EUserStatus.INACTIVE, null)
        .affiliatedTo(secondary, null, EUserCategory.STUDENT);
    user("student.removed", EUserStatus.REMOVED, JANUARY)
        .affiliatedTo(primary, program, EUserCategory.STUDENT);
    user("student.other", EUserStatus.ACTIVE, JANUARY)
        .affiliatedTo(otherInstitution, null, EUserCategory.STUDENT);
    user("staff.primary", EUserStatus.ACTIVE, FEBRUARY)
        .affiliatedTo(primary, null, EUserCategory.STAFF);
    user("staff.secondary", EUserStatus.ACTIVE, null)
        .affiliatedTo(secondary, null, EUserCategory.STAFF);
  }

  @Nested
  class WhenCountingTheDeployment {

    @Test
    void thenTheInstitutionShouldCoverItsSecondaryInstitutions() {
      BddLogger.when("counting the institutions and programs of the primary institution");
      BddLogger.then("the secondary institution is counted, and groups are counted by type");
      assertThat(repository.countInstitutions(primary.getId())).isEqualTo(2);
      assertThat(repository.countInstitutions(otherInstitution.getId())).isEqualTo(1);
      assertThat(repository.countGroupsByType(primary.getId()))
          .containsExactlyInAnyOrderEntriesOf(
              Map.of(EGroupType.PROGRAM, 1L, EGroupType.PROGRAM_OPTION, 1L));
      assertThat(repository.countGroupsByType(otherInstitution.getId()))
          .containsExactlyInAnyOrderEntriesOf(Map.of(EGroupType.PROGRAM, 1L));
    }

    @Test
    void thenTheUsersShouldBeCountedByCategory() {
      BddLogger.when("counting the students and staff of the primary institution");
      BddLogger.then("removed users and users of other institutions are ignored");
      assertThat(count(primary.getId(), null, EUserCategory.STUDENT)).isEqualTo(2);
      assertThat(count(primary.getId(), null, EUserCategory.STAFF)).isEqualTo(2);
    }
  }

  @Nested
  class WhenCountingTheAccounts {

    @Test
    void thenTheProgramShouldCoverItsOptions() {
      BddLogger.when("counting the students of the program");
      BddLogger.then("the student of its option is counted, the removed one is not");
      assertThat(count(null, program.getId(), EUserCategory.STUDENT)).isEqualTo(1);
    }

    @Test
    void thenTheAccountsShouldBeCountedByStatus() {
      BddLogger.when("counting the accounts of the primary institution by status");
      Map<EUserStatus, Long> counts =
          repository.countUsersByStatus(
              new StatisticUserCriteria(primary.getId(), null, null, Set.of(), null, false, null));

      BddLogger.then("every status is counted in one query");
      assertThat(counts)
          .containsExactlyInAnyOrderEntriesOf(
              Map.of(EUserStatus.ACTIVE, 3L, EUserStatus.INACTIVE, 1L, EUserStatus.REMOVED, 1L));
    }

    @Test
    void thenTheActivatedAccountsShouldBeCountedUntilTheGivenDate() {
      BddLogger.when("counting the activated accounts of the primary institution");
      BddLogger.then("only the accounts activated before the date, and not removed, are counted");
      assertThat(activated(null)).isEqualTo(2);
      assertThat(activated(Instant.parse("2026-02-01T00:00:00Z"))).isEqualTo(1);
    }

    @Test
    void thenTheAccountsCreatedAfterTheDateShouldBeIgnored() {
      BddLogger.when("counting the accounts created before yesterday");
      BddLogger.then("the accounts just created are ignored");
      assertThat(
              repository.countUsers(
                  new StatisticUserCriteria(
                      primary.getId(),
                      null,
                      null,
                      Set.of(),
                      Instant.now().minusSeconds(86_400),
                      false,
                      null)))
          .isZero();
    }
  }

  private long count(UUID institutionId, UUID programId, EUserCategory category) {
    return repository.countUsers(
        new StatisticUserCriteria(
            institutionId, programId, category, NOT_REMOVED, null, false, null));
  }

  private long activated(Instant before) {
    return repository.countUsers(
        new StatisticUserCriteria(primary.getId(), null, null, NOT_REMOVED, null, true, before));
  }

  private Institution institution(String uai, EInstitutionType type, Institution parent) {
    return institutionRepository.save(
        Institution.create(
            UUID.randomUUID(), "Institution " + uai, null, uai, "130000" + uai, type, parent));
  }

  private Group group(String idSISco, Institution institution, EGroupType type, Group parent) {
    return groupRepository.save(
        Group.create(
            UUID.randomUUID(), idSISco, idSISco, institution, null, null, null, type, parent));
  }

  private SavedUser user(String name, EUserStatus status, Instant activatedAt) {
    String eppn = name + "@statistic.fr";
    Instant now = Instant.now();
    return new SavedUser(
        externalUserRepository.save(
            ExternalUser.toDomain(
                UUID.randomUUID(),
                now,
                now,
                eppn,
                "STAT-" + name,
                EExternalSource.BACK_OFFICE,
                "0999001Z",
                Set.of(),
                eppn,
                "First",
                name,
                status,
                activatedAt)));
  }

  private class SavedUser {
    private final ExternalUser externalUser;

    SavedUser(ExternalUser externalUser) {
      this.externalUser = externalUser;
    }

    void affiliatedTo(Institution institution, Group group, EUserCategory category) {
      affiliationRepository.save(
          ExternalUserAffiliation.create(externalUser, institution, group, category));
    }
  }
}
