package fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.client;

import static org.assertj.core.api.Assertions.*;

import fr.avenirsesr.portfolio.backoffice.shared.domain.exception.SecurityServiceException;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.ERole;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.io.IOException;
import java.util.UUID;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

@ExtendWith(MockitoExtension.class)
class AvenirsSecurityClientImplTest {

  private static final String GRANT_PATH = "/access-control/grant";
  private static final String EPPN = "ethan.perrin@university.com";

  private MockWebServer mockWebServer;
  private AvenirsSecurityClientImpl granter;

  @BeforeEach
  void setUp() throws IOException {
    mockWebServer = new MockWebServer();
    mockWebServer.start();

    WebClient webClient = WebClient.builder().build();

    granter =
        new AvenirsSecurityClientImpl(
            webClient, new LoggedInUserHeadersForwarder(new MockHttpServletRequest()));

    String baseUrl = mockWebServer.url("/").toString();

    ReflectionTestUtils.setField(granter, "grantEndpoint", baseUrl + "access-control/grant");
  }

  @AfterEach
  void tearDown() throws IOException {
    mockWebServer.shutdown();
    SecurityContextHolder.clearContext();
  }

  @Nested
  class WhenGrantingTheRole {

    @Test
    void shouldPostLoginAndRoleNameWhenTheUserHasNotTheRoleYet() throws InterruptedException {

      BddLogger.given("a user without ROLE_ADMIN and a security service that grants it");
      mockWebServer.enqueue(
          jsonResponse(
              "{\"login\":\""
                  + EPPN
                  + "\",\"granted\":true,\"assignmentId\":\""
                  + UUID.randomUUID()
                  + "\",\"error\":null}"));

      BddLogger.when("granting the admin role");

      granter.grantAdminRole(EPPN);

      BddLogger.then("a POST carrying the login and the role name is sent to the grant endpoint");

      RecordedRequest grantRequest = mockWebServer.takeRequest();

      assertThat(grantRequest.getMethod()).isEqualTo("POST");
      assertThat(grantRequest.getPath()).isEqualTo(GRANT_PATH);

      assertThat(grantRequest.getBody().readUtf8())
          .contains(EPPN)
          .contains(ERole.ROLE_ADMIN.name());

      assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }

    @Test
    void shouldThrowWhenTheGrantIsRefused() {
      BddLogger.given("a security service that refuses the grant");
      mockWebServer.enqueue(
          jsonResponse(
              "{\"login\":\""
                  + EPPN
                  + "\",\"granted\":false,\"assignmentId\":null,"
                  + "\"error\":\"role not found\"}"));

      BddLogger.when("granting the admin role");

      BddLogger.then("a grant exception is raised");

      assertThatThrownBy(() -> granter.grantAdminRole(EPPN))
          .isInstanceOf(SecurityServiceException.class);

      assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }
  }

  private static MockResponse jsonResponse(String body) {
    return new MockResponse()
        .setResponseCode(200)
        .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .setBody(body);
  }
}
