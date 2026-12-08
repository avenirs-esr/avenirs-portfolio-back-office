package fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.repository;

import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.activated;
import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.affiliatedTo;
import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.createdBefore;
import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.groupInScope;
import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.institutionInScope;
import static fr.avenirsesr.portfolio.backoffice.statistic.infrastructure.adapter.specification.StatisticIndicatorSpecification.withStatuses;

import fr.avenirsesr.portfolio.backoffice.externaluser.infrastructure.adapter.model.ExternalUserEntity;
import fr.avenirsesr.portfolio.backoffice.externaluser.infrastructure.adapter.repository.ExternalUserJpaRepository;
import fr.avenirsesr.portfolio.backoffice.group.infrastructure.adapter.model.GroupEntity;
import fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.repository.InstitutionJpaRepository;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.StatisticUserCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.output.repository.StatisticIndicatorRepository;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class StatisticIndicatorDatabaseRepository implements StatisticIndicatorRepository {

  private final InstitutionJpaRepository institutionJpaRepository;
  private final ExternalUserJpaRepository externalUserJpaRepository;
  private final EntityManager entityManager;

  @Override
  public long countInstitutions(UUID institutionId) {
    return institutionJpaRepository.count(institutionInScope(institutionId));
  }

  @Override
  public Map<EGroupType, Long> countGroupsByType(UUID institutionId) {
    return countBy(GroupEntity.class, "type", EGroupType.class, groupInScope(institutionId));
  }

  @Override
  public long countUsers(StatisticUserCriteria criteria) {
    return externalUserJpaRepository.count(usersMatching(criteria));
  }

  @Override
  public Map<EUserStatus, Long> countUsersByStatus(StatisticUserCriteria criteria) {
    return countBy(ExternalUserEntity.class, "status", EUserStatus.class, usersMatching(criteria));
  }

  private <E, K extends Enum<K>> Map<K, Long> countBy(
      Class<E> entityClass, String attribute, Class<K> keyClass, Specification<E> specification) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Tuple> query = cb.createTupleQuery();
    Root<E> root = query.from(entityClass);
    Path<K> key = root.get(attribute);
    Predicate predicate = specification.toPredicate(root, query, cb);
    query.multiselect(key, cb.count(root)).groupBy(key);
    if (predicate != null) {
      query.where(predicate);
    }

    Map<K, Long> counts = new EnumMap<>(keyClass);
    entityManager
        .createQuery(query)
        .getResultList()
        .forEach(row -> counts.put(row.get(0, keyClass), row.get(1, Long.class)));
    return counts;
  }

  private Specification<ExternalUserEntity> usersMatching(StatisticUserCriteria criteria) {
    List<UUID> programGroupIds =
        criteria.programId() == null
            ? null
            : externalUserJpaRepository.findAllGroupIdsWithSubGroups(List.of(criteria.programId()));

    return withStatuses(criteria.statuses())
        .and(affiliatedTo(criteria.institutionId(), programGroupIds, criteria.category()))
        .and(createdBefore(criteria.createdBefore()))
        .and(activated(criteria.activatedOnly(), criteria.activatedBefore()));
  }
}
