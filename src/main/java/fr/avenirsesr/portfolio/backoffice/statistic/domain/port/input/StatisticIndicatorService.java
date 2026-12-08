package fr.avenirsesr.portfolio.backoffice.statistic.domain.port.input;

import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicatorCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.DeploymentIndicators;
import java.util.UUID;

public interface StatisticIndicatorService {

  DeploymentIndicators deployment(UUID institutionId);

  AccountIndicators accounts(AccountIndicatorCriteria criteria);
}
