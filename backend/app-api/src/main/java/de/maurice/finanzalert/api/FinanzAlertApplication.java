package de.maurice.finanzalert.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bootstrap-Klasse. @ComponentScan/@EnableJpaRepositories/@EntityScan muessen
 * EXPLIZIT mit basePackages gesetzt werden: Spring Boots automatisches
 * JPA-Repository-Scanning schaut nur in das Package dieser Hauptklasse,
 * unabhaengig von @ComponentScan.basePackages - sonst "Found 0 JPA repository
 * interfaces" (siehe learnings.md).
 */
@SpringBootApplication
@ComponentScan(basePackages = "de.maurice.finanzalert")
@EnableJpaRepositories(basePackages = "de.maurice.finanzalert")
@EntityScan(basePackages = "de.maurice.finanzalert")
@EnableScheduling
public class FinanzAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanzAlertApplication.class, args);
    }
}
