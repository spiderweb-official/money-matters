package com.spiderweb.money_matters.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Global OpenAPI (Swagger) configuration for the Money Matters application.
 *
 * <p>
 * Registers the top-level {@link OpenAPI} descriptor — title, description, version,
 * contact, license, and server URLs — shared across all module API groups.
 * </p>
 *
 * <p>
 * Module-specific {@code GroupedOpenApi} beans (e.g., NSE, BSE) are defined in their
 * respective module configuration classes.
 * </p>
 *
 * <p>
 * Swagger UI: {@code http://localhost:<port>/swagger-ui.html}<br>
 * Raw OpenAPI JSON: {@code http://localhost:<port>/v3/api-docs}
 * </p>
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * Top-level OpenAPI descriptor shared across all module groups.
     *
     * <p>Contains application-wide metadata: title, version, contact, license, and server URLs.</p>
     */
    @Bean
    public OpenAPI moneyMattersOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Money Matters API")
                        .description("""
                                **Money Matters** is a financial data platform that aggregates and exposes
                                market information from Indian stock exchanges.

                                ### Available Modules
                                | Module | Description |
                                |--------|-------------|
                                | **NSE** | National Stock Exchange of India — listed equity data |
                                | **BSE** | Bombay Stock Exchange — listed equity data |

                                ### Data Sources
                                - NSE listed companies: `EQUITY_L.csv` from [nsearchives.nseindia.com](https://nsearchives.nseindia.com)
                                - BSE listed companies: `ListofScripData` from [api.bseindia.com](https://api.bseindia.com)

                                ### Notes
                                - All market data is refreshed daily at **07:00 AM IST** (NSE) and **07:15 AM IST** (BSE).
                                - Timestamps are returned in **ISO-8601 UTC** format.
                                """)
                        .version("0.0.1-SNAPSHOT")
                        .contact(new Contact()
                                .name("SpiderWeb")
                                .email("support@spiderweb.com")
                                .url("https://github.com/spiderweb-official/money-matters"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local development server")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project README")
                        .url("https://github.com/spiderweb-official/money-matters#readme"));
    }

}
