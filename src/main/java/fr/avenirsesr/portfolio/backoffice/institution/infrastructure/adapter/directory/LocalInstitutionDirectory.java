package fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.directory;

import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.enums.EInstitutionScope;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionScopeService;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.input.service.LoggedInExternalUserService;
import fr.avenirsesr.portfolio.backoffice.tool.domain.port.output.InstitutionDirectory;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** The only link from the directory to the platform, as long as they live in the same service. */
@Component
@RequiredArgsConstructor
public class LocalInstitutionDirectory implements InstitutionDirectory {
  private final InstitutionScopeService institutionScopeService;
  private final LoggedInExternalUserService loggedInExternalUserService;

  @Override
  public List<InstitutionReadModel> findAllById(Collection<UUID> institutionIds) {
    return toReadModels(institutionScopeService.findAllById(institutionIds));
  }

  @Override
  public List<InstitutionReadModel> learnerInstitutions() {
    return institutionsOf(EInstitutionScope.LEARNER);
  }

  @Override
  public List<InstitutionReadModel> staffInstitutions() {
    return institutionsOf(EInstitutionScope.STAFF);
  }

  @Override
  public List<InstitutionReadModel> administeredInstitutions() {
    return institutionsOf(EInstitutionScope.ADMINISTRATOR);
  }

  private List<InstitutionReadModel> institutionsOf(EInstitutionScope scope) {
    String eppn = loggedInExternalUserService.getLoggedInExternalUser().getEppn();
    return toReadModels(institutionScopeService.institutionsOf(eppn, scope));
  }

  private static List<InstitutionReadModel> toReadModels(List<Institution> institutions) {
    return institutions.stream().map(InstitutionApplicationMapper::toInstitutionReadModel).toList();
  }
}
