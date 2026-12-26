package spring.stages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class ConnexionMySQLTest {

    @Autowired
    private DataSource dataSource;

    @Test
    public void testConnexion() throws SQLException {
        try (Connection connexion = dataSource.getConnection()) {
            assertTrue(connexion.isValid(2));
            assertEquals("MySQL", connexion.getMetaData().getDatabaseProductName());
            assertEquals("gestion_stages_test", connexion.getCatalog());
        }
    }
}
