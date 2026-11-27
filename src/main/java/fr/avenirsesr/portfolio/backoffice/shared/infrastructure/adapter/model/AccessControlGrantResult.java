package fr.avenirsesr.portfolio.backoffice.shared.infrastructure.adapter.model;

import java.util.UUID;

public record AccessControlGrantResult(
    String login, boolean granted, UUID assignmentId, String error) {}
