# DevConnect API — Group B

Spring Boot REST API for the **DevConnect** Developer and Project modules, built with a layered Controller → Service → Repository → JPA architecture and strict DTO boundaries.

- **Group:** Group B
- **Repository:** https://github.com/zaid25bcs10197-netizen/DevConnect
- **Java / Spring Boot:** Java 17, Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Jackson 3)

---

## Setup & Database Configuration

### Default Local Setup (H2 File Database)
By default, [application.properties](src/main/resources/application.properties) connects to a local file-backed H2 database at `./data/devconnect` (excluded from Git via `.gitignore`), so data persists across application restarts without any external database setup or committed credentials.

Run the application from the `DevConnectB` directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Run the automated integration test suite:

```powershell
.\mvnw.cmd test
```

The server listens on `http://127.0.0.1:8080`.

### Optional External Database (e.g., PostgreSQL)
Override the datasource via environment variables (never commit credentials):

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnect"
$env:DB_USERNAME="your_user"
$env:DB_PASSWORD="your_password"
$env:DB_DRIVER="org.postgresql.Driver"
.\mvnw.cmd spring-boot:run
```

---

## API Endpoints

### Health & Status
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic application health text | `200` |
| `GET` | `/api/v1/status` | Service metadata and timestamp | `200` |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer profile | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill=...` | Case-insensitive skill search | `200` |
| `PUT` | `/api/v1/developers/{id}` | Full update of developer profile | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile | `200`, `400`, `404`, `409` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project for an existing owner | `201`, `400`, `404` |
| `GET` | `/api/v1/projects` | List all projects | `200` |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve project by ID | `200`, `404` |
| `GET` | `/api/v1/projects/search?skill=...` | Case-insensitive required-skill search | `200` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by a developer | `200`, `404` |
| `PUT` | `/api/v1/projects/{projectId}` | Full update of project | `200`, `400`, `404` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of project | `200`, `400`, `404` |

---

## Request & Response DTO Contracts

### Developer DTOs
- **`DeveloperRequest`** (`POST`, `PUT`):
  - `firstName` (`String`), `lastName` (`String`), `email` (`String`, required & unique case-insensitively), `phone` (`String`, optional & unique when non-null), `bio` (`String`), `city` (`String`), `linkedinURL` (`String`), `githubURL` (`String`), `skills` (`List<String>`), `organisation` (`String`).
- **`DeveloperPatchRequest`** (`PATCH`):
  - Same mutable properties as `DeveloperRequest` using Jackson 3 `JsonNode` fields so omitted keys are distinguishable from explicit `null`.
- **`DeveloperResponse`** (responses):
  - All `DeveloperRequest` fields plus server-controlled `id` (`Long`) and `createdAt` (`LocalDateTime`).

### Project DTOs
- **`ProjectRequest`** (`POST`, `PUT`):
  - `title` (`String`, required), `description` (`String`), `requiredSkills` (`List<String>`), `techStack` (`List<String>`), `lookingFor` (`List<String>`), `ownerId` (`Long`, required — must reference an existing `Developer`), `maxTeamSize` (`Integer`, defaults to `0` if omitted/null, must be `>= 0`), `status` (`String`), `githubUrl` (`String`), `projectType` (`String`).
- **`ProjectPatchRequest`** (`PATCH`):
  - Same mutable properties as `ProjectRequest` using `JsonNode` fields.
- **`ProjectResponse`** (responses):
  - All `ProjectRequest` fields (representing the owner relationship via `ownerId` rather than a nested entity graph) plus server-controlled `id` (`Long`) and `createdAt` (`LocalDateTime`).

### `PUT` vs `PATCH` Semantics (Null & Omitted Fields)
- **`PUT` (Full Update):** Replaces all mutable fields from the request DTO while preserving server-controlled `id` and `createdAt`. Uniqueness (`email`, `phone`) and relationship (`ownerId`) rules are enforced.
- **`PATCH` (Partial Update):**
  - **Omitted fields** remain unchanged.
  - **Explicit JSON `null`** clears nullable fields (`firstName`, `lastName`, `phone`, `bio`, `city`, `linkedinURL`, `githubURL`, `skills` → empty list, `organisation` on Developer; `description`, `requiredSkills` → empty list, `techStack` → empty list, `lookingFor` → empty list, `status`, `githubUrl`, `projectType` on Project).
  - **Non-nullable / required fields** (`email` on Developer; `title`, `ownerId`, `maxTeamSize` on Project) reject explicit `null` with `400 Bad Request`.

---

## Verification & Checks Performed

1. **Automated Integration Tests (`.\mvnw.cmd test`):**
   - `DevConnectBApplicationTests` exercises the full HTTP → Service → Repository → JPA flow via `MockMvc` across both Developer and Project modules, including `POST` (`201`, `409`, `404` unknown owner), `GET` list/by-ID/`404`, case-insensitive skill search (matching & non-matching), projects-by-developer (`200` & `404`), `PUT`, `PATCH` (omitted fields preserved, explicit `null` clears nullable fields, invalid `null` returns `400`), and JSON DTO contract checks.
2. **Live HTTP & Restart Persistence Verification:**
   - Verified endpoints against a running server (`spring-boot:run`) backed by a file-based H2 database across an application stop/start cycle, confirming created and patched Developer/Project records persisted across restart.
3. **Postman Collection:**
   - Included in [DevConnectB.postman_collection.json](DevConnectB.postman_collection.json) with requests for every endpoint and negative test case.

---

## Scope Notes
- Per the Lab 01 specification, Bean Validation annotations, global exception handling (`@ControllerAdvice`), authentication, and pagination are out of scope.
- An unused starter `DELETE /api/v1/projects/{projectId}` stub was removed when refactoring to the required Lab 01 scope. All required Developer and Project endpoints are complete.
