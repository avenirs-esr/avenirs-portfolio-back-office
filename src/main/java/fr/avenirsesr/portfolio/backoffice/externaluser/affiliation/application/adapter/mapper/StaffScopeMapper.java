package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.ScopeInstitutionDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffScopeInstitutionsDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeInstitution;
import java.util.List;

public class StaffScopeMapper {

  private StaffScopeMapper() {}

  public static StaffScopeInstitutionsDTO toStaffScopeInstitutionsDTO(
      List<AffiliationScopeInstitution> primary, List<AffiliationScopeInstitution> secondary) {

    return new StaffScopeInstitutionsDTO(toDTOs(primary), toDTOs(secondary));
  }

  private static List<ScopeInstitutionDTO> toDTOs(List<AffiliationScopeInstitution> institutions) {
    return institutions.stream()
        .map(institution -> new ScopeInstitutionDTO(institution.id(), institution.title()))
        .toList();
  }
}
