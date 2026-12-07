package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.service;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.exception.ExternalUserAffiliationCategoryNotAllowedException;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.exception.ExternalUserAffiliationNotFoundException;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliatedExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeInstitution;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeNode;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.EAffiliationScopeNodeType;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliation;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationData;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationImportFailure;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationImportSummary;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliationScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserDetail;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserGlobalAuthorization;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StaffAffiliationInstitutionsScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StaffAffiliationScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.StatisticScope;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.input.ExternalUserAffiliationService;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.output.repository.ExternalUserAffiliationRepository;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.CofolioProfile;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.backoffice.group.domain.exception.GroupNotFoundException;
import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.input.GroupService;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionService;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.input.service.LoggedInExternalUserService;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client.AvenirsApiClient;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client.AvenirsSecurityClient;
import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PageInfo;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.ERole;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.EUniverse;
import fr.avenirsesr.portfolio.common.security.domain.exception.UserNotAuthorizedException;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class ExternalUserAffiliationServiceImpl implements ExternalUserAffiliationService {

  private final ExternalUserAffiliationRepository externalUserAffiliationRepository;
  private final ExternalUserRepository externalUserRepository;
  private final InstitutionRepository institutionRepository;
  private final GroupRepository groupRepository;
  private final InstitutionService institutionService;
  private final GroupService groupService;
  private final LoggedInExternalUserService loggedInExternalUserService;
  private final AvenirsSecurityClient avenirsSecurityClient;
  private final AvenirsApiClient avenirsApiClient;
  private final InstitutionAdministratorService institutionAdministratorService;

  private ExternalUserAffiliation addAffiliationInternal(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {

    ExternalUser externalUser =
        externalUserRepository
            .findById(externalUserId)
            .orElseThrow(ExternalUserNotFoundException::new);

    Institution institution =
        institutionRepository
            .findById(institutionId)
            .orElseThrow(InstitutionNotFoundException::new);

    Group group =
        groupId != null
            ? groupRepository.findById(groupId).orElseThrow(GroupNotFoundException::new)
            : null;

    return findOrCreate(externalUser, institution, group, category).affiliation();
  }

  @Override
  public ExternalUserAffiliation addAffiliation(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {
    institutionAdministratorService.requireAdministered(List.of(institutionId));

    return addAffiliationInternal(externalUserId, institutionId, groupId, category);
  }

  @Override
  public ExternalUserAffiliation addAffiliationFromProvisioning(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {

    return addAffiliationInternal(externalUserId, institutionId, groupId, category);
  }

  private ExternalUserAffiliation findAffiliation(UUID externalUserId, UUID affiliationId) {
    return externalUserAffiliationRepository
        .findById(affiliationId)
        .filter(a -> a.getExternalUser().getId().equals(externalUserId))
        .orElseThrow(ExternalUserAffiliationNotFoundException::new);
  }

  @Override
  public void removeAffiliation(UUID externalUserId, UUID affiliationId) {
    ExternalUserAffiliation affiliation = findAffiliation(externalUserId, affiliationId);

    institutionAdministratorService.requireAdministered(
        List.of(affiliation.getInstitution().getId()));

    externalUserAffiliationRepository.removeFromDatabase(affiliation);
  }

  @Override
  public void removeAffiliationForProvisioning(UUID externalUserId, UUID affiliationId) {
    ExternalUserAffiliation affiliation = findAffiliation(externalUserId, affiliationId);

    externalUserAffiliationRepository.removeFromDatabase(affiliation);
  }

  @Override
  public List<ExternalUserAffiliation> getAffiliations(UUID externalUserId) {
    externalUserRepository.findById(externalUserId).orElseThrow(ExternalUserNotFoundException::new);

    return externalUserAffiliationRepository.findAllByExternalUserId(externalUserId);
  }

  @Override
  public ExternalUserDetail getExternalUserDetail(UUID externalUserId, List<UUID> institutionIds) {
    ExternalUser externalUser =
        externalUserRepository
            .findById(externalUserId)
            .orElseThrow(ExternalUserNotFoundException::new);
    requireAdministered(institutionIds, null);

    List<UUID> scopedInstitutionIds = scopedInstitutionIds(institutionIds);
    AffiliatedExternalUser affiliatedExternalUser =
        toAffiliatedExternalUsers(List.of(externalUser), scopedInstitutionIds).get(0);

    if (affiliatedExternalUser.institutions().isEmpty()) {
      log.warn(
          "Staff {} has no access to any institution of external user {} within {}",
          loggedInExternalUserService.getLoggedInExternalUser().getId(),
          externalUserId,
          scopedInstitutionIds);
      throw new UserNotAuthorizedException(
          "The external user does not belong to an institution the user is affiliated to");
    }

    return new ExternalUserDetail(
        externalUser, affiliatedExternalUser.institutions(), affiliatedExternalUser.groups());
  }

  @Override
  public ExternalUserGlobalAuthorization getExternalUserGlobalAuthorization(UUID externalUserId) {
    ExternalUser externalUser = getExternalUserDetail(externalUserId, List.of()).externalUser();

    Set<ERole> roles = avenirsSecurityClient.findRolesByLogin(externalUser.getEppn());

    return new ExternalUserGlobalAuthorization(roles, EUniverse.of(roles));
  }

  @Override
  public PagedResult<AffiliatedExternalUser> findAll(
      String keyword,
      List<EUserCategory> categories,
      List<UUID> institutionIds,
      List<UUID> groupIds,
      List<EUniverse> cofolioUniverses,
      PageCriteria pageCriteria) {

    requireAdministered(institutionIds, groupIds);

    List<UUID> scopedInstitutionIds = scopedInstitutionIds(institutionIds);

    if (scopedInstitutionIds.isEmpty()) {
      return new PagedResult<>(
          List.of(), new PageInfo(pageCriteria.page(), pageCriteria.pageSize(), 0));
    }

    if (isEmpty(cofolioUniverses)) {
      return findPage(keyword, categories, scopedInstitutionIds, groupIds, pageCriteria);
    }

    return findWithCofolioProfile(
        keyword, categories, scopedInstitutionIds, groupIds, cofolioUniverses, pageCriteria);
  }

  private PagedResult<AffiliatedExternalUser> findPage(
      String keyword,
      List<EUserCategory> categories,
      List<UUID> institutionIds,
      List<UUID> groupIds,
      PageCriteria pageCriteria) {
    PagedResult<ExternalUser> externalUsers =
        externalUserRepository.findAllAffiliated(
            keyword, categories, institutionIds, groupIds, pageCriteria);

    return new PagedResult<>(
        toAffiliatedExternalUsers(externalUsers.content(), institutionIds),
        externalUsers.pageInfo());
  }

  private PagedResult<AffiliatedExternalUser> findWithCofolioProfile(
      String keyword,
      List<EUserCategory> categories,
      List<UUID> institutionIds,
      List<UUID> groupIds,
      List<EUniverse> cofolioUniverses,
      PageCriteria pageCriteria) {
    List<ExternalUser> affiliated =
        externalUserRepository.findAllAffiliated(keyword, categories, institutionIds, groupIds);
    Map<String, CofolioProfile> profiles =
        avenirsApiClient.findByEppns(
            affiliated.stream().map(ExternalUser::getEppn).distinct().toList());
    List<ExternalUser> matching =
        affiliated.stream()
            .filter(user -> matches(profiles.get(user.getEppn()), cofolioUniverses))
            .toList();

    int from = Math.min(pageCriteria.page() * pageCriteria.pageSize(), matching.size());
    int to = Math.min(from + pageCriteria.pageSize(), matching.size());
    return new PagedResult<>(
        toAffiliatedExternalUsers(matching.subList(from, to), institutionIds),
        new PageInfo(pageCriteria.page(), pageCriteria.pageSize(), matching.size()));
  }

  private static boolean matches(CofolioProfile profile, List<EUniverse> universes) {
    return profile != null
        && profile.userId() != null
        && universes.stream().anyMatch(profile.universes()::contains);
  }

  private List<AffiliatedExternalUser> toAffiliatedExternalUsers(
      List<ExternalUser> externalUsers, List<UUID> scopedInstitutionIds) {
    List<ExternalUserAffiliation> affiliations =
        externalUserAffiliationRepository.findAllByExternalUserIds(
            externalUsers.stream().map(ExternalUser::getId).toList());
    Set<UUID> accessibleInstitutionIds =
        affiliations.stream()
            .map(affiliation -> affiliation.getInstitution().getId())
            .distinct()
            .filter(id -> institutionService.staffHasAccess(scopedInstitutionIds, List.of(id)))
            .collect(Collectors.toSet());
    Map<UUID, List<ExternalUserAffiliation>> affiliationsByExternalUserId =
        affiliations.stream()
            .filter(
                affiliation ->
                    accessibleInstitutionIds.contains(affiliation.getInstitution().getId()))
            .collect(Collectors.groupingBy(affiliation -> affiliation.getExternalUser().getId()));

    return externalUsers.stream()
        .map(
            externalUser ->
                toAffiliatedExternalUser(
                    externalUser,
                    affiliationsByExternalUserId.getOrDefault(externalUser.getId(), List.of())))
        .toList();
  }

  private static AffiliatedExternalUser toAffiliatedExternalUser(
      ExternalUser externalUser, List<ExternalUserAffiliation> affiliations) {
    Map<UUID, Institution> institutionsById = new LinkedHashMap<>();
    affiliations.forEach(
        affiliation ->
            institutionsById.putIfAbsent(
                affiliation.getInstitution().getId(), affiliation.getInstitution()));

    return new AffiliatedExternalUser(
        externalUser,
        affiliations.stream()
            .map(ExternalUserAffiliation::getCategory)
            .distinct()
            .sorted()
            .toList(),
        institutionsById.values().stream()
            .sorted(Comparator.comparing(Institution::getName, String.CASE_INSENSITIVE_ORDER))
            .toList(),
        groupsWithAncestors(affiliations));
  }

  private static List<Group> groupsWithAncestors(List<ExternalUserAffiliation> affiliations) {
    Map<UUID, Group> groupsById = new LinkedHashMap<>();

    for (ExternalUserAffiliation affiliation : affiliations) {
      Optional<Group> current = Optional.ofNullable(affiliation.getGroup());
      while (current.isPresent()
          && groupsById.putIfAbsent(current.get().getId(), current.get()) == null) {
        current = current.get().getParent();
      }
    }

    return groupsById.values().stream()
        .sorted(Comparator.comparing(Group::getName, String.CASE_INSENSITIVE_ORDER))
        .toList();
  }

  private void requireAdministered(List<UUID> institutionIds, List<UUID> groupIds) {
    if (isEmpty(institutionIds) && isEmpty(groupIds)) {
      return;
    }

    List<UUID> targetInstitutionIds = new ArrayList<>();

    if (!isEmpty(institutionIds)) {
      targetInstitutionIds.addAll(institutionIds);
    }
    if (!isEmpty(groupIds)) {
      List<Group> groups = groupRepository.findAllById(groupIds);
      if (groups.size() != groupIds.stream().distinct().count()) {
        throw new GroupNotFoundException();
      }
      targetInstitutionIds.addAll(
          groups.stream().map(group -> group.getInstitution().getId()).toList());
    }
    institutionAdministratorService.requireAdministered(targetInstitutionIds);
  }

  private List<UUID> scopedInstitutionIds(List<UUID> institutionIds) {
    return isEmpty(institutionIds)
        ? institutionAdministratorService.administeredInstitutionIds()
        : institutionIds;
  }

  @Override
  public Map<UUID, Integer> countExternalUsersByGroupIdsWithSubGroups(List<UUID> groupIds) {
    return externalUserRepository.countAllByGroupIdsWithSubGroups(groupIds);
  }

  @Override
  public ExternalUserAffiliationImportSummary createAll(
      List<ExternalUserAffiliationData> affiliations) {
    List<ExternalUserAffiliation> created = new ArrayList<>();
    List<ExternalUserAffiliation> existing = new ArrayList<>();
    List<ExternalUserAffiliationImportFailure> failed = new ArrayList<>();

    for (ExternalUserAffiliationData data : affiliations) {
      try {
        UpsertResult result = upsertByNaturalKeys(data);
        if (result.created()) {
          created.add(result.affiliation());
        } else {
          existing.add(result.affiliation());
        }
      } catch (BusinessException e) {
        log.warn(
            "Failed to import affiliation for eppn {} / institution {} / group {} / category {}:"
                + " {}",
            data.eppn(),
            data.institutionUAI(),
            data.groupIdSISco(),
            data.category(),
            e.getMessage());
        failed.add(
            new ExternalUserAffiliationImportFailure(
                data.eppn(),
                data.institutionUAI(),
                data.groupIdSISco(),
                data.category(),
                e.getMessage()));
      }
    }

    return new ExternalUserAffiliationImportSummary(created, existing, failed);
  }

  @Override
  public boolean isAffiliated(ExternalUser externalUser, UUID institutionId) {
    if (externalUser == null || institutionId == null) {
      return false;
    }

    return externalUserAffiliationRepository.findAllByExternalUserId(externalUser.getId()).stream()
        .map(ExternalUserAffiliation::getInstitution)
        .anyMatch(institution -> institutionId.equals(institution.getId()));
  }

  @Override
  public boolean staffHasAccess(
      String eppn, List<UUID> targetInstitutionIds, List<UUID> targetGroupIds) {
    ExternalUser externalUser = findExternalUserByEppn(eppn);

    boolean institutionsOk =
        isEmpty(targetInstitutionIds)
            || institutionService.staffHasAccess(
                institutionIdsOf(externalUser.getId(), EUserCategory.STAFF), targetInstitutionIds);
    boolean groupsOk =
        isEmpty(targetGroupIds)
            || groupService.staffHasAccess(
                groupIdsOf(externalUser.getId(), EUserCategory.STAFF), targetGroupIds);

    return institutionsOk && groupsOk;
  }

  @Override
  public List<UUID> staffAccessibleInstitutionIds(ExternalUser externalUser) {
    Set<UUID> accessibleIds =
        new LinkedHashSet<>(institutionIdsOf(externalUser.getId(), EUserCategory.STAFF));
    List<UUID> currentLevelIds = List.copyOf(accessibleIds);
    while (!currentLevelIds.isEmpty()) {
      currentLevelIds =
          institutionRepository.findAllByParentIds(currentLevelIds).stream()
              .map(Institution::getId)
              .filter(accessibleIds::add)
              .toList();
    }

    return List.copyOf(accessibleIds);
  }

  @Override
  public List<UUID> staffAccessibleInstitutionIds(String eppn) {
    return staffAccessibleInstitutionIds(findExternalUserByEppn(eppn));
  }

  @Override
  public ExternalUserAffiliationScope studentScope(String eppn) {
    ExternalUser externalUser = findExternalUserByEppn(eppn);

    List<UUID> affiliatedInstitutionIds =
        institutionIdsOf(externalUser.getId(), EUserCategory.STUDENT);
    List<UUID> affiliatedGroupIds = groupIdsOf(externalUser.getId(), EUserCategory.STUDENT);

    return new ExternalUserAffiliationScope(
        institutionService.studentAccessibleIds(affiliatedInstitutionIds),
        groupService.studentAccessibleIds(affiliatedGroupIds));
  }

  @Override
  public StatisticScope statisticScope(String eppn, EUserCategory category) {
    ExternalUser externalUser = findExternalUserByEppn(eppn);

    return new StatisticScope(
        singleOrNull(institutionIdsOf(externalUser.getId(), category)),
        singleOrNull(
            groupIdsOf(externalUser.getId(), category).stream()
                .map(groupService::findProgramOf)
                .filter(group -> group.getType() == EGroupType.PROGRAM)
                .map(Group::getId)
                .distinct()
                .toList()));
  }

  @Override
  public StaffAffiliationScope staffScope() {
    ExternalUser externalUser = loggedInExternalUserService.getLoggedInExternalUser();

    List<UUID> affiliatedInstitutionIds =
        institutionIdsOf(externalUser.getId(), EUserCategory.STAFF);
    List<UUID> affiliatedGroupIds = groupIdsOf(externalUser.getId(), EUserCategory.STAFF);

    return new StaffAffiliationScope(
        institutionRepository.findAllById(affiliatedInstitutionIds).stream()
            .map(this::toInstitutionItem)
            .map(root -> toScopeTree(root, this::findScopeInstitutionChildren))
            .toList(),
        groupRepository.findAllById(affiliatedGroupIds).stream()
            .map(this::toGroupItem)
            .map(root -> toScopeTree(root, this::findGroupChildren))
            .toList());
  }

  @Override
  public StaffAffiliationInstitutionsScope staffScopeInstitutions() {

    List<Institution> institutions =
        institutionRepository.findAllById(
            staffAccessibleInstitutionIds(loggedInExternalUserService.getLoggedInExternalUser()));

    Map<EInstitutionType, List<AffiliationScopeInstitution>> institutionsByType =
        institutions.stream()
            .collect(
                Collectors.groupingBy(
                    Institution::getType,
                    Collectors.mapping(this::toScopeInstitutionItem, Collectors.toList())));

    return new StaffAffiliationInstitutionsScope(
        institutionsByType.getOrDefault(EInstitutionType.PRIMARY, List.of()),
        institutionsByType.getOrDefault(EInstitutionType.SECONDARY, List.of()));
  }

  @Override
  public PagedResult<ExternalUser> searchStaff(
      String keyword, List<UUID> institutionIds, List<UUID> groupIds, PageCriteria pageCriteria) {

    return externalUserRepository.findAllAffiliated(
        keyword, List.of(EUserCategory.STAFF), institutionIds, groupIds, pageCriteria);
  }

  private ExternalUser findExternalUserByEppn(String eppn) {
    return externalUserRepository.findByEppn(eppn).orElseThrow(ExternalUserNotFoundException::new);
  }

  private ScopeItem toInstitutionItem(Institution institution) {
    return new ScopeItem(
        institution.getId(),
        institution.getName(),
        EAffiliationScopeNodeType.valueOf(institution.getType().name()),
        institution.getParent().map(Institution::getId).orElse(null));
  }

  private AffiliationScopeInstitution toScopeInstitutionItem(Institution institution) {
    return new AffiliationScopeInstitution(institution.getId(), institution.getName());
  }

  private ScopeItem toGroupItem(Group group) {
    return new ScopeItem(
        group.getId(),
        group.getName(),
        EAffiliationScopeNodeType.valueOf(group.getType().name()),
        group.getParent().map(Group::getId).orElse(null));
  }

  private List<ScopeItem> findScopeInstitutionChildren(Collection<UUID> parentIds) {
    return institutionRepository.findAllByParentIds(parentIds).stream()
        .map(this::toInstitutionItem)
        .toList();
  }

  private List<ScopeItem> findGroupChildren(Collection<UUID> parentIds) {
    return groupRepository.findAllByParentIds(parentIds).stream().map(this::toGroupItem).toList();
  }

  private AffiliationScopeNode toScopeTree(
      ScopeItem root, Function<Collection<UUID>, List<ScopeItem>> childrenLoader) {
    Map<UUID, List<ScopeItem>> childrenByParentId = new HashMap<>();
    Set<UUID> visited = new HashSet<>(Set.of(root.id()));
    List<UUID> currentLevelIds = List.of(root.id());

    while (!currentLevelIds.isEmpty()) {
      List<ScopeItem> children =
          childrenLoader.apply(currentLevelIds).stream()
              .filter(child -> visited.add(child.id()))
              .toList();
      children.forEach(
          child ->
              childrenByParentId
                  .computeIfAbsent(child.parentId(), k -> new ArrayList<>())
                  .add(child));
      currentLevelIds = children.stream().map(ScopeItem::id).toList();
    }

    return toScopeNode(root, childrenByParentId);
  }

  private AffiliationScopeNode toScopeNode(
      ScopeItem item, Map<UUID, List<ScopeItem>> childrenByParentId) {
    List<AffiliationScopeNode> children =
        childrenByParentId.getOrDefault(item.id(), List.of()).stream()
            .map(child -> toScopeNode(child, childrenByParentId))
            .toList();

    return new AffiliationScopeNode(item.id(), item.name(), item.type(), children);
  }

  private record ScopeItem(UUID id, String name, EAffiliationScopeNodeType type, UUID parentId) {}

  private List<UUID> institutionIdsOf(UUID externalUserId, EUserCategory category) {
    return externalUserAffiliationRepository.findDistinctInstitutionIds(externalUserId, category);
  }

  private List<UUID> groupIdsOf(UUID externalUserId, EUserCategory category) {
    return externalUserAffiliationRepository.findDistinctGroupIds(externalUserId, category);
  }

  private static UUID singleOrNull(List<UUID> ids) {
    return ids.size() == 1 ? ids.getFirst() : null;
  }

  private static boolean isEmpty(List<?> values) {
    return values == null || values.isEmpty();
  }

  /**
   * Resolves the external user, institution and group from their natural keys, then finds or
   * creates the affiliation.
   */
  private UpsertResult upsertByNaturalKeys(ExternalUserAffiliationData data) {
    ExternalUser externalUser =
        externalUserRepository
            .findByEppn(data.eppn())
            .orElseThrow(ExternalUserNotFoundException::new);
    Institution institution =
        institutionRepository
            .findByUai(data.institutionUAI())
            .orElseThrow(InstitutionNotFoundException::new);
    Group group =
        data.groupIdSISco() != null
            ? groupRepository
                .findByIdSISco(data.groupIdSISco())
                .orElseThrow(GroupNotFoundException::new)
            : null;

    return findOrCreate(externalUser, institution, group, data.category());
  }

  private UpsertResult findOrCreate(
      ExternalUser externalUser, Institution institution, Group group, EUserCategory category) {
    requireCategoryAllowed(externalUser, category);

    UUID groupId = group != null ? group.getId() : null;

    return externalUserAffiliationRepository
        .findByExternalUserIdAndInstitutionIdAndGroupIdAndCategory(
            externalUser.getId(), institution.getId(), groupId, category)
        .map(affiliation -> new UpsertResult(affiliation, false))
        .orElseGet(
            () ->
                new UpsertResult(
                    externalUserAffiliationRepository.save(
                        ExternalUserAffiliation.create(externalUser, institution, group, category)),
                    true));
  }

  private void requireCategoryAllowed(ExternalUser externalUser, EUserCategory category) {
    if (category == null || !externalUser.getCategories().contains(category)) {
      throw new ExternalUserAffiliationCategoryNotAllowedException();
    }
  }

  private record UpsertResult(ExternalUserAffiliation affiliation, boolean created) {}
}
