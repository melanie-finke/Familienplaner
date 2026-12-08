package de.familienplaner;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class FamilienplanerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FamilienplanerApplication.class, args);
    }

    /** Central clock so that time-dependent rules (lockout, session expiry) can be tested. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
