package fr.avenirsesr.portfolio.backoffice.externaluser.domain.model;

import fr.avenirsesr.portfolio.backoffice.externaluser.domain.model.enums.EExternalSource;
import fr.avenirsesr.portfolio.common.data.domain.model.AvenirsBaseModel;
import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
public class ExternalUser extends AvenirsBaseModel {

  private final String eppn;

  @Setter private String externalId;
  @Setter private EExternalSource source;
  @Setter private String institutionUAI;
  @Setter private Set<EUserCategory> categories;
  @Setter private String email;
  @Setter private String firstName;
  @Setter private String lastName;
  @Setter private EUserStatus status;
  private Instant activatedAt;

  private ExternalUser(
      UUID id,
      Instant createdAt,
      Instant updatedAt,
      String eppn,
      String externalId,
      EExternalSource source,
      String institutionUAI,
      Set<EUserCategory> categories,
      String email,
      String firstName,
      String lastName,
      EUserStatus status,
      Instant activatedAt) {
    super(id, createdAt, updatedAt);
    this.eppn = eppn;
    this.externalId = externalId;
    this.source = source;
    this.institutionUAI = institutionUAI;
    this.categories = categories == null ? Set.of() : Set.copyOf(categories);
    this.email = email;
    this.firstName = firstName;
    this.lastName = lastName;
    this.status = status;
    this.activatedAt = activatedAt;
  }

  public static ExternalUser create(
      String eppn,
      String externalId,
      EExternalSource source,
      String institutionUAI,
      Set<EUserCategory> categories,
      String email,
      String firstName,
      String lastName,
      EUserStatus status) {
    Instant now = Instant.now();

    return new ExternalUser(
        UUID.randomUUID(),
        now,
        now,
        eppn,
        externalId,
        source,
        institutionUAI,
        categories,
        email,
        firstName,
        lastName,
        status,
        null);
  }

  public static ExternalUser toDomain(
      UUID id,
      Instant createdAt,
      Instant updatedAt,
      String eppn,
      String externalId,
      EExternalSource source,
      String institutionUAI,
      Set<EUserCategory> categories,
      String email,
      String firstName,
      String lastName,
      EUserStatus status,
      Instant activatedAt) {
    return new ExternalUser(
        id,
        createdAt,
        updatedAt,
        eppn,
        externalId,
        source,
        institutionUAI,
        categories,
        email,
        firstName,
        lastName,
        status,
        activatedAt);
  }

  public boolean isActive() {
    return EUserStatus.ACTIVE.equals(status);
  }

  public void activate(Instant activationDate) {
    this.status = EUserStatus.ACTIVE;
    if (activatedAt == null) {
      activatedAt = activationDate;
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ExternalUser that = (ExternalUser) o;
    return Objects.equals(eppn, that.eppn);
  }

  @Override
  public int hashCode() {
    return Objects.hash(eppn);
  }

  @Override
  public String toString() {
    return "ExternalUser[eppn=" + eppn + ", source=" + source + ", externalId=" + externalId + ']';
  }
}
