package fr.avenirsesr.portfolio.backoffice.statistic.domain.model;

import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record DeploymentIndicators(
    long institutions, long programs, Map<EGroupType, Long> groups, long students, long staff) {

  public static DeploymentIndicators of(
      long institutions, Map<EGroupType, Long> countsByType, long students, long staff) {
    Map<EGroupType, Long> groups = new EnumMap<>(EGroupType.class);
    for (EGroupType type : EGroupType.values()) {
      groups.put(type, countsByType.getOrDefault(type, 0L));
    }
    return new DeploymentIndicators(
        institutions,
        groups.get(EGroupType.PROGRAM),
        Collections.unmodifiableMap(groups),
        students,
        staff);
  }
}
