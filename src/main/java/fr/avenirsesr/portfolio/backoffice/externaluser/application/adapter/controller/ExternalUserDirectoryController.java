package fr.avenirsesr.portfolio.backoffice.externaluser.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.externaluser.application.adapter.response.ExternalUserIdResponse;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.input.ExternalUserService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Users, for the other services. Hidden from the OpenAPI specification, from which the gateway
 * creates its routes: not reachable from outside.
 */
@Hidden
@RequiredArgsConstructor
@RestController
@RequestMapping("back-office/internal/users")
public class ExternalUserDirectoryController {
  private final ExternalUserService externalUserService;

  @GetMapping("/id")
  public ResponseEntity<ExternalUserIdResponse> idOf(@RequestParam String eppn) {
    return ResponseEntity.of(
        externalUserService
            .getByEppn(eppn)
            .map(ExternalUser::getId)
            .map(ExternalUserIdResponse::new));
  }
}
