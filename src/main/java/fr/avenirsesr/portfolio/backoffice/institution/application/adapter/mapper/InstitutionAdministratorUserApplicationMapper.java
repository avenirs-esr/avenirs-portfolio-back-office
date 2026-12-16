package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorUserDTO;

public class InstitutionAdministratorUserApplicationMapper {

  private InstitutionAdministratorUserApplicationMapper() {}

  public static InstitutionAdministratorUserDTO toDto(ExternalUser user) {
    return new InstitutionAdministratorUserDTO(
        user.getId(), user.getFirstName(), user.getLastName(), user.getEmail());
  }
}
