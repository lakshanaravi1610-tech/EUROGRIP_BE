package in.eurogrip.connect.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Lets DATABASE_URL be pasted the way hosts such as Render give it,
 * postgresql://user:password@host/database, as well as in the JDBC form.
 * A user and password inside the URL win over DATABASE_USERNAME and DATABASE_PASSWORD.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    // Never include the value itself: it holds the password.
    private static final String INVALID =
            "DATABASE_URL is not a valid database address. Expected postgresql://user:password@host/database";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> settings = datasourceSettings(environment.getProperty("DATABASE_URL"));
        if (!settings.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("databaseUrl", settings));
        }
    }

    /** Empty when the value needs no translation. */
    static Map<String, Object> datasourceSettings(String databaseUrl) {
        if (databaseUrl == null) {
            return Map.of();
        }
        String value = databaseUrl.trim();
        if (value.startsWith("jdbc:") && value.contains("@")) {
            value = value.substring("jdbc:".length());
        }
        if (!value.startsWith("postgres://") && !value.startsWith("postgresql://")) {
            return Map.of();
        }
        URI uri;
        try {
            uri = new URI(value);
        } catch (URISyntaxException exception) {
            throw new IllegalStateException(INVALID);
        }
        if (uri.getHost() == null || uri.getRawPath().length() < 2) {
            throw new IllegalStateException(INVALID);
        }

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
        if (uri.getPort() != -1) {
            jdbcUrl.append(':').append(uri.getPort());
        }
        jdbcUrl.append(uri.getRawPath());
        if (uri.getRawQuery() != null) {
            jdbcUrl.append('?').append(uri.getRawQuery());
        }

        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("spring.datasource.url", jdbcUrl.toString());
        String userInfo = uri.getRawUserInfo();
        if (userInfo != null) {
            int colon = userInfo.indexOf(':');
            settings.put("spring.datasource.username", decode(colon < 0 ? userInfo : userInfo.substring(0, colon)));
            if (colon >= 0) {
                settings.put("spring.datasource.password", decode(userInfo.substring(colon + 1)));
            }
        }
        return settings;
    }

    private static String decode(String part) {
        // URLDecoder is meant for forms, where "+" means a space. In a URL it is just "+".
        return URLDecoder.decode(part.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
