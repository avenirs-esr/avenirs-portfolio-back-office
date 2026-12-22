package fr.avenirsesr.portfolio.backoffice.tool.domain.port.output;

import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** What the tools need to know about the institutions, whose owner is the directory. */
public interface InstitutionDirectory {

  /** The institutions which exist among the given ones, in no particular order. */
  List<InstitutionReadModel> findAllById(Collection<UUID> institutionIds);

  /** The institutions whose tools the logged-in learner can use. */
  List<InstitutionReadModel> learnerInstitutions();

  /** The institutions the logged-in staff belongs to, and their components. */
  List<InstitutionReadModel> staffInstitutions();

  /** The institutions the logged-in user administers, and their components. */
  List<InstitutionReadModel> administeredInstitutions();
}
