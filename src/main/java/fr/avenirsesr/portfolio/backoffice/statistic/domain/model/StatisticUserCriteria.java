package fr.avenirsesr.portfolio.backoffice.statistic.domain.model;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.user.domain.model.enums.EUserStatus;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record StatisticUserCriteria(
    UUID institutionId,
    UUID programId,
    EUserCategory category,
    Set<EUserStatus> statuses,
    Instant createdBefore,
    boolean activatedOnly,
    Instant activatedBefore) {}
