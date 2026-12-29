# LockIn API

Spring Boot 4.2 · Java 17 · MySQL

## Run

1. Start MySQL (XAMPP → *Start* next to MySQL, or the MySQL service).
2. If your MySQL `root` user has a password, set it before starting:
   `set DB_PASSWORD=yourpassword` (cmd) or `$env:DB_PASSWORD="yourpassword"` (PowerShell).
3. From this folder: `mvnw spring-boot:run` (or run `LockinApiApplication` from the IDE).

The `lockin` database and its tables are created automatically. The API listens on `http://localhost:8080/api`.
The Android emulator reaches it at `http://10.0.2.2:8080/api`.

## Test

* `mvnw test`: runs the full API flow on an in-memory H2 database, so MySQL isn't needed.
* `api-tests.http`: requests to try by hand against the running server.

## Formats

| Type | Format | Example |
|---|---|---|
| date | `yyyy-MM-dd` | `2026-12-08` |
| time | `HH:mm` | `08:30` |
| date-time | `yyyy-MM-dd'T'HH:mm:ss` (seconds always present) | `2026-12-08T10:25:00` |

Errors always come as `{"error": "message"}` with status 400, 401 or 404.
