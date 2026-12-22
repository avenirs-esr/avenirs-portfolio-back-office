package fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.backoffice.tool.domain.port.input.ToolService;
import fr.avenirsesr.portfolio.backoffice.tool.domain.port.output.InstitutionDirectory;
import fr.avenirsesr.portfolio.backoffice.tool.domain.port.output.repository.ToolRepository;
import fr.avenirsesr.portfolio.backoffice.tool.domain.service.ToolServiceImpl;
import fr.avenirsesr.portfolio.common.file.domain.port.input.FileResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ToolServiceConfig {
  private final ToolRepository toolRepository;
  private final InstitutionDirectory institutionDirectory;
  private final FileResourceService fileResourceService;

  @Bean
  public ToolService toolService() {
    return new TransactionalToolService(
        new ToolServiceImpl(toolRepository, institutionDirectory, fileResourceService));
  }
}
