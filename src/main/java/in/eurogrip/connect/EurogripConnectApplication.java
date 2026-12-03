package in.eurogrip.connect;

import in.eurogrip.connect.config.SupabaseAuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties(SupabaseAuthProperties.class)
public class EurogripConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurogripConnectApplication.class, args);
    }
}
