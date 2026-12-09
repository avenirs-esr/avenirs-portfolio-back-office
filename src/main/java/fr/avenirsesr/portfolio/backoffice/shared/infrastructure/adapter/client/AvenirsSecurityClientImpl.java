package fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.client;

import fr.avenirsesr.portfolio.backoffice.shared.domain.exception.SecurityServiceException;
import fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client.AvenirsSecurityClient;
import fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.model.AccessControlGrantRequest;
import fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.model.AccessControlGrantResult;
import fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.model.UserRolesResponse;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.ERole;
import java.util.EnumSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
public class AvenirsSecurityClientImpl implements AvenirsSecurityClient {

  private final WebClient webClient;

  @Value("${avenirs.security.grant.endpoint}")
  private String grantEndpoint;

  @Value("${avenirs.security.roles.endpoint}")
  private String rolesEndpoint;

  private final LoggedInUserHeadersForwarder headersForwarder;

  public AvenirsSecurityClientImpl(
      WebClient webClient, LoggedInUserHeadersForwarder headersForwarder) {
    this.webClient = webClient;
    this.headersForwarder = headersForwarder;
  }

  @Override
  public Set<ERole> findRolesByLogin(String login) {
    log.debug("Fetching the roles of a login from the security service");

    UserRolesResponse response =
        webClient
            .get()
            .uri(rolesEndpoint + "?login={login}", login)
            .retrieve()
            .bodyToMono(UserRolesResponse.class)
            .block();

    Set<ERole> roles = EnumSet.noneOf(ERole.class);
    if (response == null || response.roles() == null) {
      return roles;
    }

    response
        .roles()
        .forEach(
            name -> {
              try {
                roles.add(ERole.valueOf(name));
              } catch (IllegalArgumentException e) {
                log.warn("Ignoring the unknown role {} reported by the security service", name);
              }
            });
    return roles;
  }

  @Override
  public void grantAdminRole(String login) {
    AccessControlGrantResult result =
        webClient
            .post()
            .uri(grantEndpoint)
            .headers(headersForwarder::forward)
            .bodyValue(new AccessControlGrantRequest(login, ERole.ROLE_ADMIN.name()))
            .retrieve()
            .bodyToMono(AccessControlGrantResult.class)
            .block();

    if (result == null || !result.granted()) {
      String error = result == null ? "no response from security service" : result.error();
      log.error("Security service refused to grant ROLE_ADMIN to {}: {}", login, error);
      throw new SecurityServiceException(
          "Failed to grant ROLE_ADMIN to user " + login + ": " + error);
    }

    log.info("Granted ROLE_ADMIN to {} (assignment {})", login, result.assignmentId());
  }
}
