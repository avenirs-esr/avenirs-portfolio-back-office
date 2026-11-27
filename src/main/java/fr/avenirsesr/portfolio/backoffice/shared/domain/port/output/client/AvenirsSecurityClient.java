package fr.avenirsesr.portfolio.backoffice.shared.domain.port.output.client;

import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.ERole;
import java.util.Set;

public interface AvenirsSecurityClient {

  Set<ERole> findRolesByLogin(String login);

  void grantAdminRole(String login);
}
