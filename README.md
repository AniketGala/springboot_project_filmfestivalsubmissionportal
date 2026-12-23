# Film Festival Submission Portal — Lab 03

A Spring Boot REST API for filmmaker profiles and their film listings. Each listing belongs to an existing filmmaker. Lab 03 adds request validation, database pagination and consistent error responses to the Lab 02 routes.

## Stack and prerequisites

Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Hibernate, Jakarta Bean Validation, H2, JUnit and MockMvc. The included Maven Wrapper downloads Maven 3.9.9 on first use. Install a JDK 17 or later and ensure `java` is on your PATH.

From the project root on Windows

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd clean test
```

Run the commands in separate terminals if the server is running. On macOS or Linux use `./mvnw`. The API listens on port 8080 by default.

## Database

The default JDBC URL in `src/main/resources/application.properties` is `jdbc:h2:file:./data/filmfestivaldb;DB_CLOSE_ON_EXIT=FALSE`. Run from the project root to use the same file on each launch. Hibernate updates the schema and records persist across restarts. The H2 console is at `http://localhost:8080/h2-console` with user `sa` and an empty password. Use the same file URL in the console.

Set `SPRING_DATASOURCE_URL` or `SERVER_PORT` to override the defaults. Tests use an in-memory database or an isolated temporary file and do not reset the application database. The `data/` and `target/` directories are excluded from Git.

## API and pagination

All collection routes accept `page` (default 0, minimum 0) and `size` (default 10, range 1–100). Results are ordered by ascending ID. Search requires a trimmed `tag` of 1–40 characters and matches complete tags without regard to case. A missing owner returns 404. An out-of-range page returns 200 with empty content and the actual totals.

| Method | Route | Result |
|---|---|---|
| POST | `/api/profiles` | Create profile, 201 |
| GET | `/api/profiles?page=0&size=10` | Profile page |
| GET | `/api/profiles/{id}` | Profile |
| PUT | `/api/profiles/{id}` | Replace profile |
| PATCH | `/api/profiles/{id}` | Update supplied fields |
| GET | `/api/profiles/search?tag=documentary&page=0&size=10` | Profile page |
| POST | `/api/listings` | Create listing, 201 |
| GET | `/api/listings?page=0&size=10` | Listing page |
| GET | `/api/listings/{id}` | Listing |
| PUT | `/api/listings/{id}` | Replace listing |
| PATCH | `/api/listings/{id}` | Update supplied fields |
| GET | `/api/listings/search?tag=short-film&page=0&size=10` | Listing page |
| GET | `/api/listings/by-owner/{ownerId}?page=0&size=10` | Owner's listing page |

IDs must be positive. Successful reads and updates return 200.

## Requests and responses

Create a profile with `Content-Type: application/json`.

```json
{"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}
```

The response includes the generated ID.

```json
{"id":1,"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}
```

Create a listing with the returned profile ID.

```json
{"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}
```

```json
{"id":1,"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}
```

A collection response has this shape.

```json
{"content":[{"id":1,"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}],"page":0,"size":10,"totalElements":1,"totalPages":1,"first":true,"last":true}
```

PUT requires all editable fields, including tags. An empty tag array is valid. For example, `PUT /api/profiles/1` accepts `{"name":"Mira Sen","email":"mira@example.test","bio":"Documentary filmmaker","tags":[]}`. A listing PUT also requires `ownerId`.

PATCH changes only supplied properties. `{"title":"Revised Night Market"}` leaves the synopsis, tags and owner unchanged. `{"tags":[]}` clears tags. `{}` is a no-op. All editable fields are required, so explicit null is rejected. Existing Lab 02 records with missing descriptions can still be read, but a replacement must meet the new rules.

See [requests.http](requests.http) for valid and invalid examples. Set its ID variables to the IDs returned by your create requests.

## Validation and DTOs

Jakarta validation checks the request DTOs. Names and titles must contain 2–100 characters after trimming. Bio and synopsis must contain 5–1000. Email must be valid and at most 254 characters. Tags must be an array of at most 10 nonblank strings, each at most 40 characters after trimming. Owner IDs must be positive integers. JSON strings are trimmed before validation.

Separate create, replace and patch DTOs represent input. Patch setters record which properties were supplied. Services map entities to response DTOs and resolve `ownerId` to a JPA relationship. Page DTOs contain response DTOs and pagination metadata. Generated IDs remain unchanged during updates.

## Errors

Custom exceptions represent missing profiles or listings (404), duplicate email (409) and invalid service input (400). The global advice also handles validation, malformed JSON and invalid parameters (400), preserves framework statuses such as 405 and 415, and returns a generic 500 for unexpected errors.

```json
{"status":404,"message":"Filmmaker profile 999 was not found.","path":"/api/profiles/999","errors":{}}
```

Validation errors include field or parameter messages in `errors`. Non-field errors use an empty object.

## Verification

Run `.\mvnw.cmd clean test`. The suite covers the Lab 02 workflow, validation, pagination, search, error responses, data integrity and file database persistence across application context restarts.

The final `clean test` run passed 33 tests with 0 failures, 0 errors and 0 skipped. The application also started with `spring-boot:run`. Live HTTP checks verified creation, all five paginated routes, an out-of-range page and a listing lookup against an isolated H2 file. The persistence test reopened an isolated file database after closing the first application context.

The build used Java 24 with the compiler targeting Java 17. A separate Java 17 runtime was not available for verification.
