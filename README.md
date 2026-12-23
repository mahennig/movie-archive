# Movie Archive

Movie collection manager ("Filmdatenbank"): search, filter, sort, add, edit and delete movies.

Stack: Java 25, Spring Boot 4.1, Vaadin 25 (Flow), Spring Data JPA, MariaDB (H2 for development).

## Configuration

| Variable       | Meaning                   | Default                                  |
|----------------|---------------------------|------------------------------------------|
| `APP_PASSWORD` | Login password (required) | –                                        |
| `APP_USER`     | Login user                | `admin`                                  |
| `DB_URL`       | JDBC URL                  | `jdbc:mariadb://localhost:3307/Henaya`   |
| `DB_USER`      | Database user             | `root`                                   |
| `DB_PASSWORD`  | Database password         | empty                                    |
| `PORT`         | HTTP port                 | `8080`                                   |

## Development

Runs against a local H2 file database in `./data`, login `admin` / `dev`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Tests (UI tests run without a browser; the MariaDB tests need Docker and are skipped without it):

```bash
./mvnw test
```

## Production

```bash
./mvnw -Pproduction package
APP_PASSWORD=... DB_URL=... DB_USER=... DB_PASSWORD=... java -jar target/moviearchive-*.jar
```

Or with Docker:

```bash
docker build -t moviearchive .
docker run -p 8080:8080 -e APP_PASSWORD=... -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... moviearchive
```

The app needs a database user with rights on its own schema only. Use a dedicated user instead of `root`,
keep the database port closed to the internet, and put a reverse proxy with TLS in front of the app.

## Migrating an existing database

Table and column names are unchanged. New ids continue from the existing `hibernate_sequence`.
