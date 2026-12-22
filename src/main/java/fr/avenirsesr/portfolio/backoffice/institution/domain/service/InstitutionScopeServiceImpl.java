package fr.avenirsesr.portfolio.backoffice.institution.domain.service;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.input.ExternalUserAffiliationService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.enums.EInstitutionScope;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionScopeService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class InstitutionScopeServiceImpl implements InstitutionScopeService {
  private final InstitutionRepository institutionRepository;
  private final ExternalUserAffiliationService externalUserAffiliationService;
  private final InstitutionAdministratorService institutionAdministratorService;

  @Override
  public List<Institution> institutionsOf(String eppn, EInstitutionScope scope) {
    return findAllById(
        switch (scope) {
          case LEARNER -> externalUserAffiliationService.studentScope(eppn).institutionIds();
          case STAFF -> externalUserAffiliationService.staffAccessibleInstitutionIds(eppn);
          case ADMINISTRATOR -> institutionAdministratorService.administeredInstitutionIds(eppn);
        });
  }

  @Override
  public List<Institution> findAllById(Collection<UUID> institutionIds) {
    return institutionIds.isEmpty()
        ? List.of()
        : institutionRepository.findAllById(List.copyOf(institutionIds));
  }
}
