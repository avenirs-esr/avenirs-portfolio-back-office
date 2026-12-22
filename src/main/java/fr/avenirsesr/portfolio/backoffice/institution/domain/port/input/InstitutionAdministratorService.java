package fr.avenirsesr.portfolio.backoffice.institution.domain.port.input;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import java.util.List;
import java.util.UUID;

public interface InstitutionAdministratorService {

  List<ExternalUser> getInstitutionAdministrators(UUID institutionId);

  List<ExternalUser> addInstitutionAdministrators(UUID institutionId, List<UUID> externalUserIds);

  List<Institution> designate(UUID userId, List<UUID> institutionIds);

  List<UUID> administeredInstitutionIds();

  List<UUID> administeredInstitutionIds(String eppn);

  void requireAdministered(List<UUID> institutionIds);
}
