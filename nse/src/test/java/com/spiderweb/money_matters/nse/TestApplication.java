package com.spiderweb.money_matters.nse;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Minimal Spring Boot application configuration class used by tests within the nse module.
 * <p>
 * {@code @WebMvcTest} and {@code @SpringBootTest} search upwards through packages to find
 * a class annotated with {@code @SpringBootConfiguration} (or {@code @SpringBootApplication}).
 * Since the primary {@code MoneyMattersApplication} resides in the separate {@code application}
 * module, this class provides that anchor for the {@code nse} module's slice tests.
 * </p>
 */
@SpringBootApplication
class TestApplication {
}
