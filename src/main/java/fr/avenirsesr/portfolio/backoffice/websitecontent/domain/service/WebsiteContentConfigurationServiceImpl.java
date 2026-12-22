package fr.avenirsesr.portfolio.backoffice.websitecontent.domain.service;

import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.Configuration;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.EConfigurationScope;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.input.service.ConfigurationTranslationService;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.output.repository.ConfigurationRepository;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.output.serializer.ConfigurationValueSerializer;
import fr.avenirsesr.portfolio.backoffice.websitecontent.domain.model.AlertConfiguration;
import fr.avenirsesr.portfolio.backoffice.websitecontent.domain.model.BuildLifeProjectConfiguration;
import fr.avenirsesr.portfolio.backoffice.websitecontent.domain.model.EWebsiteContentConfiguration;
import fr.avenirsesr.portfolio.backoffice.websitecontent.domain.port.input.WebsiteContentConfigurationService;
import fr.avenirsesr.portfolio.common.configuration.domain.exception.ConfigurationException;
import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class WebsiteContentConfigurationServiceImpl implements WebsiteContentConfigurationService {
  private final ConfigurationRepository configurationRepository;
  private final ConfigurationTranslationService configurationTranslationService;
  private final ConfigurationValueSerializer configurationValueSerializer;

  private BuildLifeProjectConfiguration mapConfigToBuildLifeProjectConfig(
      List<Configuration> configurations) {
    return new BuildLifeProjectConfiguration(
        configurations.stream()
            .filter(c -> c.getKey() == EWebsiteContentConfiguration.BUILD_LIFE_PROJECT_CONTENT)
            .findAny()
            .orElseThrow(
                () ->
                    new ConfigurationException(
                        "Missing website content configuration: BUILD_LIFE_PROJECT_CONTENT"))
            .getValue());
  }

  @Override
  public BuildLifeProjectConfiguration getLifeProjectConfiguration() {
    List<Configuration> configurations =
        configurationRepository.inScope(EConfigurationScope.WEBSITE_CONTENT);

    return new BuildLifeProjectConfiguration(
        configurations.stream()
            .filter(c -> c.getKey() == EWebsiteContentConfiguration.BUILD_LIFE_PROJECT_CONTENT)
            .findAny()
            .orElseThrow(
                () ->
                    new ConfigurationException(
                        "Missing website content configuration: BUILD_LIFE_PROJECT_CONTENT"))
            .getValue());
  }

  @Override
  public Map<ELanguage, BuildLifeProjectConfiguration>
      getLifeProjectConfigurationWithAllTranslations() {
    Map<ELanguage, List<Configuration>> configurationsByLanguage =
        configurationTranslationService.findInScopeWithAllTranslations(
            EConfigurationScope.WEBSITE_CONTENT);

    return configurationsByLanguage.entrySet().stream()
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, entry -> mapConfigToBuildLifeProjectConfig(entry.getValue())));
  }

  @Override
  public void postLifeProjectConfiguration(
      Map<ELanguage, BuildLifeProjectConfiguration> configurations) {
    Map<ELanguage, List<Configuration>> savedConfigurations =
        configurationTranslationService.findInScopeWithAllTranslations(
            EConfigurationScope.WEBSITE_CONTENT);

    Map<ELanguage, List<Configuration>> newTranslatedConfigurations =
        configurations.entrySet().stream()
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> {
                      var language = entry.getKey();
                      var value = entry.getValue().html();
                      var newConfiguration =
                          savedConfigurations.get(language) != null
                                  && savedConfigurations.get(language).stream()
                                      .anyMatch(
                                          c ->
                                              c.getKey()
                                                  == EWebsiteContentConfiguration
                                                      .BUILD_LIFE_PROJECT_CONTENT)
                              ? savedConfigurations.get(language).stream()
                                  .filter(
                                      c ->
                                          c.getKey()
                                              == EWebsiteContentConfiguration
                                                  .BUILD_LIFE_PROJECT_CONTENT)
                                  .findAny()
                                  .orElseThrow(
                                      () ->
                                          new ConfigurationException(
                                              "Missing website content configuration while"
                                                  + " updating: BUILD_LIFE_PROJECT_CONTENT"))
                              : Configuration.create(
                                  UUID.randomUUID(),
                                  EConfigurationScope.WEBSITE_CONTENT,
                                  EWebsiteContentConfiguration.BUILD_LIFE_PROJECT_CONTENT,
                                  value);
                      newConfiguration.setValue(value);
                      return List.of(newConfiguration);
                    }));

    configurationTranslationService.buildAndSaveTranslatedEntities(
        newTranslatedConfigurations, EConfigurationScope.WEBSITE_CONTENT);

    log.info("Added website content configurations : {}", newTranslatedConfigurations);
  }

  private Optional<Configuration> findAlertConfiguration() {
    return configurationRepository.inScope(EConfigurationScope.WEBSITE_CONTENT).stream()
        .filter(c -> c.getKey() == EWebsiteContentConfiguration.ALERT)
        .findAny();
  }

  @Override
  public Optional<AlertConfiguration> getAlertConfiguration() {
    return findAlertConfiguration()
        .map(c -> configurationValueSerializer.deserialize(c.getValue(), AlertConfiguration.class));
  }

  @Override
  public AlertConfiguration putAlertConfiguration(AlertConfiguration alertConfiguration) {
    var value = configurationValueSerializer.serialize(alertConfiguration);
    var configuration =
        findAlertConfiguration()
            .orElseGet(
                () ->
                    Configuration.create(
                        UUID.randomUUID(),
                        EConfigurationScope.WEBSITE_CONTENT,
                        EWebsiteContentConfiguration.ALERT,
                        value));
    configuration.setValue(value);

    var saved = configurationRepository.save(configuration);

    log.info("Alert configuration saved : {}", alertConfiguration);
    return configurationValueSerializer.deserialize(saved.getValue(), AlertConfiguration.class);
  }

  @Override
  public Optional<String> getDisplayedAlertMessage() {
    var now = Instant.now();
    return getAlertConfiguration()
        .filter(alert -> alert.isDisplayedAt(now))
        .map(AlertConfiguration::message);
  }
}
