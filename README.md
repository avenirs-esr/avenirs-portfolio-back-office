# avenirs-portfolio-back-office

Back Office module for Avenirs-ESR ePortfolio

## Overview

The back office module provides administrative capabilities for the Avenirs-ESR ePortfolio platform. It enables system administrators and institutional managers to configure and manage the application at both system and institutional levels.

## Key Features

- **Institution Setup**: Multi-tenant institution configuration and customization
- **Administrative Tools**: User management, monitoring, and system administration features

## Scope

This service is the directory: who the users are (`externaluser`), where they belong (`institution`,
`group`), what they can access and the related statistics (`statistic`).

The settings and contents of the application (tools, terms of use, website contents, configurations)
are in [avenirs-portfolio-platform](https://github.com/avenirs-esr/avenirs-portfolio-platform),
under the same `/back-office/...` paths. It asks this service for the institutions and the users
through `/back-office/internal/...`, which is neither documented nor routed by the gateway.

## Purpose

This module serves as the administrative interface for managing the ePortfolio platform, allowing administrators to configure institutions and oversee the overall operation of the application.


## 📦 Accès à `avenirs-portfolio-common` (GitHub Packages)

`avenirs-portfolio-common` est une dépendance Maven publiée sur GitHub Packages, qui exige un jeton
même en lecture. Une seule fois par poste :

1. Créer un jeton GitHub (classic) avec le seul droit `read:packages`.
2. Le déclarer dans `~/.m2/settings.xml`, sous l'identifiant `github` :

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>VOTRE_LOGIN_GITHUB</username>
      <password>VOTRE_JETON</password>
    </server>
  </servers>
</settings>
```

Par défaut, le build prend la dernière release de common. Pour tester une branche de common,
publiée en `<branche>-SNAPSHOT` par sa CI : `./mvnw verify -Davenirs-common.version=<branche>-SNAPSHOT`.
Pour construire l'image en local : `docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml .`

