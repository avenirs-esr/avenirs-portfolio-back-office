package fr.avenirsesr.portfolio.backoffice.institution.domain.model.enums;

/** Why a user is entitled to the resources of an institution. */
public enum EInstitutionScope {
  /** Institutions a learner is affiliated to, with their parents. */
  LEARNER,
  /** Institutions a staff member is affiliated to, with their components. */
  STAFF,
  /** Institutions a user administers, with their components. */
  ADMINISTRATOR
}
