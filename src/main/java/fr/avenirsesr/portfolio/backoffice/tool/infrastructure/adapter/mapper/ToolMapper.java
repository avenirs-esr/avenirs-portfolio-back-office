package fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.tool.domain.model.Tool;
import fr.avenirsesr.portfolio.backoffice.tool.infrastructure.adapter.model.ToolEntity;
import fr.avenirsesr.portfolio.common.data.infrastructure.adapter.mapper.Mapper;
import fr.avenirsesr.portfolio.common.file.domain.model.File;
import fr.avenirsesr.portfolio.common.file.infrastructure.adapter.mapper.FileMapper;
import fr.avenirsesr.portfolio.common.file.infrastructure.adapter.model.FileEntity;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import java.util.UUID;

/** Only the id of the institution is stored: the repository completes the rest. */
public class ToolMapper implements Mapper<ToolEntity, Tool> {
  public static final ToolMapper INSTANCE = new ToolMapper();

  @Override
  public ToolEntity fromDomain(Tool tool) {
    FileEntity bannerEntity = tool.getBanner().map(FileMapper.INSTANCE::fromDomain).orElse(null);
    UUID institutionId = tool.getInstitution().map(InstitutionReadModel::id).orElse(null);

    return ToolEntity.of(
        tool.getId(),
        tool.getName(),
        tool.getDescription(),
        tool.getUrl(),
        bannerEntity,
        institutionId,
        tool.getCreatedAt(),
        tool.getUpdatedAt());
  }

  @Override
  public Tool toDomain(ToolEntity entity) {
    File banner =
        entity.getBanner() == null ? null : FileMapper.INSTANCE.toDomain(entity.getBanner());
    InstitutionReadModel institution =
        entity.getInstitutionId() == null
            ? null
            : new InstitutionReadModel(entity.getInstitutionId(), null, null, null);

    return Tool.toDomain(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getUrl(),
        banner,
        institution,
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }
}
