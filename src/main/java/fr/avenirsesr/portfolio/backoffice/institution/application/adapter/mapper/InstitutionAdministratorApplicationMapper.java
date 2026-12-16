package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorDTO;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import java.util.List;

public class InstitutionAdministratorApplicationMapper {

  private InstitutionAdministratorApplicationMapper() {}
  ;

  public static InstitutionAdministratorDTO toDto(Institution institution) {
    return new InstitutionAdministratorDTO(
        institution.getId(),
        institution.getName(),
        institution.getSigle(),
        institution.getUai(),
        institution.getType());
  }

  public static InstitutionAdministratorDTO toDto(InstitutionAdministrator administrator) {
    return new InstitutionAdministratorDTO(
        administrator.getInstitution().getId(),
        administrator.getInstitution().getName(),
        administrator.getInstitution().getSigle(),
        administrator.getInstitution().getUai(),
        administrator.getInstitution().getType());
  }

  public static List<InstitutionAdministratorDTO> toDTOs(List<Institution> institutions) {
    return institutions.stream().map(InstitutionAdministratorApplicationMapper::toDto).toList();
  }

  public static List<InstitutionAdministratorDTO> toDTOsAdministrators(
      List<InstitutionAdministrator> administrators) {
    return administrators.stream().map(InstitutionAdministratorApplicationMapper::toDto).toList();
  }
}
