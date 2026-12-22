package fr.avenirsesr.portfolio.backoffice.trace.infrastructure.adapter.referencedata;

import fr.avenirsesr.portfolio.backoffice.configuration.domain.model.EConfigurationScope;
import fr.avenirsesr.portfolio.backoffice.configuration.domain.port.output.repository.ConfigurationRepository;
import fr.avenirsesr.portfolio.backoffice.trace.domain.port.input.TraceConfigurationService;
import fr.avenirsesr.portfolio.common.configuration.domain.model.TraceConfiguration;
import fr.avenirsesr.portfolio.common.dataset.ReferenceData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Default lifetime of the traces, which the services cannot do without. */
@Slf4j
@Component
@RequiredArgsConstructor
public class TraceConfigurationDefaults implements ReferenceData {
  private final ConfigurationRepository configurationRepository;
  private final TraceConfigurationService traceConfigurationService;

  @Override
  public void initialize() {
    if (configurationRepository.countAllInScope(EConfigurationScope.TRACE) > 0) {
      return;
    }
    var config = new TraceConfiguration(90, 10, 5);

    traceConfigurationService.postTraceConfiguration(config);

    log.info("✔ Default trace configuration created: {}", config);
  }
}
