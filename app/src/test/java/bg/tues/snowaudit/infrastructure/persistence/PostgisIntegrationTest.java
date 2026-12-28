package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.tracking.Crew;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Base for tests that need the real database: the same PostGIS image as docker-compose,
 * started once in Docker for all integration tests. Flyway creates the schema and the demo data.
 * Every test runs in a transaction that is rolled back, so tests do not affect each other.
 */
@SpringBootTest
@Transactional
public abstract class PostgisIntegrationTest {

    private static final DockerImageName POSTGIS_IMAGE =
            DockerImageName.parse("postgis/postgis:17-3.5").asCompatibleSubstituteFor("postgres");

    private static final PostgreSQLContainer POSTGIS = new PostgreSQLContainer(POSTGIS_IMAGE);

    static {
        POSTGIS.start();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGIS::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGIS::getUsername);
        registry.add("spring.datasource.password", POSTGIS::getPassword);
    }

    @Autowired
    protected EntityManager entityManager;

    /** Writes pending changes and forgets loaded entities, so the next read really hits the database. */
    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    protected Crew crew(String name) {
        return entityManager.createQuery("select c from Crew c where c.name = :name", Crew.class)
                .setParameter("name", name)
                .getSingleResult();
    }

    /** Users are not part of the demo data, so tests that need one create it. */
    protected Long newCitizenId() {
        Object id = entityManager.createNativeQuery("""
                        INSERT INTO app_user (email, password_hash, role)
                        VALUES ('citizen-' || gen_random_uuid() || '@test', 'not-a-real-hash', 'CITIZEN')
                        RETURNING id
                        """)
                .getSingleResult();
        return ((Number) id).longValue();
    }

    protected CleaningObject object(String name) {
        return entityManager.createQuery("select o from CleaningObject o where o.name = :name", CleaningObject.class)
                .setParameter("name", name)
                .getSingleResult();
    }
}
