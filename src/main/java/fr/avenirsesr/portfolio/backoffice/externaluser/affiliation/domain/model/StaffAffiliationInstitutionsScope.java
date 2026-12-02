package fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model;

import java.util.List;

public record StaffAffiliationInstitutionsScope(
    List<AffiliationScopeInstitution> primary, List<AffiliationScopeInstitution> secondary) {}
