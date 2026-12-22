package fr.avenirsesr.portfolio.backoffice.tool.domain.exception;

import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;

public class ToolInstitutionNotFoundException extends BusinessException {
  public ToolInstitutionNotFoundException() {
    super(EErrorCode.INSTITUTION_NOT_FOUND);
  }
}
