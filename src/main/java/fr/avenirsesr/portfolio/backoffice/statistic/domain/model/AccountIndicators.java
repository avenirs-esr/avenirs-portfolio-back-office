package fr.avenirsesr.portfolio.backoffice.statistic.domain.model;

import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.util.Map;

public record AccountIndicators(
    long created, long active, long inactive, long removed, long activated, double activationRate) {

  public static AccountIndicators of(Map<EUserStatus, Long> countsByStatus, long activated) {
    long active = countsByStatus.getOrDefault(EUserStatus.ACTIVE, 0L);
    long inactive = countsByStatus.getOrDefault(EUserStatus.INACTIVE, 0L);
    long removed = countsByStatus.getOrDefault(EUserStatus.REMOVED, 0L);
    long notRemoved = active + inactive;

    return new AccountIndicators(
        notRemoved + removed,
        active,
        inactive,
        removed,
        activated,
        notRemoved == 0 ? 0 : (double) activated / notRemoved);
  }
}
