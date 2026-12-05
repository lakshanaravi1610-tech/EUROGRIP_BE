package in.eurogrip.connect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EurogripConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurogripConnectApplication.class, args);
    }
}
