package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.ScopeInstitutionDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffScopeInstitutionsDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeInstitution;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StaffScopeMapperTest {

  @Test
  void shouldMapPrimaryAndSecondaryInstitutionsToStaffScopeInstitutionsDTO() {
    BddLogger.given("primary and secondary affiliation scope institutions");
    UUID primaryId = UUID.randomUUID();
    UUID secondaryId = UUID.randomUUID();

    List<AffiliationScopeInstitution> primary =
        List.of(new AffiliationScopeInstitution(primaryId, "Primary institution"));
    List<AffiliationScopeInstitution> secondary =
        List.of(new AffiliationScopeInstitution(secondaryId, "Secondary institution"));

    BddLogger.when("mapping them to the staff scope institutions DTO");
    StaffScopeInstitutionsDTO result =
        StaffScopeMapper.toStaffScopeInstitutionsDTO(primary, secondary);

    BddLogger.then("each institution is mapped to its corresponding DTO list");
    assertEquals(
        new StaffScopeInstitutionsDTO(
            List.of(new ScopeInstitutionDTO(primaryId, "Primary institution")),
            List.of(new ScopeInstitutionDTO(secondaryId, "Secondary institution"))),
        result);
  }

  @Test
  void shouldMapEmptyInstitutionListsToEmptyDTOLists() {
    BddLogger.given("empty primary and secondary institution lists");
    List<AffiliationScopeInstitution> primary = List.of();
    List<AffiliationScopeInstitution> secondary = List.of();

    BddLogger.when("mapping them to the staff scope institutions DTO");
    StaffScopeInstitutionsDTO result =
        StaffScopeMapper.toStaffScopeInstitutionsDTO(primary, secondary);

    BddLogger.then("both DTO lists are empty");
    assertTrue(result.primary().isEmpty());
    assertTrue(result.secondary().isEmpty());
  }

  @Test
  void shouldMapPrimaryInstitutionsWithoutSecondaryInstitutions() {
    BddLogger.given("primary institutions and no secondary institutions");
    UUID primaryId = UUID.randomUUID();
    List<AffiliationScopeInstitution> primary =
        List.of(new AffiliationScopeInstitution(primaryId, "Primary institution"));

    BddLogger.when("mapping them to the staff scope institutions DTO");
    StaffScopeInstitutionsDTO result =
        StaffScopeMapper.toStaffScopeInstitutionsDTO(primary, List.of());

    BddLogger.then("primary institutions are mapped and secondary institutions remain empty");
    assertEquals(
        List.of(new ScopeInstitutionDTO(primaryId, "Primary institution")), result.primary());
    assertTrue(result.secondary().isEmpty());
  }

  @Test
  void shouldMapSecondaryInstitutionsWithoutPrimaryInstitutions() {
    BddLogger.given("secondary institutions and no primary institutions");
    UUID secondaryId = UUID.randomUUID();
    List<AffiliationScopeInstitution> secondary =
        List.of(new AffiliationScopeInstitution(secondaryId, "Secondary institution"));

    BddLogger.when("mapping them to the staff scope institutions DTO");
    StaffScopeInstitutionsDTO result =
        StaffScopeMapper.toStaffScopeInstitutionsDTO(List.of(), secondary);

    BddLogger.then("secondary institutions are mapped and primary institutions remain empty");
    assertTrue(result.primary().isEmpty());
    assertEquals(
        List.of(new ScopeInstitutionDTO(secondaryId, "Secondary institution")), result.secondary());
  }
}
