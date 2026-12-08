package fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.dto.AccountIndicatorsDTO;
import fr.avenirsesr.portfolio.backoffice.statistic.application.adapter.dto.DeploymentIndicatorsDTO;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.model.AccountIndicatorCriteria;
import fr.avenirsesr.portfolio.backoffice.statistic.domain.port.input.StatisticIndicatorService;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("back-office/admin/statistics")
public class StatisticIndicatorAdminController {

  private final StatisticIndicatorService statisticIndicatorService;

  @Value("${admin.token:}")
  private String adminToken;

  @PreAuthorize("hasAuthority('statistic-source:read')")
  @GetMapping("/deployment")
  public ResponseEntity<DeploymentIndicatorsDTO> deployment(
      @RequestParam(required = false) UUID institutionId,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    HttpStatus rejection = checkAdminToken(token);
    if (rejection != null) {
      return ResponseEntity.status(rejection).build();
    }

    log.debug("Computing the deployment indicators (institutionId={})", institutionId);
    return ResponseEntity.ok(
        DeploymentIndicatorsDTO.from(statisticIndicatorService.deployment(institutionId)));
  }

  @PreAuthorize("hasAuthority('statistic-source:read')")
  @GetMapping("/accounts")
  public ResponseEntity<AccountIndicatorsDTO> accounts(
      @RequestParam(required = false) UUID institutionId,
      @RequestParam(required = false) UUID programId,
      @Parameter(schema = @Schema(ref = "#/components/schemas/EUserCategory"))
          @RequestParam(required = false)
          EUserCategory category,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    HttpStatus rejection = checkAdminToken(token);
    if (rejection != null) {
      return ResponseEntity.status(rejection).build();
    }

    var criteria = new AccountIndicatorCriteria(institutionId, programId, category, to);
    log.debug("Computing the account indicators {}", criteria);
    return ResponseEntity.ok(
        AccountIndicatorsDTO.from(statisticIndicatorService.accounts(criteria)));
  }

  private HttpStatus checkAdminToken(String token) {
    if (adminToken == null || adminToken.isBlank()) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (!adminToken.equals(token)) {
      return HttpStatus.FORBIDDEN;
    }
    return null;
  }
}
