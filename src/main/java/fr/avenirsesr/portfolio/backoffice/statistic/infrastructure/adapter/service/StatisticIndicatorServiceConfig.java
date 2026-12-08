package fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.input.StatisticIndicatorService;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository.StatisticIndicatorRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.service.StatisticIndicatorServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@AllArgsConstructor
public class StatisticIndicatorServiceConfig {
  private final StatisticIndicatorRepository statisticIndicatorRepository;
  private final InstitutionRepository institutionRepository;
  private final GroupRepository groupRepository;

  @Bean
  public StatisticIndicatorService statisticIndicatorService() {
    return new TransactionalStatisticIndicatorService(
        new StatisticIndicatorServiceImpl(
            statisticIndicatorRepository, institutionRepository, groupRepository));
  }
}
