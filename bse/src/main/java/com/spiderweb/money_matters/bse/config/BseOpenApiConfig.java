package com.spiderweb.money_matters.bse.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * BSE-module-scoped OpenAPI (Swagger) configuration.
 *
 * <p>
 * Registers the {@link GroupedOpenApi} group that scopes Swagger UI to the
 * {@code /bse/**} path prefix, so the BSE module appears as a separate API group
 * in the Swagger UI group selector.
 * </p>
 */
@Configuration
public class BseOpenApiConfig {

    /**
     * OpenAPI group for the BSE (Bombay Stock Exchange) module.
     */
    @Bean
    public GroupedOpenApi bseApiGroup() {
        return GroupedOpenApi.builder()
                .group("bse")
                .displayName("BSE — Bombay Stock Exchange")
                .pathsToMatch("/bse/**")
                .build();
    }

}
