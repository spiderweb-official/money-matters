package com.spiderweb.money_matters.nse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Spring configuration for the NSE module's HTTP infrastructure.
 */
@Configuration
public class NseClientConfig {

    /**
     * Provides a dedicated {@link RestClient} instance for the NSE module with explicit timeouts.
     * <p>
     * A named bean ({@code "nseRestClient"}) avoids {@code NoUniqueBeanDefinitionException}
     * when other modules (e.g., BSE) register their own {@link RestClient} beans.
     * </p>
     * <p>
     * Timeouts are set to prevent threads from stalling indefinitely if the NSE CDN (Akamai)
     * or the NSE archive server becomes unresponsive:
     * <ul>
     *   <li><b>Connect timeout</b>: 10 seconds — time allowed to establish a TCP connection.</li>
     *   <li><b>Read timeout</b>: 30 seconds — time allowed to receive data after connecting
     *       (the EQUITY_L.csv is ~2 MB, so 30 s gives ample headroom on slow links).</li>
     * </ul>
     * </p>
     */
    @Bean
    public RestClient nseRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(30).toMillis());
        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }

}
