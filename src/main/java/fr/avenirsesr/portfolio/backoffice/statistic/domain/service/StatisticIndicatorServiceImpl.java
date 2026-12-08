package fr.avenirsesr.portfolio.backoffice.statistic.domain.service;

import fr.avenirsesr.portfolio.backoffice.group.domain.exception.GroupNotFoundException;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicatorCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.DeploymentIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.StatisticUserCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.input.StatisticIndicatorService;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository.StatisticIndicatorRepository;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class StatisticIndicatorServiceImpl implements StatisticIndicatorService {

  private static final Set<EUserStatus> NOT_REMOVED =
      Set.of(EUserStatus.ACTIVE, EUserStatus.INACTIVE);

  private final StatisticIndicatorRepository statisticIndicatorRepository;
  private final InstitutionRepository institutionRepository;
  private final GroupRepository groupRepository;

  @Override
  public DeploymentIndicators deployment(UUID institutionId) {
    requireInstitution(institutionId);

    return DeploymentIndicators.of(
        statisticIndicatorRepository.countInstitutions(institutionId),
        statisticIndicatorRepository.countGroupsByType(institutionId),
        countAffiliated(institutionId, EUserCategory.STUDENT),
        countAffiliated(institutionId, EUserCategory.STAFF));
  }

  @Override
  public AccountIndicators accounts(AccountIndicatorCriteria criteria) {
    requireInstitution(criteria.institutionId());
    requireProgram(criteria.programId());
    Instant before = endOfDay(criteria.to());

    var countsByStatus =
        statisticIndicatorRepository.countUsersByStatus(
            userCriteria(criteria, Set.of(), before, false));
    long activated =
        statisticIndicatorRepository.countUsers(userCriteria(criteria, NOT_REMOVED, before, true));

    return AccountIndicators.of(countsByStatus, activated);
  }

  private long countAffiliated(UUID institutionId, EUserCategory category) {
    return statisticIndicatorRepository.countUsers(
        new StatisticUserCriteria(institutionId, null, category, NOT_REMOVED, null, false, null));
  }

  private static StatisticUserCriteria userCriteria(
      AccountIndicatorCriteria criteria,
      Set<EUserStatus> statuses,
      Instant before,
      boolean activatedOnly) {
    return new StatisticUserCriteria(
        criteria.institutionId(),
        criteria.programId(),
        criteria.category(),
        statuses,
        before,
        activatedOnly,
        activatedOnly ? before : null);
  }

  private static Instant endOfDay(LocalDate date) {
    return date == null ? null : date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
  }

  private void requireInstitution(UUID institutionId) {
    if (institutionId != null && institutionRepository.findById(institutionId).isEmpty()) {
      throw new InstitutionNotFoundException();
    }
  }

  private void requireProgram(UUID programId) {
    if (programId != null && groupRepository.findById(programId).isEmpty()) {
      throw new GroupNotFoundException();
    }
  }
}
