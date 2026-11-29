package com.spiderweb.money_matters.bse.client;

import com.spiderweb.money_matters.bse.config.BseProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Low-level HTTP client responsible for fetching equity scrip data from BSE India API.
 *
 * <h3>Two-step request</h3>
 * <p>
 * BSE India API endpoints are protected by Akamai CDN. Calls typically require:
 * 1. A session warm-up request to the BSE homepage ({@code https://www.bseindia.com/}) to acquire session cookies.
 * 2. An API GET request carrying the session cookies, {@code Referer: https://www.bseindia.com/}, and {@code Origin: https://www.bseindia.com}.
 * </p>
 */
@Slf4j
@Component
public class BseHttpClient {

    private final BseProperties properties;
    private final RestClient restClient;

    public BseHttpClient(BseProperties properties,
                         @Qualifier("bseRestClient") RestClient restClient) {
        this.properties = properties;
        this.restClient = restClient;
    }

    /**
     * Fetches the raw JSON list of active equities from BSE India API.
     * Tries direct fetch first; on failure, performs a warm-up handshake and retries with cookies.
     *
     * @return raw JSON string from BSE API.
     */
    public String fetchScripDataJson() {
        log.info("Fetching BSE scrip data from: {}", properties.getApiUrl());
        try {
            String json = downloadJson(null);
            if (json != null && !json.isBlank() && !json.contains("<HTML>")) {
                log.info("Successfully fetched BSE scrip data directly.");
                return json;
            }
        } catch (Exception ex) {
            log.warn("Direct BSE API fetch failed: {}. Attempting session warm-up fallback...", ex.getMessage());
        }

        log.info("Warming up BSE session via homepage: {}", properties.getBaseUrl());
        String cookieHeader = warmUpAndGetCookies();

        log.info("Fetching BSE scrip data with cookies from: {}", properties.getApiUrl());
        return downloadJson(cookieHeader);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private String warmUpAndGetCookies() {
        try {
            ResponseEntity<Void> response = restClient.get()
                    .uri(properties.getBaseUrl())
                    .header(HttpHeaders.USER_AGENT, properties.getUserAgent())
                    .header(HttpHeaders.ACCEPT, "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                    .header(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9")
                    .retrieve()
                    .toBodilessEntity();

            List<String> setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
            if (setCookies == null || setCookies.isEmpty()) {
                log.warn("No cookies received from BSE homepage warm-up.");
                return "";
            }

            String cookieHeader = setCookies.stream()
                    .map(raw -> raw.split(";")[0].strip())
                    .collect(Collectors.joining("; "));

            log.debug("Acquired {} cookie(s) from BSE homepage.", setCookies.size());
            return cookieHeader;
        } catch (Exception ex) {
            log.warn("BSE homepage warm-up failed: {}", ex.getMessage());
            return "";
        }
    }

    private String downloadJson(String cookieHeader) {
        RestClient.RequestHeadersSpec<?> spec = restClient.get()
                .uri(properties.getApiUrl())
                .header(HttpHeaders.USER_AGENT, properties.getUserAgent())
                .header(HttpHeaders.ACCEPT, "application/json, text/plain, */*")
                .header(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9")
                .header(HttpHeaders.REFERER, properties.getBaseUrl() + "/")
                .header(HttpHeaders.ORIGIN, properties.getBaseUrl())
                .header("Sec-Fetch-Site", "same-site")
                .header("Sec-Fetch-Mode", "cors")
                .header("Sec-Fetch-Dest", "empty");

        if (cookieHeader != null && !cookieHeader.isBlank()) {
            spec = spec.header(HttpHeaders.COOKIE, cookieHeader);
        }

        return spec.retrieve().body(String.class);
    }

}
