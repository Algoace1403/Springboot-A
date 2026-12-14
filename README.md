# DevConnect API – Lab 01 (Group A)

Spring Boot REST API for developer profiles and their projects. Built on the Group A starter
([DevConnect-2](https://github.com/ayushsharmasst/DevConnect-2)).

Stack: Java 17+, Spring Boot 4.1, Spring Data JPA, PostgreSQL.

## Setup

1. Create the database (run as a PostgreSQL admin, e.g. `psql -U postgres`):

   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your-password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

2. Copy `.env.example` to `.env` and set `DB_PASSWORD`. `.env` is git-ignored.

3. Start the app from the project folder:

   ```bash
   ./mvnw spring-boot:run
   ```

It runs on http://localhost:8080 (`GET /health` to check). Hibernate creates the tables, and
`data.sql` adds six skills and a unique index on project owner and title. On a new database their IDs are:

| 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|
| Java | Spring Boot | PostgreSQL | React | Python | Docker |

On an existing database, check them with `SELECT skill_id, name FROM skills;`. If the `developers`
table already existed, also run `ALTER TABLE developers ALTER COLUMN bio TYPE varchar(2000);`,
because Hibernate does not widen existing columns.

## Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/v1/developers` | Create | 201 |
| GET | `/api/v1/developers` | List all | 200 |
| GET | `/api/v1/developers/{id}` | Get by ID | 200 |
| PUT | `/api/v1/developers/{id}` | Full update | 200 |
| PATCH | `/api/v1/developers/{id}` | Partial update | 200 |
| GET | `/api/v1/developers/search?skill=Java` | Search by skill | 200 |
| POST | `/api/v1/projects` | Create | 201 |
| GET | `/api/v1/projects` | List all | 200 |
| GET | `/api/v1/projects/{id}` | Get by ID | 200 |
| PUT | `/api/v1/projects/{id}` | Full update | 200 |
| PATCH | `/api/v1/projects/{id}` | Partial update | 200 |
| GET | `/api/v1/projects/search?skill=Java` | Search by skill | 200 |
| GET | `/api/v1/projects/developers/{id}` | Projects the developer owns or is a member of | 200 |

Errors:

- **400**: invalid or missing fields.
- **404**: unknown ID in the path, or an unknown `ownerId` / skill ID in the body.
- **409**: email or phone number already used by another developer, or the owner already has a
  project with that title (case is ignored).

A list or search with no results returns 200 and `[]`. Skill search matches the full skill name
and ignores case.

## Request fields

**Developer**

| Field | POST | PUT | PATCH | Notes |
|---|---|---|---|---|
| `name` | required | required | optional | 2–100 characters |
| `email` | required | required | optional | unique, stored in lower case |
| `phoneNumber` | required | required | optional | unique, e.g. `+919876543210` |
| `bio` | required | required | optional | up to 2000 characters |
| `yearsOfExperience` | required | required | optional | 0–60 |
| `githubUrl`, `linkedInUrl` | optional | optional | optional | valid URL, not empty |
| `skillIds` | optional | required | optional | IDs of existing skills |

**Project**

| Field | POST | PUT | PATCH | Notes |
|---|---|---|---|---|
| `projectTitle` | required | required | optional | up to 255 characters |
| `description` | required | required | optional | up to 255 characters |
| `ownerId` | required | required | optional | ID of an existing developer |
| `githubUrl` | optional | optional | optional | valid URL, not empty |
| `techStackIds` | optional | required | optional | IDs of existing skills |

**PUT and PATCH**

- PUT replaces the whole record. An optional URL that is left out is cleared. The skill list must
  be sent, so it cannot be wiped by accident; send `[]` for no skills.
- PATCH changes only the fields that are sent. An explicit `null` is treated as "not sent", so the
  value stays the same. To clear a URL, use PUT.
- In both, a skill list replaces the old one; it is not added to it.
- IDs and timestamps are set by the server. If a request contains them, they are ignored.

## Response fields

**Developer:** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`,
`skills` (names), `activeProjectCount` (projects owned), `createdAt`, `updatedAt`.
The phone number is not returned, as in the starter's DTO.

**Project:** `id`, `projectTitle`, `description`, `techStack` (names), `owner` (`id`, `name`),
`githubUrl`, `createdAt`.

## Starter code that was changed

- `ProjectMember`: `developer` and `project` were `@ManyToMany` on single objects; now `@ManyToOne`.
- `Developer.bio`: column length is now 2000, to match the DTO limit.
- `Project.setTechStack` added to the old list; it now replaces it.
- Skill search compared the `Skill` entity with text; it now compares `s.name`.
- `findByEmailAndPhoneNumber` was unused and its SQL used columns that do not exist; removed.
- Empty lists returned 404; they now return 200 with `[]`.
- The unused `name` and `count` parameters of the developer search were removed.

## Checks performed

`postman/DevConnect-Lab01.postman_collection.json` has 44 requests with 74 assertions, covering
every endpoint and the 400, 404 and 409 cases. Import it into Postman and run it in order, or:

```bash
npx newman run postman/DevConnect-Lab01.postman_collection.json
```

All assertions pass, on Java 17 and Java 24. Also checked by hand: responses are identical after an application restart,
the projects-by-developer endpoint finds projects through membership without duplicates, and when
12 identical create requests are sent at the same time, one gets 201 and the other 11 get 409.

## Known limits

Skills and project members have no endpoints, as the lab does not ask for them. Skills come from
`data.sql`; members can only be added in the database.
