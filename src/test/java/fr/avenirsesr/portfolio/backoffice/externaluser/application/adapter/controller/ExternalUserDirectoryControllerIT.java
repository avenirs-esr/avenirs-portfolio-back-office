package fr.avenirsesr.portfolio.backoffice.externaluser.application.adapter.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.avenirsesr.portfolio.backoffice.ContainerConfigurationTest;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.HmacAuthenticationToken;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class ExternalUserDirectoryControllerIT extends ContainerConfigurationTest {
  private static final String PATH = "/back-office/internal/users/id";
  private static final String EPPN = "ethan.perrin@university.com";

  @Autowired private MockMvc mockMvc;
  @Autowired private ExternalUserRepository externalUserRepository;

  private ResultActions idOf(String eppn) throws Exception {
    return mockMvc.perform(
        get(PATH)
            .param("eppn", eppn)
            .header("X-Forwarded-For", "203.0.113.10")
            .with(authentication(new HmacAuthenticationToken("internal-service", List.of()))));
  }

  @Test
  void shouldReturnTheIdOfAUser() throws Exception {
    BddLogger.given("a user of the directory");
    String id = externalUserRepository.findByEppn(EPPN).orElseThrow().getId().toString();

    BddLogger.when("asking for their id");
    BddLogger.then("it is returned");
    idOf(EPPN).andExpect(status().isOk()).andExpect(jsonPath("$.id", is(id)));
  }

  @Test
  void shouldReportAnUnknownUser() throws Exception {
    BddLogger.given("an eppn matching nobody");
    BddLogger.when("asking for their id");
    BddLogger.then("it is not found");
    idOf("nobody@university.com").andExpect(status().isNotFound());
  }
}
