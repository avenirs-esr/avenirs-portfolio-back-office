package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalSource;
import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto.InstitutionAdministratorUserDTO;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InstitutionAdministratorUserApplicationMapperTest {

  @Test
  void shouldMapAdministratorUser() {
    BddLogger.given("an administrator user");
    ExternalUser user =
        ExternalUser.create(
            "ethan.perrin@university.com",
            "TEACH-EP-09",
            EExternalSource.BACK_OFFICE,
            "0350001A",
            Set.of(EUserCategory.STAFF),
            "ethan.perrin@university.com",
            "Ethan",
            "Perrin",
            EUserStatus.ACTIVE);
    BddLogger.when("mapping the administrator to a user DTO");
    InstitutionAdministratorUserDTO result =
        InstitutionAdministratorUserApplicationMapper.toDto(user);

    BddLogger.then("the DTO contains the user details");
    assertThat(result)
        .isEqualTo(
            new InstitutionAdministratorUserDTO(
                user.getId(), "Ethan", "Perrin", "ethan.perrin@university.com"));
  }
}
