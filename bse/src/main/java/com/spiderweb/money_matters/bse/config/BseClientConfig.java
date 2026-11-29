package com.spiderweb.money_matters.bse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Spring configuration for the BSE module's HTTP infrastructure.
 */
@Configuration
public class BseClientConfig {

    /**
     * Provides a dedicated {@link RestClient} instance for the BSE module with explicit timeouts.
     * <p>
     * Connect timeout: 10 seconds.
     * Read timeout: 30 seconds (BSE scrip data payload is ~1 MB JSON).
     * </p>
     */
    @Bean
    public RestClient bseRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(30).toMillis());
        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }

}
