package fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.repository;

import fr.avenirsesr.portfolio.backoffice.tool.domain.model.EToolType;
import fr.avenirsesr.portfolio.backoffice.tool.domain.model.Tool;
import fr.avenirsesr.portfolio.backoffice.tool.domain.port.output.InstitutionDirectory;
import fr.avenirsesr.portfolio.backoffice.tool.domain.port.output.repository.ToolRepository;
import fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.mapper.ToolMapper;
import fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.model.ToolEntity;
import fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.specification.ToolSpecification;
import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import fr.avenirsesr.portfolio.common.data.infrastructure.adapter.repository.GenericJpaRepositoryAdapter;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

/**
 * The institution of a tool is known by its id only. Its name and its type, which gives the type of
 * the tool, come from the {@link InstitutionDirectory}. A tool whose institution no longer exists
 * is not returned.
 */
@Component
public class ToolDatabaseRepository extends GenericJpaRepositoryAdapter<Tool, ToolEntity>
    implements ToolRepository {
  private final InstitutionDirectory institutionDirectory;

  public ToolDatabaseRepository(
      ToolJpaRepository toolJpaRepository, InstitutionDirectory institutionDirectory) {
    super(toolJpaRepository, toolJpaRepository, ToolEntity.class, ToolMapper.INSTANCE);
    this.institutionDirectory = institutionDirectory;
  }

  @Override
  public Tool save(Tool tool) {
    Tool saved = super.save(tool);
    saved.setInstitution(tool.getInstitution().orElse(null));
    return saved;
  }

  @Override
  public Optional<Tool> findById(UUID id) {
    return super.findById(id).flatMap(tool -> withInstitutions(List.of(tool)).stream().findFirst());
  }

  @Override
  public List<Tool> findAllById(List<UUID> ids) {
    return withInstitutions(super.findAllById(ids));
  }

  @Override
  public PagedResult<Tool> findAllNational(PageCriteria pageCriteria) {
    return findAll(ToolSpecification.isNational(), sortedByName(pageCriteria));
  }

  @Override
  public PagedResult<Tool> findAllOfInstitutions(
      Collection<InstitutionReadModel> institutions, EToolType type, PageCriteria pageCriteria) {
    return findPage(ofInstitutions(institutions, type), institutions, pageCriteria);
  }

  @Override
  public PagedResult<Tool> findAllNationalOrOfInstitutions(
      Collection<InstitutionReadModel> institutions, EToolType type, PageCriteria pageCriteria) {
    Specification<ToolEntity> ofInstitutions = ofInstitutions(institutions, type);
    return findPage(
        type == null || type == EToolType.NATIONAL
            ? ToolSpecification.isNational().or(ofInstitutions)
            : ofInstitutions,
        institutions,
        pageCriteria);
  }

  private PagedResult<Tool> findPage(
      Specification<ToolEntity> specification,
      Collection<InstitutionReadModel> institutions,
      PageCriteria pageCriteria) {
    PagedResult<Tool> page = findAll(specification, sortedByName(pageCriteria));
    return new PagedResult<>(withInstitutions(page.content(), institutions), page.pageInfo());
  }

  private static Specification<ToolEntity> ofInstitutions(
      Collection<InstitutionReadModel> institutions, EToolType type) {
    return ToolSpecification.withInstitutionIds(
        institutions.stream()
            .filter(institution -> type == null || institution.type() == institutionTypeOf(type))
            .map(InstitutionReadModel::id)
            .toList());
  }

  private static EInstitutionType institutionTypeOf(EToolType type) {
    return switch (type) {
      case NATIONAL -> null;
      case REGIONAL -> EInstitutionType.PRIMARY;
      case LOCAL -> EInstitutionType.SECONDARY;
    };
  }

  private List<Tool> withInstitutions(List<Tool> tools) {
    List<UUID> institutionIds =
        tools.stream()
            .map(tool -> tool.getInstitution().map(InstitutionReadModel::id).orElse(null))
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    return withInstitutions(
        tools,
        institutionIds.isEmpty() ? List.of() : institutionDirectory.findAllById(institutionIds));
  }

  private static List<Tool> withInstitutions(
      List<Tool> tools, Collection<InstitutionReadModel> institutions) {
    Map<UUID, InstitutionReadModel> byId =
        institutions.stream()
            .collect(Collectors.toMap(InstitutionReadModel::id, Function.identity(), (a, b) -> a));
    tools.forEach(
        tool ->
            tool.getInstitution()
                .map(InstitutionReadModel::id)
                .filter(byId::containsKey)
                .ifPresent(id -> tool.setInstitution(byId.get(id))));
    return tools.stream()
        .filter(tool -> tool.getInstitution().map(i -> i.type() != null).orElse(true))
        .toList();
  }

  private static PageRequest sortedByName(PageCriteria pageCriteria) {
    return PageRequest.of(
        pageCriteria.page(),
        pageCriteria.pageSize(),
        Sort.by(Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id")));
  }
}
