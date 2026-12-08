package fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.infrastructure.adapter.model.ExternalUserAffiliationEntity;
import fr.avenirsesr.portfolio.backoffice.externaluser.infrastructure.adapter.model.ExternalUserEntity;
import fr.avenirsesr.portfolio.backoffice.group.infrastructure.adapter.model.GroupEntity;
import fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.model.InstitutionEntity;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class StatisticIndicatorSpecification {

  private StatisticIndicatorSpecification() {}

  public static Specification<InstitutionEntity> institutionInScope(UUID institutionId) {
    if (institutionId == null) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> inInstitutionScope(cb, root, institutionId);
  }

  public static Specification<GroupEntity> groupInScope(UUID institutionId) {
    if (institutionId == null) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> inInstitutionScope(cb, root.get("institution"), institutionId);
  }

  public static Specification<ExternalUserEntity> withStatuses(Collection<EUserStatus> statuses) {
    if (statuses == null || statuses.isEmpty()) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> root.get("status").in(statuses);
  }

  public static Specification<ExternalUserEntity> affiliatedTo(
      UUID institutionId, Collection<UUID> groupIds, EUserCategory category) {
    if (institutionId == null && groupIds == null && category == null) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> {
      Subquery<UUID> subquery = query.subquery(UUID.class);
      Root<ExternalUserAffiliationEntity> affiliation =
          subquery.from(ExternalUserAffiliationEntity.class);
      subquery.select(affiliation.get("id"));

      List<Predicate> predicates = new ArrayList<>();
      predicates.add(cb.equal(affiliation.get("externalUser"), root));
      if (institutionId != null) {
        predicates.add(inInstitutionScope(cb, affiliation.get("institution"), institutionId));
      }
      if (groupIds != null) {
        predicates.add(affiliation.get("group").get("id").in(groupIds));
      }
      if (category != null) {
        predicates.add(cb.equal(affiliation.get("category"), category));
      }
      subquery.where(predicates.toArray(Predicate[]::new));

      return cb.exists(subquery);
    };
  }

  public static Specification<ExternalUserEntity> createdBefore(Instant before) {
    if (before == null) {
      return Specification.unrestricted();
    }
    return (root, query, cb) -> cb.lessThan(root.get("createdAt"), before);
  }

  public static Specification<ExternalUserEntity> activated(boolean activatedOnly, Instant before) {
    if (!activatedOnly) {
      return Specification.unrestricted();
    }
    return (root, query, cb) ->
        before == null
            ? cb.isNotNull(root.get("activatedAt"))
            : cb.lessThan(root.get("activatedAt"), before);
  }

  private static Predicate inInstitutionScope(
      CriteriaBuilder cb, Path<?> institution, UUID institutionId) {
    return cb.or(
        cb.equal(institution.get("id"), institutionId),
        cb.equal(institution.get("parent").get("id"), institutionId));
  }
}
