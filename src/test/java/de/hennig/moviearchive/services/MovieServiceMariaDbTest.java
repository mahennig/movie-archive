package de.hennig.moviearchive.services;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mariadb.MariaDBContainer;

/**
 * The same tests against MariaDB, the database used in production. H2 differs in sequences, reserved words and the
 * escaping of LIKE patterns. Skipped where Docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
class MovieServiceMariaDbTest extends MovieServiceTest {

    @Container
    @ServiceConnection
    static final MariaDBContainer MARIADB = new MariaDBContainer("mariadb:11.8");
}
