package fr.avenirsesr.portfolio.backoffice.externaluser.application.adapter.mapper;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.ScopeInstitutionDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffScopeInstitutionsDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeInstitution;
import java.util.List;

public class StaffScopeMapper {

  private StaffScopeMapper() {}

  public static StaffScopeInstitutionsDTO toStaffScopeInstitutionsDTO(
      List<AffiliationScopeInstitution> primary, List<AffiliationScopeInstitution> secondary) {
    List<ScopeInstitutionDTO> primaryInstitutions =
        primary.stream()
            .map(institution -> new ScopeInstitutionDTO(institution.id(), institution.title()))
            .toList();
    List<ScopeInstitutionDTO> secondaryInstitutions =
        secondary.stream()
            .map(institution -> new ScopeInstitutionDTO(institution.id(), institution.title()))
            .toList();

    return new StaffScopeInstitutionsDTO(primaryInstitutions, secondaryInstitutions);
  }
}
