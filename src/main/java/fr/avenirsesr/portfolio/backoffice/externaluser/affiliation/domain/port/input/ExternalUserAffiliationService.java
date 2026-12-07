package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.input;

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
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.EUniverse;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ExternalUserAffiliationService {

  ExternalUserAffiliation addAffiliation(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category);

  ExternalUserAffiliation addAffiliationFromProvisioning(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category);

  void removeAffiliation(UUID externalUserId, UUID affiliationId);

  void removeAffiliationForProvisioning(UUID externalUserId, UUID affiliationId);

  List<ExternalUserAffiliation> getAffiliations(UUID externalUserId);

  ExternalUserDetail getExternalUserDetail(UUID externalUserId, List<UUID> institutionIds);

  ExternalUserGlobalAuthorization getExternalUserGlobalAuthorization(UUID externalUserId);

  /**
   * Pages over the affiliated users matching the given filters, each of them reported once with
   * every institution, category and group its affiliations attach it to. A non-empty {@code
   * cofolioUniverses} keeps only the users whose Cofolio account owns the record of at least one of
   * those universes.
   */
  PagedResult<AffiliatedExternalUser> findAll(
      String keyword,
      List<EUserCategory> categories,
      List<UUID> institutionIds,
      List<UUID> groupIds,
      List<EUniverse> cofolioUniverses,
      PageCriteria pageCriteria);

  Map<UUID, Integer> countExternalUsersByGroupIdsWithSubGroups(List<UUID> groupIds);

  ExternalUserAffiliationImportSummary createAll(List<ExternalUserAffiliationData> affiliations);

  boolean isAffiliated(ExternalUser externalUser, UUID institutionId);

  boolean staffHasAccess(String eppn, List<UUID> targetInstitutionIds, List<UUID> targetGroupIds);

  List<UUID> staffAccessibleInstitutionIds(ExternalUser externalUser);

  List<UUID> staffAccessibleInstitutionIds(String eppn);

  ExternalUserAffiliationScope studentScope(String eppn);

  StatisticScope statisticScope(String eppn, EUserCategory category);

  StaffAffiliationScope staffScope();

  StaffAffiliationInstitutionsScope staffScopeInstitutions();

  PagedResult<ExternalUser> searchStaff(
      String keyword, List<UUID> institutionIds, List<UUID> groupIds, PageCriteria pageCriteria);
}
