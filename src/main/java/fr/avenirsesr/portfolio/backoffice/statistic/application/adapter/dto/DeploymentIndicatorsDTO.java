package fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.dto;

import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.DeploymentIndicators;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import java.util.Map;

public record DeploymentIndicatorsDTO(
    long institutions, long programs, Map<EGroupType, Long> groups, long students, long staff) {

  public static DeploymentIndicatorsDTO from(DeploymentIndicators indicators) {
    return new DeploymentIndicatorsDTO(
        indicators.institutions(),
        indicators.programs(),
        indicators.groups(),
        indicators.students(),
        indicators.staff());
  }
}
