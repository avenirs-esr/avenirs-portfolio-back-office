package fr.avenirsesr.portfolio.backoffice.shared.domain.exception;

import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;

public class SecurityServiceException extends BusinessException {
  public SecurityServiceException() {
    super(EErrorCode.SECURITY_SERVICE_ERROR);
  }

  public SecurityServiceException(String customMessage) {
    super(EErrorCode.SECURITY_SERVICE_ERROR, customMessage);
  }
}
