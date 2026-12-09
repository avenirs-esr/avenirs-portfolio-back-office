package fr.avenirsesr.portfolio.backoffice.group.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionApplicationMapper;
import fr.avenirsesr.portfolio.common.group.application.adapter.dto.GroupDTO;
import fr.avenirsesr.portfolio.common.group.application.adapter.dto.GroupOverviewDTO;
import fr.avenirsesr.portfolio.common.group.application.adapter.mapper.GroupDTOMapper;
import fr.avenirsesr.portfolio.common.group.application.adapter.mapper.GroupReferenceDTOMapper;
import fr.avenirsesr.portfolio.common.group.domain.data.GroupReadModel;
import fr.avenirsesr.portfolio.common.group.domain.data.GroupReferenceData;

public class GroupApplicationMapper {

  private GroupApplicationMapper() {}

  public static GroupDTO toGroupDTO(Group group, int externalUsersCount) {
    return GroupDTOMapper.toDto(toGroupReadModel(group, externalUsersCount));
  }

  public static GroupOverviewDTO toGroupOverviewDTO(Group group, int externalUsersCount) {
    return new GroupOverviewDTO(
        group.getId(),
        group.getName(),
        group.getType(),
        externalUsersCount,
        GroupReferenceDTOMapper.toDto(toParentReference(group)));
  }

  public static GroupReferenceData toGroupReferenceData(Group group) {
    return new GroupReferenceData(group.getId(), group.getName(), group.getType());
  }

  private static GroupReadModel toGroupReadModel(Group group, int usersCount) {
    return new GroupReadModel(
        group.getId(),
        group.getName(),
        group.getType(),
        InstitutionApplicationMapper.toInstitutionReferenceData(group.getInstitution()),
        toParentReference(group),
        usersCount);
  }

  private static GroupReferenceData toParentReference(Group group) {
    return group.getParent().map(GroupApplicationMapper::toGroupReferenceData).orElse(null);
  }
}
