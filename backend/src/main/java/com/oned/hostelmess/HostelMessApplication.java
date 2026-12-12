package com.oned.hostelmess;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Hostel-Mess: Online Food Managing System.
 * Spring Boot REST API + static frontend (served from /).
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class HostelMessApplication {
    public static void main(String[] args) {
        SpringApplication.run(HostelMessApplication.class, args);
    }
}
