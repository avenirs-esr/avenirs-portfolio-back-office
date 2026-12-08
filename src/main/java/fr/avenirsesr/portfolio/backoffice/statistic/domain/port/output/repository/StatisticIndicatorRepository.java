package fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository;

import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.StatisticUserCriteria;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.util.Map;
import java.util.UUID;

public interface StatisticIndicatorRepository {

  long countInstitutions(UUID institutionId);

  Map<EGroupType, Long> countGroupsByType(UUID institutionId);

  long countUsers(StatisticUserCriteria criteria);

  Map<EUserStatus, Long> countUsersByStatus(StatisticUserCriteria criteria);
}
