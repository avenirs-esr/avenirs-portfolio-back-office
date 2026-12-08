package fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.avenirsesr.portfolio.backoffice.ContainerConfigurationTest;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.seeder.SeederRunner;
import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.AvenirsSecurityHeaders;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class StatisticIndicatorControllerIT extends ContainerConfigurationTest {

  private static final String ADMIN_PATH = "/back-office/admin/statistics";
  private static final String ADMIN_TOKEN_HEADER = "X-ADMIN-TOKEN";
  private static final String SEEDED_PRIMARY_UAI = "0350001A";

  @Autowired private MockMvc mockMvc;
  @Autowired private InstitutionRepository institutionRepository;

  @Value("${security.authentication.api-key}")
  private String apiKeyValue;

  @Value("${admin.token}")
  private String adminTokenValue;

  private UUID seededInstitutionId;

  @BeforeAll
  void setup(@Autowired SeederRunner seederRunner) {
    seederRunner.run();
    seededInstitutionId = institutionRepository.findByUai(SEEDED_PRIMARY_UAI).orElseThrow().getId();
  }

  @Nested
  class WhenReadingTheDeploymentIndicators {

    @Test
    void thenTheIndicatorsShouldBeReturned() throws Exception {
      BddLogger.given("a seeded institution and a valid admin token");
      BddLogger.when("calling GET /back-office/admin/statistics/deployment");
      mockMvc
          .perform(
              get(ADMIN_PATH + "/deployment")
                  .param("institutionId", seededInstitutionId.toString())
                  .principal(uuidPrincipal())
                  .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                  .header(ADMIN_TOKEN_HEADER, adminTokenValue)
                  .accept(MediaType.APPLICATION_JSON))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.institutions").isNumber())
          .andExpect(jsonPath("$.programs").isNumber())
          .andExpect(jsonPath("$.groups.PROGRAM").isNumber())
          .andExpect(jsonPath("$.groups.PROGRAM_OPTION").isNumber())
          .andExpect(jsonPath("$.students").isNumber())
          .andExpect(jsonPath("$.staff").isNumber());
      BddLogger.then("every deployment indicator is returned");
    }

    @Test
    void thenAnInvalidAdminTokenShouldBeForbidden() throws Exception {
      BddLogger.given("an invalid admin token");
      BddLogger.when("calling GET /back-office/admin/statistics/deployment");
      mockMvc
          .perform(
              get(ADMIN_PATH + "/deployment")
                  .principal(uuidPrincipal())
                  .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                  .header(ADMIN_TOKEN_HEADER, "wrong-token"))
          .andExpect(status().isForbidden());
      BddLogger.then("it should return 403");
    }

    @Test
    void thenAnUnknownInstitutionShouldBeNotFound() throws Exception {
      BddLogger.given("an unknown institution");
      BddLogger.when("calling GET /back-office/admin/statistics/deployment");
      mockMvc
          .perform(
              get(ADMIN_PATH + "/deployment")
                  .param("institutionId", UUID.randomUUID().toString())
                  .principal(uuidPrincipal())
                  .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                  .header(ADMIN_TOKEN_HEADER, adminTokenValue))
          .andExpect(status().isNotFound());
      BddLogger.then("it should return 404");
    }
  }

  @Nested
  class WhenReadingTheAccountIndicators {

    @Test
    void thenTheAdminShouldGetThemWithFilters() throws Exception {
      BddLogger.given("a valid admin token and every filter");
      BddLogger.when("calling GET /back-office/admin/statistics/accounts");
      mockMvc
          .perform(
              get(ADMIN_PATH + "/accounts")
                  .param("institutionId", seededInstitutionId.toString())
                  .param("category", "STAFF")
                  .param("to", "2026-12-31")
                  .principal(uuidPrincipal())
                  .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                  .header(ADMIN_TOKEN_HEADER, adminTokenValue))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.created").isNumber())
          .andExpect(jsonPath("$.active").isNumber())
          .andExpect(jsonPath("$.inactive").isNumber())
          .andExpect(jsonPath("$.removed").isNumber())
          .andExpect(jsonPath("$.activated").isNumber())
          .andExpect(jsonPath("$.activationRate").isNumber());
      BddLogger.then("the account indicators are returned, split by status");
    }

    @Test
    void thenAnInvalidAdminTokenShouldBeForbidden() throws Exception {
      BddLogger.given("a service calling with its api key and an invalid admin token");
      BddLogger.when("calling GET /back-office/admin/statistics/accounts");
      mockMvc
          .perform(
              get(ADMIN_PATH + "/accounts")
                  .header(AvenirsSecurityHeaders.API_KEY, apiKeyValue)
                  .header(ADMIN_TOKEN_HEADER, "wrong-token"))
          .andExpect(status().isForbidden());
      BddLogger.then("the admin token is required, for the statistics service too");
    }
  }
}
