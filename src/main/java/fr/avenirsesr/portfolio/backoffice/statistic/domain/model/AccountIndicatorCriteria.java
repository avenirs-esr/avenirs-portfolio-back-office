package fr.avenirsesr.portfolio.backoffice.statistic.domain.model;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import java.time.LocalDate;
import java.util.UUID;

public record AccountIndicatorCriteria(
    UUID institutionId, UUID programId, EUserCategory category, LocalDate to) {}
