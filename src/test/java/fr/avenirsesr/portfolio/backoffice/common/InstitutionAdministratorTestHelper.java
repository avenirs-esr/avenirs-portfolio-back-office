package fr.avenirsesr.portfolio.backoffice.common;

import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.model.ExternalUserAffiliation;
import fr.avenirsesr.portfolio.backoffice.externaluser.affiliation.domain.port.output.repository.ExternalUserAffiliationRepository;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.ExternalUser;
import fr.avenirsesr.portfolio.backoffice.externaluser.domain.port.output.repository.ExternalUserRepository;
import fr.avenirsesr.portfolio.backoffice.group.domain.exception.GroupNotFoundException;
import fr.avenirsesr.portfolio.backoffice.group.domain.model.Group;
import fr.avenirsesr.portfolio.backoffice.group.domain.port.output.repository.GroupRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.exception.InstitutionNotFoundException;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.Institution;
import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionAdministratorRepository;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.output.repository.InstitutionRepository;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InstitutionAdministratorTestHelper {

  private final ExternalUserRepository externalUserRepository;
  private final InstitutionRepository institutionRepository;
  private final InstitutionAdministratorRepository institutionAdministratorRepository;
  private final ExternalUserAffiliationRepository externalUserAffiliationRepository;
  private final GroupRepository groupRepository;

  public void administerInstitution(String staffEppn, String institutionUai) {
    ExternalUser staff = externalUserRepository.findByEppn(staffEppn).orElseThrow();

    Institution institution = institutionRepository.findByUai(institutionUai).orElseThrow();

    if (!institutionAdministratorRepository.existsByUserAndInstitution(
        staff.getId(), institution.getId())) {

      institutionAdministratorRepository.save(
          InstitutionAdministrator.create(staff.getId(), institution, staff.getId()));
    }
  }

  public ExternalUserAffiliation addAffiliation(
      UUID externalUserId, UUID institutionId, UUID groupId, EUserCategory category) {

    ExternalUser externalUser =
        externalUserRepository
            .findById(externalUserId)
            .orElseThrow(ExternalUserNotFoundException::new);

    Institution institution =
        institutionRepository
            .findById(institutionId)
            .orElseThrow(InstitutionNotFoundException::new);

    Group group =
        groupId != null
            ? groupRepository.findById(groupId).orElseThrow(GroupNotFoundException::new)
            : null;

    UUID resolvedGroupId = group != null ? group.getId() : null;

    return externalUserAffiliationRepository
        .findByExternalUserIdAndInstitutionIdAndGroupIdAndCategory(
            externalUser.getId(), institution.getId(), resolvedGroupId, category)
        .orElseGet(
            () ->
                externalUserAffiliationRepository.save(
                    ExternalUserAffiliation.create(externalUser, institution, group, category)));
  }
}
