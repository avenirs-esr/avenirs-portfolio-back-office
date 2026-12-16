package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorDTO;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InstitutionAdministratorApplicationMapperTest {

  @Test
  void shouldMapAdministratorAssignmentsToInstitutionDtos() {
    BddLogger.given("administrator assignments associated with an institution");
    UUID institutionId = UUID.randomUUID();
    Institution institution =
        Institution.create(
            institutionId,
            "Université de Rennes",
            "UR",
            "0350001A",
            "13000550100015",
            EInstitutionType.PRIMARY,
            null);
    InstitutionAdministrator administrator =
        InstitutionAdministrator.create(UUID.randomUUID(), institution, UUID.randomUUID());

    BddLogger.when("mapping the administrator assignments to DTOs");
    List<InstitutionAdministratorDTO> result =
        InstitutionAdministratorApplicationMapper.toDTOsAdministrators(List.of(administrator));

    BddLogger.then("the DTO contains the associated institution details");
    assertThat(result)
        .containsExactly(
            new InstitutionAdministratorDTO(
                institutionId, "Université de Rennes", "UR", "0350001A", EInstitutionType.PRIMARY));
  }
}
