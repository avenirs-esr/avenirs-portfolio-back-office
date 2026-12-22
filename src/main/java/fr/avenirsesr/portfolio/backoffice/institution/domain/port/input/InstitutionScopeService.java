package fr.avenirsesr.portfolio.backoffice.institution.domain.port.input;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.enums.EInstitutionScope;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Answers the other blocks and services about institutions. */
public interface InstitutionScopeService {
  /** The institutions the user is entitled to. */
  List<Institution> institutionsOf(String eppn, EInstitutionScope scope);

  /** The institutions which exist among the given ones. */
  List<Institution> findAllById(Collection<UUID> institutionIds);
}
