package fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicatorCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.DeploymentIndicators;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.input.StatisticIndicatorService;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
public class TransactionalStatisticIndicatorService implements StatisticIndicatorService {
  private final StatisticIndicatorService delegate;

  @Override
  @Transactional(readOnly = true)
  public DeploymentIndicators deployment(UUID institutionId) {
    return delegate.deployment(institutionId);
  }

  @Override
  @Transactional(readOnly = true)
  public AccountIndicators accounts(AccountIndicatorCriteria criteria) {
    return delegate.accounts(criteria);
  }
}
