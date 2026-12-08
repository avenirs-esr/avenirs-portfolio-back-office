package fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.dto;

import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicators;

public record AccountIndicatorsDTO(
    long created, long active, long inactive, long removed, long activated, double activationRate) {

  public static AccountIndicatorsDTO from(AccountIndicators indicators) {
    return new AccountIndicatorsDTO(
        indicators.created(),
        indicators.active(),
        indicators.inactive(),
        indicators.removed(),
        indicators.activated(),
        indicators.activationRate());
  }
}
