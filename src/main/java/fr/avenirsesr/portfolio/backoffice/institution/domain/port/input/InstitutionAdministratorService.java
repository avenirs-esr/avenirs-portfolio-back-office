package fr.avenirsesr.portfolio.backoffice.institution.domain.port.input;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import java.util.List;
import java.util.UUID;

public interface InstitutionAdministratorService {

  List<InstitutionAdministrator> getInstitutionAdministrators(UUID institutionId);

  List<Institution> designate(UUID userId, List<UUID> institutionIds);

  List<UUID> administeredInstitutionIds();

  void requireAdministered(List<UUID> institutionIds);
}
