package com.spiderweb.money_matters.nse.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * NSE-module-scoped OpenAPI (Swagger) configuration.
 *
 * <p>
 * Registers the {@link GroupedOpenApi} group that scopes Swagger UI to the
 * {@code /nse/**} path prefix, so the NSE module appears as a separate API group
 * in the Swagger UI group selector.
 * </p>
 *
 * <p>
 * Global OpenAPI metadata (title, version, contact, servers) is defined in
 * {@code com.spiderweb.money_matters.config.OpenApiConfig} inside the {@code application} module.
 * </p>
 *
 * <p>
 * Swagger UI: {@code http://localhost:<port>/swagger-ui.html}<br>
 * Raw OpenAPI JSON: {@code http://localhost:<port>/v3/api-docs}
 */
@Configuration
public class NseOpenApiConfig {

    /**
     * OpenAPI group for the NSE (National Stock Exchange) module.
     *
     * <p>
     * Groups all endpoints under the {@code /nse/**} path prefix and tagged with {@code NSE}.
     * Visible in Swagger UI via the top-right group selector.
     * </p>
     */
    @Bean
    public GroupedOpenApi nseApiGroup() {
        return GroupedOpenApi.builder()
                .group("nse")
                .displayName("NSE — National Stock Exchange")
                .pathsToMatch("/nse/**")
                .build();
    }

}
