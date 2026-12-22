package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.institution.application.adapter.mapper.InstitutionApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.enums.EInstitutionScope;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionScopeService;
import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionDTO;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Institutions, for the other services. Hidden from the OpenAPI specification, from which the
 * gateway creates its routes: not reachable from outside.
 */
@Hidden
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("back-office/internal/institutions")
public class InstitutionDirectoryController {
  private final InstitutionScopeService institutionScopeService;

  @GetMapping
  public ResponseEntity<List<InstitutionDTO>> findAllById(@RequestParam List<UUID> ids) {
    log.debug("Getting institutions {}", ids);
    return ResponseEntity.ok(toDTOs(institutionScopeService.findAllById(ids)));
  }

  @GetMapping("/scope")
  public ResponseEntity<List<InstitutionDTO>> institutionsOf(
      @RequestParam String eppn, @RequestParam EInstitutionScope scope) {
    log.debug("Getting institutions of {} as {}", eppn, scope);
    return ResponseEntity.ok(toDTOs(institutionScopeService.institutionsOf(eppn, scope)));
  }

  private static List<InstitutionDTO> toDTOs(List<Institution> institutions) {
    return institutions.stream().map(InstitutionApplicationMapper::toInstitutionDTO).toList();
  }
}
