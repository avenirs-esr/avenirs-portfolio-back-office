package fr.avenirsesr.portfolio.backoffice.configuration.domain.port.input.service;

import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.Configuration;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.EConfigurationScope;
import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import java.util.List;
import java.util.Map;

public interface ConfigurationTranslationService {
  Map<ELanguage, List<Configuration>> findInScopeWithAllTranslations(EConfigurationScope scope);

  void buildAndSaveTranslatedEntities(
      Map<ELanguage, List<Configuration>> domains, EConfigurationScope scope);
}
