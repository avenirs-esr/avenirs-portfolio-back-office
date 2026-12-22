# 📦 Changelog

This file tracks all notable changes to this repository, following
the [Keep a Changelog](https://keepachangelog.com/en/1.0.0/) format
and [Conventional Commits](https://www.conventionalcommits.org/) standard.

---


## [Unreleased]

- **Platform service**
    - Tools, terms of use, website contents, additional skills, trace rules and files are removed:
      avenirs-portfolio-platform serves them, with the same paths. Their tables are kept, unused,
      and will be dropped later.
- **Platform and directory apart**
    - The settings and contents of the application (tools, terms of use, website contents,
      configurations, files) no longer depend on the users, institutions and groups, except through
      the `InstitutionDirectory` port. `ArchitectureTest` checks it. No change in the endpoints.
    - `GET /back-office/internal/institutions`, `/back-office/internal/institutions/scope` and
      `/back-office/internal/users/id`: for the other services only, absent from the OpenAPI specification and from the gateway.

- **Demo data as CSV files**
    - The demo data is a dump of the database (`src/main/resources/dataset`) loaded into an empty
      database, instead of JSON files and seeders. Same data as before. `scripts/dataset.sh` checks,
      refreshes or exports it.
    - The default configurations (traces, additional skills, website contents) are added at each
      startup when missing, with or without demo data.
    - `POST /back-office/seeder/reset` keeps its contract and is now all or nothing.
    - `GET /health/seeding` answers `UP` once the service is started.
    - The integration tests run on PostgreSQL 17 (Testcontainers) with the Liquibase changelogs,
      instead of H2. Docker is required.
- **Update process**
    - `seeder.source` (`SEEDER_SOURCE`) is no longer read.

## [v1.0.10] - 2026-12-02

- **Statistic scope**
    - New endpoint `GET /back-office/access/{eppn}/statistic-scope?category=` returning the
      institution and the program of a user for the statistics. Each one is only returned when the
      affiliations of the category lead to a single value.

## [v1.0.9] - 2026-11-17

- **Files owned by the back office**
    - The terms of use are registered and stored by this service, through the file registry of
      `avenirs-portfolio-common`, instead of being relayed to the portfolio api over HTTP.
      `ApiFileClient` is gone.
    - New endpoints `POST back-office/files` and `GET back-office/storage/{fileId}`, both behind
      authentication. The `url` of the `FileDTO` returned by a terms of use upload now points at
      `back-office/storage`.
    - The uploader of a file is the external user matching the authenticated principal or, when
      there is none (for instance with `security.authentication.filter=disabled`), an identifier
      derived from the principal name.
- **Update process**
    - New table `file`, and new foreign key `fk_cgu_file` from `cgu.file_id`, created `NOT VALID`:
      the terms of use published before this version point at a file of the api that was not
      copied over. Publish them again, then run `ALTER TABLE cgu VALIDATE CONSTRAINT fk_cgu_file;`.
    - New properties `file.registry.enabled` (`true`), `file.storage.type` (`local` by default,
      `s3` for an object storage), `file.storage.local-path` and `file.storage.endpoint-prefix`.
      With `s3`, the `file.storage.s3.*` properties of the portfolio api apply here as well.
    - Properties `avenirs.api.file.endpoint` and `avenirs.api.storage.endpoint` removed.
    - With the `local` backend, the files land in `/workspace/app/target/storage`: mount a volume
      there, or they are lost when the container is recreated.

## [v1.0.8] - 2026-09-25

- **Terms of use consultation**
    - New endpoint `GET back-office/cgu/latest`, open without authentication, which returns the highest published
      version of the terms of use: its identifier, its version, its upload date and the html content itself, read from
      the api through the `FileClient` contract of `avenirs-portfolio-common` (#2691).
    - It answers `404 CGU_NOT_FOUND` as long as no version has been published.
    - The endpoint carries its own path segment rather than answering on `back-office/cgu`, because
      `security.permit-all-paths` opens a path prefix for every method: opening `back-office/cgu` would have opened the
      upload with it.
- **Update process**
    - New property `avenirs.api.storage.endpoint` (default `${avenirs.api.base-url}/storage`), the public path the api
      serves file contents on.
    - `security.permit-all-paths` gained `/back-office/cgu/latest`. Environments overriding that property have to add
      it, otherwise the front gets a 401 on the terms of use.

## [v1.0.7] - 2026-09-24

- **Terms of use upload**
    - New endpoint `POST back-office/cgu`, which takes a multipart `file` part and requires the `cgu:update` authority.
      It accepts an html file, hands it to the file feature of the api through the `FileClient` contract of
      `avenirs-portfolio-common` and returns the created `FileDTO`. Anything that is not `text/html` is rejected
      (#2683).
    - The call to the api relays the signed context of the logged-in user, so the api authenticates the same user and
      records it as the uploader of the file.
- **Update process**
    - New table `cgu`, holding the id of the file created by the api, an incremental version and the upload date. The
      version carries a unique constraint, so two concurrent publications cannot land on the same one.
    - New properties `avenirs.api.base-url` (default `http://localhost:10000`) and `avenirs.api.file.endpoint`
      (default `${avenirs.api.base-url}/files`). They must point at the portfolio api of the environment.
    - The external user referential seeds one more account, `super.admin@university.com`, declared as
      `ROLE_SUPER_ADMIN` by `seeder.rbac.super-admin-logins` in the security service. Reseed to get it. The already
      seeded `aya.germain@university.com` carries that role too.

## [v1.0.6] - 2026-09-11

- **Institution, group and program exposed to the other services**
    - New read endpoints `GET back-office/institutions/{id}`, `GET back-office/groups/{id}` and
      `GET back-office/groups/{id}/program`, protected by the API key alone. The admin endpoints under
      `back-office/admin` are unchanged.
    - The program endpoint walks the parent chain of a group up to its topmost ancestor, so a caller holding a student
      group resolves the program without knowing the hierarchy.
    - `EInstitutionType` and `EGroupType` moved to `avenirs-portfolio-common`, where the shared DTOs need them.
- **Update process**
    - Seeded institution and group ids are now derived from the `hai` and the `id_si_sco` instead of being random.
      Existing rows keep their current ids, since the seeder upserts on those keys. Recreate the database to pick up the
      derived ids, which the other services reference in their own seed data.

## [v1.0.5] - 2025-12-09
- Fix:
   - remove user package as it is no longer used.
   - add missing user service configuration.

## [v1.0.4] - 2025-12-04
- Configuration to use NoOp User Service

## [v1.0.3] - 2025-12-21
- Fix missing indices

## [v1.0.2] - 2025-10-16

- Settings for API Key.

## [v1.0.1] - 2025-10-01

- Fix:
    - spring security configuration.
    - some common objects moved to avenirs-portfolio-common repository.

## [v1.0.0] - 2025-09-23

- Initial version, the features were moved from avenirs-portfolio-api and reorganized.
