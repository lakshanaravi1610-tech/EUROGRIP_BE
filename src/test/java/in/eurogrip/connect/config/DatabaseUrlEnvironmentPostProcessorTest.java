package in.eurogrip.connect.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

class DatabaseUrlEnvironmentPostProcessorTest {

    @Test
    void translatesTheAddressAHostGives() {
        Map<String, Object> settings = DatabaseUrlEnvironmentPostProcessor.datasourceSettings(
                " postgresql://shop_user:s3cret@dpg-abc123-a/eurogrip_connect_x1 ");

        assertEquals("jdbc:postgresql://dpg-abc123-a/eurogrip_connect_x1", settings.get("spring.datasource.url"));
        assertEquals("shop_user", settings.get("spring.datasource.username"));
        assertEquals("s3cret", settings.get("spring.datasource.password"));
    }

    @Test
    void keepsPortAndOptionsAndDecodesThePassword() {
        Map<String, Object> settings = DatabaseUrlEnvironmentPostProcessor.datasourceSettings(
                "postgres://u:a%40b+c:d@db.example.com:6543/app?sslmode=require");

        assertEquals("jdbc:postgresql://db.example.com:6543/app?sslmode=require",
                settings.get("spring.datasource.url"));
        assertEquals("a@b+c:d", settings.get("spring.datasource.password"));
    }

    @Test
    void acceptsTheHostAddressWithJdbcInFront() {
        Map<String, Object> settings = DatabaseUrlEnvironmentPostProcessor.datasourceSettings(
                "jdbc:postgresql://u:p@dpg-abc123-a/app");

        assertEquals("jdbc:postgresql://dpg-abc123-a/app", settings.get("spring.datasource.url"));
        assertEquals("u", settings.get("spring.datasource.username"));
    }

    @Test
    void leavesJdbcAddressesAndMissingValuesAlone() {
        assertTrue(DatabaseUrlEnvironmentPostProcessor.datasourceSettings(null).isEmpty());
        assertTrue(DatabaseUrlEnvironmentPostProcessor
                .datasourceSettings("jdbc:postgresql://localhost:5432/eurogrip_connect").isEmpty());
    }

    @Test
    void refusesABrokenAddressWithoutRepeatingIt() {
        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> DatabaseUrlEnvironmentPostProcessor.datasourceSettings("postgresql://u:topsecret@ bad/app"));

        assertFalse(failure.getMessage().contains("topsecret"));
    }

    @Test
    void theHostAddressWinsOverSeparateSettings() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DATABASE_URL", "postgresql://real:pw@dpg-abc123-a/app")
                .withProperty("spring.datasource.username", "USER");

        new DatabaseUrlEnvironmentPostProcessor().postProcessEnvironment(environment, new SpringApplication());

        assertEquals("real", environment.getProperty("spring.datasource.username"));
    }
}
