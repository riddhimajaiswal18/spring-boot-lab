# DevConnect Lab 01

Riddhima Jaiswal
25BCS10115
2029 Group A

Developer and Project APIs for the DevConnect lab. Controllers accept and return DTOs. Services map those DTOs to JPA entities and save them in PostgreSQL.

## Setup

Install Java 17, Maven (or use the included `mvnw` wrapper), and PostgreSQL.

Create the database and user, then point the app at them. The values already in `src/main/resources/application.properties` are:

- URL: `jdbc:postgresql://localhost:5432/devconnectc`
- Username: `devconnect_c`
- Password: `scaler123`
- Hibernate `ddl-auto` is `update`, so tables are created or updated on startup and existing rows are kept.

```sql
CREATE USER devconnect_c WITH PASSWORD 'scaler123';
CREATE DATABASE devconnectc OWNER devconnect_c;
```

Start the app:

```bash
./mvnw spring-boot:run
```

The server listens on port 8080.

There is no skill API. Create accepts skill ids, so insert skills after the first startup, when Hibernate has created the `skills` table:

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Language'), ('Spring', 'Framework');
```

If those names already exist, skip the insert and use the ids already in the table. On an empty table they are usually 1 and 2.

## Developer endpoints

Base path: `/api/v1/developers`

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/developers` | 201 |
| GET | `/api/v1/developers` | 200 |
| GET | `/api/v1/developers/{id}` | 200 |
| PUT | `/api/v1/developers/{id}` | 200 |
| PATCH | `/api/v1/developers/{id}` | 200 |
| GET | `/api/v1/developers/search?skill=` | 200 |

Unknown developer id returns 404. Creating or updating a developer with an email or phone that already belongs to someone else returns 409. A missing required field on create or PUT (`name`, `email`, `phoneNumber`, `bio`) returns 400. An unknown skill id returns 404. An empty search returns 200 and `[]`.

Create and PUT body:

- `name`, `email`, `phoneNumber`, `bio` (required)
- `city` (optional)
- `skillIds` (list of skill ids, optional on create)
- `githubUrl`, `linkedInUrl` (optional)
- `yearsOfExperience` (optional number)

Do not send `id`, `createdAt`, or `updatedAt`. The server sets those.

Response fields: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

Each skill is `{ "id", "name", "category" }`. The response does not include owned projects or memberships.

## Project endpoints

Base path: `/api/v1/projects`

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/projects` | 201 |
| GET | `/api/v1/projects` | 200 |
| GET | `/api/v1/projects/{projectId}` | 200 |
| PUT | `/api/v1/projects/{projectId}` | 200 |
| PATCH | `/api/v1/projects/{projectId}` | 200 |
| GET | `/api/v1/projects/search?skill=` | 200 |
| GET | `/api/v1/projects/developer/{developerId}` | 200 |

Unknown project id returns 404. Unknown `ownerId`, or an unknown developer on the projects-by-developer path, returns 404. A known developer who owns no projects returns 200 and `[]`. Missing `projectTitle`, `projectDescription`, or `ownerId` on create or PUT returns 400. Projects have no duplicate-title rule.

Create and PUT body:

- `projectTitle`, `projectDescription`, `ownerId` (required)
- `skills` (list of strings)
- `techStackSkillIds` (list of skill ids)
- `gitHubUrl` (optional)

Do not send `projectId` or `projectCreatedAt`.

Response fields: `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `owner`, `gitHubUrl`, `projectCreatedAt`.

`techStack` uses the same skill summary as developers. `owner` is `{ "id", "name" }`. The response does not include the owner entity, members, or `memberIds`.

Skill search checks both the tech-stack skill name and the string `skills` list. Matching is case-insensitive.

Projects for a developer are the projects that developer owns (`projectOwner`).

## PUT and PATCH

PUT replaces every writable field. Leave an optional field out and it is stored as null. `id` and the creation timestamp from the body are ignored.

PATCH changes a field only when the JSON value is non-null. Leave a field out, or send it as `null`, and the stored value stays as it is. This PATCH cannot clear a value. An empty `skillIds`, `skills`, or `techStackSkillIds` list is a real value and removes those skills.

## Checks performed

These were run against the local app and PostgreSQL:

- Created a developer and a project, then retrieved each one and listed both collections.
- Full update of a developer cleared an omitted `city` and kept the same id. Full update of a project changed the description, cleared an omitted `gitHubUrl`, and kept `projectId` and `projectCreatedAt`.
- Partial update changed only `city` on the developer and only the title on the project. The other fields stayed the same. Sending `bio` or `projectDescription` as JSON `null` did not clear them.
- Skill search found a matching skill (`java`, `JAVA`, `spring`) and returned an empty list for `cobol`.
- Projects by developer returned the owned project. A developer with no projects returned an empty list.
- Unknown developer id, unknown project id, unknown owner id, and projects for an unknown developer returned 404.
- A second developer with the same email, and another with the same phone, returned 409.
- After stopping and starting the app, the same developer city and bio, and the same project title and description, were still returned by the API and were still in the database.

## Not included

Bean Validation annotations are on the create-developer DTO, but the controllers do not use `@Valid`, so those annotations are not enforced. There is no global exception handler, authentication, or pagination. There is no API to create skills. `ProjectMember` is on the model and is not used by these endpoints.
