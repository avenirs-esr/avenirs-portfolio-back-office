package fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
public class TransactionalInstitutionAdministratorService
    implements InstitutionAdministratorService {

  private InstitutionAdministratorService delegate;

  @Override
  @Transactional(readOnly = true)
  public List<ExternalUser> getInstitutionAdministrators(UUID institutionId) {
    return delegate.getInstitutionAdministrators(institutionId);
  }

  @Override
  @Transactional
  public List<ExternalUser> addInstitutionAdministrators(
      UUID institutionId, List<UUID> externalUserIds) {
    return delegate.addInstitutionAdministrators(institutionId, externalUserIds);
  }

  @Override
  @Transactional
  public List<Institution> designate(UUID userId, List<UUID> institutionIds) {
    return delegate.designate(userId, institutionIds);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UUID> administeredInstitutionIds() {
    return delegate.administeredInstitutionIds();
  }

  @Override
  @Transactional(readOnly = true)
  public List<UUID> administeredInstitutionIds(String eppn) {
    return delegate.administeredInstitutionIds(eppn);
  }

  @Override
  @Transactional(readOnly = true)
  public void requireAdministered(List<UUID> institutionIds) {
    delegate.requireAdministered(institutionIds);
  }
}
