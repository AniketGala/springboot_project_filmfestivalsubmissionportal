# Film Festival Submission Portal — Lab 02

This Spring Boot 3.3.5 / Java 17 application implements the two Lab 02 resources: filmmaker profiles and film listings. The REST API returns DTOs and persists records in an H2 file database.

## Technology

The project uses Spring Web for REST endpoints, Spring Data JPA and Hibernate for persistence, Jakarta Validation for request validation, H2 for the relational database, and JUnit and MockMvc for integration tests. Maven Wrapper supplies Maven 3.9.9.

## Run and test

Install a Java 17 JDK and ensure `java` is on your PATH. Maven is available through the included wrapper. Run these commands from the project root.

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd clean test
```

On macOS/Linux, use `./mvnw` in place of `mvnw.cmd`. Maven Wrapper downloads Maven 3.9.9 on its first run. The database is stored under `./data/filmfestivaldb` and remains available after application restarts. The H2 console is at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/filmfestivaldb`, user `sa`, empty password). Settings are in `src/main/resources/application.properties`. For example, set `SERVER_PORT` or `SPRING_DATASOURCE_URL` in the environment to override the port or database URL.

## Resources and relationship

- `FilmmakerProfile` stores `name`, unique `email`, nullable `bio`, and a set of tags.
- `FilmEntry` stores `title`, nullable `synopsis`, a set of tags, and a required `ManyToOne` owner.
- Tags use JPA element-collection tables, allowing JPQL to compare complete tag values case-insensitively. The `distinct` queries prevent duplicate resource results.
- Emails are trimmed and stored lowercase. Duplicate checks are case-insensitive and return HTTP 409.

Create, replace and patch requests use separate DTOs. Services map those requests to entities and return response DTOs. A listing response contains `ownerId` and does not serialize the owner entity. Updates retain the existing generated ID.

## PATCH null policy

PATCH request classes track whether each JSON property was supplied. An omitted property leaves the stored value unchanged. For nullable fields (`bio`, `synopsis`), explicit `null` clears the field. Explicit `null` for `tags` clears the tag collection. Explicit `null` or blank values for required fields (`name`, `email`, `title`, `ownerId`) return HTTP 400. `ownerId` must reference an existing profile or the request returns 404.

PUT is full replacement: send the complete resource representation. Nullable fields may be `null`; omitted tag collections are treated as empty.

## Endpoints

| Method | Path | Action |
|---|---|---|
| POST | `/api/profiles` | Create a profile (201) |
| GET | `/api/profiles` | List profiles (200) |
| GET | `/api/profiles/{id}` | Retrieve a profile (200 / 404) |
| PUT | `/api/profiles/{id}` | Replace a profile (200 / 404) |
| PATCH | `/api/profiles/{id}` | Partially update a profile (200 / 400 / 404) |
| GET | `/api/profiles/search?tag=documentary` | Exact case-insensitive profile tag search |
| POST | `/api/listings` | Create a listing (201) |
| GET | `/api/listings` | List listings (200) |
| GET | `/api/listings/{id}` | Retrieve a listing (200 / 404) |
| PUT | `/api/listings/{id}` | Replace a listing (200 / 400 / 404) |
| PATCH | `/api/listings/{id}` | Partially update a listing (200 / 400 / 404) |
| GET | `/api/listings/search?tag=short-film` | Exact case-insensitive listing tag search |
| GET | `/api/listings/by-owner/{ownerId}` | List a profile's listings (200 / 404) |

Invalid DTO input returns 400, missing resources and owners return 404, and duplicate emails return 409. Successful creation returns 201 and successful reads and updates return 200. Errors use Spring Boot's standard error response. Service errors include a reason in the message field.

## Sample requests and responses

Create a profile:

```http
POST /api/profiles
Content-Type: application/json

{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Example response (the generated `id` varies):

```json
{
  "id": 1,
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Create a listing using that profile ID:

```http
POST /api/listings
Content-Type: application/json

{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

Example response:

```json
{
  "id": 1,
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

See [requests.http](requests.http) for a runnable request checklist covering create, list, retrieve, replace, patch, tag searches, and owner lookups.

Set `profileId` and `listingId` in that file to the IDs returned by the create requests before running the subsequent requests. For example, a profile PATCH can contain `{"bio":null}` and a listing PATCH can contain `{"title":"Night Market Revised"}`. PUT bodies include the required fields, such as `{"name":"Mira Sen","email":"mira@example.test","bio":null,"tags":["documentary"]}` for a profile and `{"title":"Night Market","synopsis":null,"tags":["short-film"],"ownerId":1}` for a listing.

## Verification

The integration test suite exercises the sample flow, reads, PUT replacement, PATCH preservation and null behavior, exact and case-insensitive tag searches, invalid input, missing resources and owners, and duplicate email handling. A separate test restarts the application context against an isolated H2 file to verify persistence.

The clean test run passed 5 tests with 0 failures, 0 errors and 0 skipped. The sample workflow and persistence across two application launches were also verified over HTTP using an isolated H2 file.
