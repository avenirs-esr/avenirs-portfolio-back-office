package fr.avenirsesr.portfolio.backoffice.institution.application.adapter.dto;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionImportSummary;
import java.util.List;

public record InstitutionImportSummaryResponse(
    int createdCount,
    int updatedCount,
    int failedCount,
    List<InstitutionSummaryDTO> created,
    List<InstitutionSummaryDTO> updated,
    List<InstitutionImportFailureResponse> failed) {

  public static InstitutionImportSummaryResponse from(InstitutionImportSummary summary) {
    List<InstitutionSummaryDTO> created =
        summary.created().stream().map(InstitutionSummaryDTO::from).toList();
    List<InstitutionSummaryDTO> updated =
        summary.updated().stream().map(InstitutionSummaryDTO::from).toList();
    List<InstitutionImportFailureResponse> failed =
        summary.failed().stream().map(InstitutionImportFailureResponse::from).toList();

    return new InstitutionImportSummaryResponse(
        created.size(), updated.size(), failed.size(), created, updated, failed);
  }
}
