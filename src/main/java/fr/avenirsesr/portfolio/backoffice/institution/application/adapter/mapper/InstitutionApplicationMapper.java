package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionDTO;
import fr.avenirsesr.portfolio.common.institution.application.adapter.mapper.InstitutionDTOMapper;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReferenceData;

public class InstitutionApplicationMapper {

  private InstitutionApplicationMapper() {}

  public static InstitutionDTO toInstitutionDTO(Institution institution) {
    return InstitutionDTOMapper.toDto(toInstitutionReadModel(institution));
  }

  public static InstitutionReferenceData toInstitutionReferenceData(Institution institution) {
    return new InstitutionReferenceData(institution.getId(), institution.getName());
  }

  private static InstitutionReadModel toInstitutionReadModel(Institution institution) {
    return new InstitutionReadModel(
        institution.getId(),
        institution.getName(),
        institution.getType(),
        institution.getParent().map(Institution::getId).orElse(null));
  }
}
