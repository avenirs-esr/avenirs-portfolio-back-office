package fr.avenirsesr.portfolio.backoffice.group.infrastructure.adapter.specification;

import fr.avenirsesr.portfolio.backoffice.group.infrastructure.adapter.model.GroupEntity;
import fr.avenirsesr.portfolio.common.group.domain.model.enums.EGroupType;
import fr.avenirsesr.portfolio.common.utils.SearchPredicates;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class GroupSpecification {
  public static Specification<GroupEntity> withInstitutionId(UUID institutionId) {
    if (institutionId == null) {
      return Specification.unrestricted();
    }
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get("institution").get("id"), institutionId);
  }

  public static Specification<GroupEntity> withParentIds(Collection<UUID> parentIds) {
    return (root, query, criteriaBuilder) ->
        parentIds == null || parentIds.isEmpty()
            ? criteriaBuilder.disjunction()
            : root.get("parent").get("id").in(parentIds);
  }

  public static Specification<GroupEntity> withType(List<EGroupType> types) {
    if (types == null || types.isEmpty()) {
      return Specification.unrestricted();
    }
    return (root, query, criteriaBuilder) -> root.get("type").in(types);
  }

  public static Specification<GroupEntity> withNameContaining(String keyword) {
    if (keyword == null || keyword.isBlank()) {
      return Specification.unrestricted();
    }

    return (root, query, criteriaBuilder) ->
        SearchPredicates.search(criteriaBuilder, keyword, List.of(root.get("name")));
  }
}
