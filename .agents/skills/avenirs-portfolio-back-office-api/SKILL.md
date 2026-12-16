---
name: avenirs-portfolio-back-office-api
description: "Back-office Java API layering conventions. Use when changing controllers, domain services, repositories or response DTO mapping."
metadata:
  learned-at: "2026-12-16"
  source-commit: "ee1668b"
---

# API layering

## Keep domain orchestration out of controllers

**Rule:** Controllers generally delegate domain retrieval and orchestration to a domain
service, then map its result to a response DTO. Keep repository lookups, association of
related domain objects and domain error handling in the service, not in the controller.

**Why:** This keeps HTTP adapters focused on transport and response mapping while keeping
business behavior available through the service.

**Applies to:** Java REST controllers and domain services in this back-office repository.

For example, `InstitutionAdministratorController` maps the `ExternalUser` list returned by
`InstitutionAdministratorService.getInstitutionAdministrators` to response DTOs; the service
resolves administrator assignments and users.

**Source:** User correction on 2026-12-16; `src/main/java/fr/avenirsesr/portfolio/backoffice/institution/application/adapter/controller/InstitutionAdministratorController.java`.

## Prefer a dedicated mapper for each DTO

**Rule:** Give each response DTO its own application mapper rather than adding conversions
for multiple DTOs to one mapper.

**Why:** This keeps each DTO's conversion and tests clearly separated.

**Applies to:** Back-office application DTO mappers.

For example, `InstitutionAdministratorUserApplicationMapper` maps an `ExternalUser` to
`InstitutionAdministratorUserDTO`; `InstitutionAdministratorApplicationMapper` handles
`InstitutionAdministratorDTO`.

**Source:** User correction on 2026-12-16.
