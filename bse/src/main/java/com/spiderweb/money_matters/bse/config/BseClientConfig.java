package com.spiderweb.money_matters.bse.config;

import org.conscrypt.Conscrypt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import java.net.http.HttpClient;
import java.security.Security;
import java.time.Duration;

/**
 * Spring configuration for the BSE module's HTTP infrastructure.
 */
@Configuration
public class BseClientConfig {

    /**
     * Provides a dedicated {@link RestClient} instance for the BSE module configured with
     * Conscrypt (BoringSSL) to align TLS ClientHello signatures with Chrome and pass Akamai WAF.
     * <p>
     * Connect timeout: 10 seconds.
     * Read timeout: 30 seconds (BSE scrip data payload is ~1.8 MB JSON).
     * </p>
     */
    @Bean
    public RestClient bseRestClient() {
        try {
            if (Security.getProvider("Conscrypt") == null) {
                Security.insertProviderAt(Conscrypt.newProvider(), 1);
            }
            SSLContext sslContext = SSLContext.getInstance("TLS", Conscrypt.newProvider());
            sslContext.init(null, null, null);

            HttpClient httpClient = HttpClient.newBuilder()
                    .sslContext(sslContext)
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
            factory.setReadTimeout(Duration.ofSeconds(30));

            return RestClient.builder()
                    .requestFactory(factory)
                    .build();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to configure BSE Conscrypt RestClient", ex);
        }
    }

}
