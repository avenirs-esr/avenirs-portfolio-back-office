package fr.avenirsesr.portfolio.backoffice.group.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.common.group.application.adapter.dto.GroupDTO;
import fr.avenirsesr.portfolio.common.group.application.adapter.dto.GroupOverviewDTO;
import fr.avenirsesr.portfolio.common.group.application.adapter.mapper.GroupDTOMapper;
import fr.avenirsesr.portfolio.common.group.application.adapter.mapper.GroupReferenceDTOMapper;
import fr.avenirsesr.portfolio.common.group.domain.data.GroupData;
import fr.avenirsesr.portfolio.common.group.domain.data.GroupReferenceData;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReferenceData;

public class GroupApplicationMapper {

  private GroupApplicationMapper() {}

  public static GroupDTO toGroupDTO(Group group, int externalUsersCount) {
    return GroupDTOMapper.toDto(toGroupData(group, externalUsersCount));
  }

  public static GroupOverviewDTO toGroupOverviewDTO(Group group, int externalUsersCount) {
    return new GroupOverviewDTO(
        group.getId(),
        group.getName(),
        group.getType(),
        externalUsersCount,
        GroupReferenceDTOMapper.toDto(toParentReference(group)));
  }

  private static GroupData toGroupData(Group group, int usersCount) {
    return new GroupData(
        group.getId(),
        group.getName(),
        group.getType(),
        new InstitutionReferenceData(
            group.getInstitution().getId(), group.getInstitution().getName()),
        toParentReference(group),
        usersCount);
  }

  private static GroupReferenceData toParentReference(Group group) {
    return group
        .getParent()
        .map(parent -> new GroupReferenceData(parent.getId(), parent.getName(), parent.getType()))
        .orElse(null);
  }
}
