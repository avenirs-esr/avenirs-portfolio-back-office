package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionDTO;
import fr.avenirsesr.portfolio.common.institution.application.adapter.mapper.InstitutionDTOMapper;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionData;

public class InstitutionApplicationMapper {

  private InstitutionApplicationMapper() {}

  public static InstitutionDTO toInstitutionDTO(Institution institution) {
    return InstitutionDTOMapper.toDto(toInstitutionData(institution));
  }

  private static InstitutionData toInstitutionData(Institution institution) {
    return new InstitutionData(
        institution.getId(),
        institution.getName(),
        institution.getType(),
        institution.getParent().map(Institution::getId).orElse(null));
  }
}
