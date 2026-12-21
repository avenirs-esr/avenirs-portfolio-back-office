package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.controller;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.avenirsesr.portfolio.backoffice.ContainerConfigurationTest;
import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.AvenirsSecurityHeaders;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class InstitutionConfigControllerIT extends ContainerConfigurationTest {

  private static final String BASE_PATH = "/back-office/config/institution";

  // src/test/resources/dataset/tables/institution_config.csv
  private static final String CONFIGURED_INSTITUTION_ID = "228e242d-cfe2-4596-b883-f3c13fa8d23f";

  @Autowired private MockMvc mockMvc;

  @Value("${security.authentication.api-key}")
  private String apiKeyValue;

  @Test
  void shouldReturnInstitutionConfig_whenInstitutionIdIsValid() throws Exception {
    BddLogger.given("an institution of the dataset which has a configuration");

    BddLogger.when("calling GET /back-office/config/institution/{institutionId}");
    mockMvc
        .perform(
            get(BASE_PATH + "/" + CONFIGURED_INSTITUTION_ID)
                .principal(uuidPrincipal())
                .accept(MediaType.APPLICATION_JSON)
                .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.apcEnabled", is(true)))
        .andExpect(jsonPath("$.lifeProjectEnabled", is(false)))
        .andExpect(jsonPath("$", notNullValue()));

    BddLogger.then("it should return the mapped DTO");
  }

  @Test
  void shouldReturnBadRequest_whenInstitutionIdIsNotAUUID() throws Exception {
    BddLogger.given("an invalid institutionId path variable");
    String invalidId = "not-a-uuid";

    BddLogger.when("calling GET with invalid UUID");
    mockMvc
        .perform(
            get(BASE_PATH + "/" + invalidId)
                .principal(uuidPrincipal())
                .accept(MediaType.APPLICATION_JSON)
                .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());

    BddLogger.then("Spring should fail UUID conversion and return 400");
  }

  @Test
  void shouldReturnNotFound_whenConfigDoesNotExist() throws Exception {
    BddLogger.given("a valid UUID that has no config");
    UUID institutionId = UUID.randomUUID();

    BddLogger.when("calling GET for an unknown institutionId");
    mockMvc
        .perform(
            get(BASE_PATH + "/" + institutionId)
                .principal(uuidPrincipal())
                .accept(MediaType.APPLICATION_JSON)
                .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());

    BddLogger.then("it should return 404 (depending on your exception handler)");
  }
}
