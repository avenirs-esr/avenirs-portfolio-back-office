package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliatedExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliation;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationData;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationImportSummary;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserDetail;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserGlobalAuthorization;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StaffAffiliationInstitutionsScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StaffAffiliationScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StatisticScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.input.ExternalUserAffiliationService;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.EUniverse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Wraps the domain {@link ExternalUserAffiliationService} to add transaction boundaries around the
 * find-or-create logic and the multi-query reads, keeping the Spring transaction dependency out of
 * the domain layer.
 */
@AllArgsConstructor
public class TransactionalExternalUserAffiliationService implements ExternalUserAffiliationService {
  private final ExternalUserAffiliationService delegate;

  @Override
  @Transactional
  public ExternalUserAffiliation addAffiliation(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {
    return delegate.addAffiliation(externalUserId, institutionId, groupId, category);
  }

  @Override
  @Transactional
  public ExternalUserAffiliation addAffiliationFromProvisioning(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {
    return delegate.addAffiliationFromProvisioning(
        externalUserId, institutionId, groupId, category);
  }

  @Override
  @Transactional
  public void removeAffiliation(UUID externalUserId, UUID affiliationId) {
    delegate.removeAffiliation(externalUserId, affiliationId);
  }

  @Override
  @Transactional
  public void removeAffiliationForProvisioning(UUID externalUserId, UUID affiliationId) {
    delegate.removeAffiliationForProvisioning(externalUserId, affiliationId);
  }

  @Override
  public List<ExternalUserAffiliation> getAffiliations(UUID externalUserId) {
    return delegate.getAffiliations(externalUserId);
  }

  @Override
  public ExternalUserDetail getExternalUserDetail(UUID externalUserId, List<UUID> institutionIds) {
    return delegate.getExternalUserDetail(externalUserId, institutionIds);
  }

  @Override
  public ExternalUserGlobalAuthorization getExternalUserGlobalAuthorization(UUID externalUserId) {
    return delegate.getExternalUserGlobalAuthorization(externalUserId);
  }

  @Override
  @Transactional(readOnly = true)
  public PagedResult<AffiliatedExternalUser> findAll(
      String keyword,
      List<EUserCategory> categories,
      List<UUID> institutionIds,
      List<UUID> groupIds,
      List<EUniverse> cofolioUniverses,
      PageCriteria pageCriteria) {
    return delegate.findAll(
        keyword, categories, institutionIds, groupIds, cofolioUniverses, pageCriteria);
  }

  @Override
  public Map<UUID, Integer> countExternalUsersByGroupIdsWithSubGroups(List<UUID> groupIds) {
    return delegate.countExternalUsersByGroupIdsWithSubGroups(groupIds);
  }

  @Override
  @Transactional
  public ExternalUserAffiliationImportSummary createAll(
      List<ExternalUserAffiliationData> affiliations) {
    return delegate.createAll(affiliations);
  }

  @Override
  public boolean isAffiliated(ExternalUser externalUser, UUID institutionId) {
    return delegate.isAffiliated(externalUser, institutionId);
  }

  @Override
  public boolean staffHasAccess(
      String eppn, List<UUID> targetInstitutionIds, List<UUID> targetGroupIds) {
    return delegate.staffHasAccess(eppn, targetInstitutionIds, targetGroupIds);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UUID> staffAccessibleInstitutionIds(ExternalUser externalUser) {
    return delegate.staffAccessibleInstitutionIds(externalUser);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UUID> staffAccessibleInstitutionIds(String eppn) {
    return delegate.staffAccessibleInstitutionIds(eppn);
  }

  @Override
  public ExternalUserAffiliationScope studentScope(String eppn) {
    return delegate.studentScope(eppn);
  }

  @Override
  @Transactional(readOnly = true)
  public StatisticScope statisticScope(String eppn, EUserCategory category) {
    return delegate.statisticScope(eppn, category);
  }

  @Override
  public StaffAffiliationScope staffScope() {
    return delegate.staffScope();
  }

  @Override
  public StaffAffiliationInstitutionsScope staffScopeInstitutions() {
    return delegate.staffScopeInstitutions();
  }

  @Override
  @Transactional(readOnly = true)
  public PagedResult<ExternalUser> searchStaff(
      String keyword, List<UUID> institutionIds, List<UUID> groupIds, PageCriteria pageCriteria) {
    return delegate.searchStaff(keyword, institutionIds, groupIds, pageCriteria);
  }
}
