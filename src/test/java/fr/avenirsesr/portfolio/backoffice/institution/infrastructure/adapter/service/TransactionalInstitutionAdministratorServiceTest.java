package fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.avenirsesr.portfolio.backoffice.institution.domain.model.InstitutionAdministrator;
import fr.avenirsesr.portfolio.backoffice.institution.domain.port.input.InstitutionAdministratorService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionalInstitutionAdministratorServiceTest {

  @Mock private InstitutionAdministratorService delegate;

  @Test
  void shouldDelegateGettingInstitutionAdministrators() {
    UUID institutionId = UUID.randomUUID();
    List<InstitutionAdministrator> administrators = List.of(mock(InstitutionAdministrator.class));
    when(delegate.getInstitutionAdministrators(institutionId)).thenReturn(administrators);
    TransactionalInstitutionAdministratorService service =
        new TransactionalInstitutionAdministratorService(delegate);

    List<InstitutionAdministrator> result = service.getInstitutionAdministrators(institutionId);

    assertThat(result).isSameAs(administrators);
    verify(delegate).getInstitutionAdministrators(institutionId);
  }
}
