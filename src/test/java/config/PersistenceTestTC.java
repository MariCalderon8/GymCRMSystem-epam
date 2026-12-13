package config;

import com.epam.training.gym.config.PersistenceConfig;
import com.epam.training.gym.dao.impl.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;


@Tag("test-containers")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class PersistenceTestTC {

    protected static AnnotationConfigApplicationContext context;
    protected static EntityManager entityManager;

    private static PostgreSQLContainer postgres;
    private static JpaTransactionManager transactionManager;
    private TransactionStatus transaction;

    /**
     * Initializes the PostgreSQL container and Spring context once.
     */
    @BeforeAll
    static synchronized void startDatabase() throws IOException {
        if (context != null && context.isActive()) {
            return;
        }

        postgres = new PostgreSQLContainer("postgres:17")
                .withDatabaseName("gym_crm_test")
                .withUsername("test")
                .withPassword("test");

        // Release shared resources when the JVM shuts down.
        Runtime.getRuntime().addShutdownHook(new Thread(PersistenceTestTC::stopDatabase));
        postgres.start();
        initializeDatabase();

        context = new AnnotationConfigApplicationContext();

        // Override database properties with the container connection details.
        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("testProperties", Map.of(
                        "db.url", postgres.getJdbcUrl(),
                        "db.username", postgres.getUsername(),
                        "db.password", postgres.getPassword(),
                        "hibernate.hbm2ddl.auto", "validate",
                        "hibernate.show_sql", "false",
                        "hibernate.format_sql", "false"
                ))
        );

        // Register the existing persistence configuration and DAO beans.
        context.register(
                PersistenceConfig.class,
                UserDaoImpl.class,
                TraineeDaoImpl.class,
                TrainerDaoImpl.class,
                TrainingDaoImpl.class,
                TrainingTypeDaoImpl.class
        );

        context.refresh();
        transactionManager = context.getBean(JpaTransactionManager.class);

        // Use the EntityManager associated with the current transaction.
        entityManager = SharedEntityManagerCreator.createSharedEntityManager(
                context.getBean(EntityManagerFactory.class));
    }

    /**
     * Creates an empty database schema using the existing SQL script.
     */
    private static void initializeDatabase() throws IOException {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );

        // The database is already created by Testcontainers.
        String schema = Files.readString(Path.of("database/schema.sql")).replace("CREATE DATABASE gym_crm;", "");

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ByteArrayResource(schema.getBytes(StandardCharsets.UTF_8)));
        populator.execute(dataSource);
    }

    /**
     * Starts an independent transaction before each test.
     */
    @BeforeEach
    void beginTransaction() {
        transaction = transactionManager.getTransaction(
                new DefaultTransactionDefinition());
    }

    /**
     * Rolls back changes after each test to maintain test isolation.
     */
    @AfterEach
    void rollbackTransaction() {
        if (transaction != null && !transaction.isCompleted()) {
            transactionManager.rollback(transaction);
        }
    }

    /**
     * Releases shared persistence resources when the JVM shuts down.
     */
    private static void stopDatabase() {
        try {
            if (context != null) {
                context.close();
            }
        } finally {
            if (postgres != null) {
                postgres.stop();
            }
        }
    }
}
