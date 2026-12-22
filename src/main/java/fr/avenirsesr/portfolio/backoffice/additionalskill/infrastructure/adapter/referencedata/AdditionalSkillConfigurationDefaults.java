package fr.avenirsesr.portfolio.backoffice.additionalskill.infrastructure.adapter.referencedata;

import fr.avenirsesr.portfolio.backoffice.additionalskill.domain.model.AdditionalSkillConfiguration;
import fr.avenirsesr.portfolio.backoffice.additionalskill.domain.model.AdditionalSkillLevel;
import fr.avenirsesr.portfolio.backoffice.additionalskill.domain.port.input.AdditionalSkillConfigurationService;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.EConfigurationScope;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.output.repository.ConfigurationRepository;
import fr.avenirsesr.portfolio.common.dataset.ReferenceData;
import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Default labels of the additional skill levels. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdditionalSkillConfigurationDefaults implements ReferenceData {
  private final ConfigurationRepository configurationRepository;
  private final AdditionalSkillConfigurationService additionalSkillConfigurationService;

  @Override
  public void initialize() {
    if (configurationRepository.countAllInScope(EConfigurationScope.ADDITIONAL_SKILL) > 0) {
      return;
    }
    var frenchConfig =
        new AdditionalSkillConfiguration(
            new AdditionalSkillLevel("Débutant", "pas beaucoup d'expérience"),
            new AdditionalSkillLevel("Intermédiaire", "un peu d'expérience"),
            new AdditionalSkillLevel("Compétent", "bonne connaissance"),
            new AdditionalSkillLevel("Avancé", "pas mal d'expérience"),
            new AdditionalSkillLevel("Expert", "parfaite maîtrise"));

    var englishConfig =
        new AdditionalSkillConfiguration(
            new AdditionalSkillLevel("Beginner", "not much experience"),
            new AdditionalSkillLevel("Intermediate", "some experience"),
            new AdditionalSkillLevel("Competent", "good knowledge"),
            new AdditionalSkillLevel("Advanced", "quite a lot of experience"),
            new AdditionalSkillLevel("Expert", "perfect mastery"));

    var spanishConfig =
        new AdditionalSkillConfiguration(
            new AdditionalSkillLevel("Principiante", "poca experiencia"),
            new AdditionalSkillLevel("Intermedio", "algo de experiencia"),
            new AdditionalSkillLevel("Competente", "buen conocimiento"),
            new AdditionalSkillLevel("Avanzado", "bastante experiencia"),
            new AdditionalSkillLevel("Experto", "dominio perfecto"));

    additionalSkillConfigurationService.postConfiguration(
        Map.of(
            ELanguage.FRENCH, frenchConfig,
            ELanguage.ENGLISH, englishConfig,
            ELanguage.SPANISH, spanishConfig));

    log.info("✔ Default additional skill levels created");
  }
}
