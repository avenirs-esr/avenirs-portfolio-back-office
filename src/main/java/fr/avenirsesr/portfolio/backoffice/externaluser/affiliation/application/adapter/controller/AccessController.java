package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.controller;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.ScopeInstitutionDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.ScopeNodeResponse;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffAccessCheckRequest;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffScopeInstitutionsDTO;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffScopeResponse;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StaffSearchItemResponse;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.dto.StudentScopeResponse;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.application.adapter.mapper.ExternalUserAffiliationApplicationMapper;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeInstitution;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.AffiliationScopeNode;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.input.ExternalUserAffiliationService;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.common.data.application.adapter.dto.PageInfoDTO;
import fr.avenirsesr.portfolio.common.data.application.adapter.response.PagedResponse;
import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("back-office/access")
public class AccessController {

  private final ExternalUserAffiliationService externalUserAffiliationService;

  @PostMapping("/staff/check")
  public ResponseEntity<Boolean> staffAccessCheck(@RequestBody StaffAccessCheckRequest request) {
    log.debug(
        "Checking staff access for eppn {} to institutions {} / groups {}",
        request.eppn(),
        request.targetInstitutionIds(),
        request.targetGroupIds());

    boolean hasAccess =
        externalUserAffiliationService.staffHasAccess(
            request.eppn(), request.targetInstitutionIds(), request.targetGroupIds());

    return ResponseEntity.ok(hasAccess);
  }

  @GetMapping("/student/{eppn}/scope")
  public ResponseEntity<StudentScopeResponse> studentScope(@PathVariable String eppn) {
    log.debug("Resolving student scope for eppn {}", eppn);

    var scope = externalUserAffiliationService.studentScope(eppn);

    return ResponseEntity.ok(new StudentScopeResponse(scope.institutionIds(), scope.groupIds()));
  }

  @GetMapping("/staff/scope")
  public ResponseEntity<StaffScopeResponse> staffScope() {
    log.debug("Resolving staff scope for the logged-in user");

    var scope = externalUserAffiliationService.staffScope();

    return ResponseEntity.ok(
        new StaffScopeResponse(toResponse(scope.institutions()), toResponse(scope.groups())));
  }

  @GetMapping("/staff/scope/institutions")
  public ResponseEntity<StaffScopeInstitutionsDTO> staffScopeInstitutions() {
    log.debug("Resolving staff scope for the logged-in user");

    var scope = externalUserAffiliationService.staffScopeInstitutions();

    return ResponseEntity.ok(toStaffScopeInstitutionsDTO(scope.primary(), scope.secondary()));
  }

  @GetMapping("/staff/search")
  public ResponseEntity<PagedResponse<StaffSearchItemResponse>> searchStaff(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) List<UUID> institutionIds,
      @RequestParam(required = false) List<UUID> groupIds,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer pageSize) {
    PageCriteria pageCriteria = new PageCriteria(page, pageSize);
    log.debug(
        "Searching the staff reachable by institutionIds {} (keyword: {}, groupIds:" + " {}) {}",
        institutionIds,
        keyword,
        groupIds,
        pageCriteria);

    List<UUID> institutionListIds = institutionIds == null ? List.of() : institutionIds;
    List<UUID> groupListIds = groupIds == null ? List.of() : groupIds;

    PagedResult<ExternalUser> staff =
        externalUserAffiliationService.searchStaff(
            keyword, institutionListIds, groupListIds, pageCriteria);

    return ResponseEntity.ok(
        new PagedResponse<>(
            staff.content().stream()
                .map(ExternalUserAffiliationApplicationMapper::toStaffSearchItemResponse)
                .toList(),
            PageInfoDTO.fromDomain(staff.pageInfo())));
  }

  private static List<ScopeNodeResponse> toResponse(List<AffiliationScopeNode> nodes) {
    return nodes.stream()
        .map(
            node ->
                new ScopeNodeResponse(
                    node.id(), node.title(), node.type(), toResponse(node.children())))
        .toList();
  }

  private static StaffScopeInstitutionsDTO toStaffScopeInstitutionsDTO(
      List<AffiliationScopeInstitution> primary, List<AffiliationScopeInstitution> secondary) {
    List<ScopeInstitutionDTO> primaryInstitutions =
        primary.stream()
            .map(institution -> new ScopeInstitutionDTO(institution.id(), institution.title()))
            .toList();
    List<ScopeInstitutionDTO> secondaryInstitutions =
        secondary.stream()
            .map(institution -> new ScopeInstitutionDTO(institution.id(), institution.title()))
            .toList();

    return new StaffScopeInstitutionsDTO(primaryInstitutions, secondaryInstitutions);
  }
}
