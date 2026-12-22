package fr.avenirsesr.portfolio.backoffice.configuration.infrastructure.adapter.repository;

import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.Configuration;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.EConfigurationScope;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.output.repository.ConfigurationRepository;
import fr.avenirsesr.portfolio.backoffice.configuration.infrastructure.adapter.mapper.ConfigurationMapper;
import fr.avenirsesr.portfolio.backoffice.configuration.infrastructure.adapter.model.ConfigurationEntity;
import fr.avenirsesr.portfolio.backoffice.configuration.infrastructure.adapter.specification.ConfigurationSpecification;
import fr.avenirsesr.portfolio.common.data.infrastructure.adapter.repository.GenericJpaRepositoryAdapter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ConfigurationDatabaseRepository
    extends GenericJpaRepositoryAdapter<Configuration, ConfigurationEntity>
    implements ConfigurationRepository {
  public ConfigurationDatabaseRepository(ConfigurationJpaRepository jpaRepository) {
    super(jpaRepository, jpaRepository, ConfigurationEntity.class, ConfigurationMapper.INSTANCE);
  }

  @Override
  public List<Configuration> inScope(EConfigurationScope scope) {
    return jpaSpecificationExecutor.findAll(ConfigurationSpecification.inScope(scope)).stream()
        .map(ConfigurationMapper.INSTANCE::toDomain)
        .toList();
  }

  @Override
  public long countAllInScope(EConfigurationScope scope) {
    return jpaSpecificationExecutor.count(ConfigurationSpecification.inScope(scope));
  }

  public List<ConfigurationEntity> inScopeEntities(EConfigurationScope scope) {
    return jpaSpecificationExecutor.findAll(ConfigurationSpecification.inScope(scope));
  }

  public void saveAllEntities(List<ConfigurationEntity> entities) {
    super.saveAllEntities(entities);
  }
}
