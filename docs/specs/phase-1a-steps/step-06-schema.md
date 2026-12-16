# Step 6: Schema

Parent: plan section 6, step 6. Status: IMPLEMENTED (2026-11-24). Depends on: step 5.

## Objective

Liquibase-managed schema for contacts and interactions.

## Tasks

1. Add `spring-boot-starter-liquibase` (verified for Boot 4.2.0).
2. Add the XML master changelog at
   `mcp/src/main/resources/db/changelog/db.changelog-master.xml`, with ordered
   changesets under `db/changelog/changes/`.
3. `contacts`: UUID `id`, `owner_sub` NOT NULL, `name` NOT NULL, `email` nullable, `notes`, `created_at` NOT NULL default now.
4. `interactions`: UUID `id`, `owner_sub` NOT NULL, `contact_id` NOT NULL FK to contacts, `occurred_at` NOT NULL, `summary` NOT NULL.
5. Indexes: `contacts(owner_sub)`, `interactions(owner_sub)`, `interactions(owner_sub, contact_id)`; consider an index to support name/email search.
6. Consider a check constraint rejecting blank `name`.
7. Hibernate/JPA schema generation must be off or `validate` only; Liquibase owns
   the schema.

## Out of scope

Entities and repositories (step 7).

## Done when

- On a clean database (`docker compose down -v`, up), the app starts and
  Liquibase applies the initial changeset.
- A second start is a no-op.
- Inspect tables, indexes, constraints, and `databasechangelog` with `psql` to
  confirm.

The supported local migration lifecycle uses the disposable Compose
`postgres-data` volume. Before switching an existing local volume from the
former Flyway implementation, stop the stack and recreate the volume with
`docker compose down -v`; this intentionally discards local development data.
Preserving an existing Flyway-managed database requires a separate, controlled
baseline/conversion procedure and is not part of Phase 1a.
