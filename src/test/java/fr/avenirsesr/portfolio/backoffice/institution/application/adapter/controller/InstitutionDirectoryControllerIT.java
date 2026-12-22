package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.avenirsesr.portfolio.backoffice.ContainerConfigurationTest;
import fr.avenirsesr.portfolio.backoffice.common.InstitutionAdministratorTestHelper;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.HmacAuthenticationToken;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class InstitutionDirectoryControllerIT extends ContainerConfigurationTest {
  private static final String BASE_PATH = "/back-office/internal/institutions";
  private static final String LEARNER_EPPN = "arthur.lambert@university.com";
  private static final String STAFF_EPPN = "ethan.perrin@university.com";
  private static final String RENNES_UAI = "0350001A";
  private static final String RENNES_IUT_UAI = "0350002B";

  @Autowired private MockMvc mockMvc;
  @Autowired private InstitutionRepository institutionRepository;
  @Autowired private InstitutionAdministratorTestHelper administratorHelper;

  private String idOf(String uai) {
    return institutionRepository.findByUai(uai).map(Institution::getId).orElseThrow().toString();
  }

  private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(
        request
            .header("X-Forwarded-For", "203.0.113.10")
            .with(authentication(new HmacAuthenticationToken("internal-service", List.of()))));
  }

  private ResultActions scopeOf(String eppn, String scope) throws Exception {
    return perform(get(BASE_PATH + "/scope").param("eppn", eppn).param("scope", scope));
  }

  @Test
  void shouldReturnTheExistingInstitutionsAmongTheGivenIds() throws Exception {
    BddLogger.given("the id of Rennes and an unknown one");
    BddLogger.when("asking for both");
    BddLogger.then("it returns Rennes only, with its name and its type");
    perform(get(BASE_PATH).param("ids", idOf(RENNES_UAI), UUID.randomUUID().toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()", is(1)))
        .andExpect(jsonPath("$[0].id", is(idOf(RENNES_UAI))))
        .andExpect(jsonPath("$[0].name", is("Université de Rennes")))
        .andExpect(jsonPath("$[0].type", is("PRIMARY")));
  }

  @Test
  void shouldReturnTheInstitutionsOfALearner() throws Exception {
    BddLogger.given("a learner of Rennes");
    BddLogger.when("asking for the institutions of that learner");
    BddLogger.then("it returns Rennes");
    scopeOf(LEARNER_EPPN, "LEARNER")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].id", containsInAnyOrder(idOf(RENNES_UAI))));
  }

  @Test
  void shouldReturnTheInstitutionsOfAStaffMemberWithTheirComponents() throws Exception {
    BddLogger.given("a staff member of Rennes");
    BddLogger.when("asking for the institutions of that staff member");
    BddLogger.then("it returns Rennes and its IUT");
    scopeOf(STAFF_EPPN, "STAFF")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].id", containsInAnyOrder(idOf(RENNES_UAI), idOf(RENNES_IUT_UAI))));
  }

  @Test
  void shouldReturnTheAdministeredInstitutions() throws Exception {
    BddLogger.given("a staff member who administers nothing");
    BddLogger.when("asking for the institutions they administer");
    BddLogger.then("it returns none, then Rennes and its IUT once designated on Rennes");
    scopeOf(STAFF_EPPN, "ADMINISTRATOR").andExpect(jsonPath("$", empty()));
    administratorHelper.administerInstitution(STAFF_EPPN, RENNES_UAI);
    scopeOf(STAFF_EPPN, "ADMINISTRATOR")
        .andExpect(jsonPath("$[*].id", containsInAnyOrder(idOf(RENNES_UAI), idOf(RENNES_IUT_UAI))));
  }

  @Test
  void shouldReportAnUnknownUser() throws Exception {
    BddLogger.given("an eppn matching nobody");
    BddLogger.when("asking for the institutions of that user");
    BddLogger.then("it is not found");
    scopeOf("nobody@university.com", "LEARNER").andExpect(status().isNotFound());
  }

  @Test
  void shouldNotBeInTheSpecificationReadByTheGateway() throws Exception {
    BddLogger.given("the OpenAPI specification, from which the gateway creates its routes");
    BddLogger.when("reading it");
    BddLogger.then("it does not hold the internal endpoints");
    perform(get("/avenirs-portfolio-back-office/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paths['" + BASE_PATH + "']").doesNotExist())
        .andExpect(jsonPath("$.paths['" + BASE_PATH + "/scope']").doesNotExist());
  }
}
