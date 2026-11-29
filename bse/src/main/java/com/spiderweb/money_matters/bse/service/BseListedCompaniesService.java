package com.spiderweb.money_matters.bse.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spiderweb.money_matters.bse.client.BseHttpClient;
import com.spiderweb.money_matters.bse.model.BseListedCompany;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Service that manages the in-memory cache of BSE-listed companies.
 *
 * <h3>Caching strategy</h3>
 * <ul>
 *   <li>An {@link AtomicReference} holds the latest parsed list — thread-safe and lock-free for reads.</li>
 *   <li>An {@link ApplicationReadyEvent} listener triggers an async eager load after application startup.</li>
 *   <li>{@link Scheduled} triggers a daily refresh at 07:15 AM IST (configurable via {@code bse.refresh-cron}).</li>
 * </ul>
 *
 * <h3>Concurrency & fault tolerance</h3>
 * <p>
 * An {@link AtomicBoolean} guard ensures overlapping triggers skip instead of double-fetching.
 * On failure, the existing cache value is retained so callers continue to receive stale-but-valid data.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BseListedCompaniesService {

    private final BseHttpClient bseHttpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Thread-safe cache of the latest successfully parsed company list.
     */
    private final AtomicReference<List<BseListedCompany>> cache = new AtomicReference<>(Collections.emptyList());

    /**
     * Guards against concurrent executions of {@link #refreshCache()}.
     */
    private final AtomicBoolean isRefreshing = new AtomicBoolean(false);

    /**
     * Timestamp of the last successful cache refresh.
     */
    private volatile Instant lastRefreshedAt;

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Returns the cached list of all active BSE-listed equity securities.
     *
     * @return an unmodifiable {@link List} of {@link BseListedCompany}.
     */
    public List<BseListedCompany> getListedCompanies() {
        return cache.get();
    }

    /**
     * Returns the {@link Instant} at which the cache was last successfully refreshed,
     * or {@code null} if no refresh has occurred yet.
     */
    public Instant getLastRefreshedAt() {
        return lastRefreshedAt;
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("BSE listed companies: scheduling async cache warm-up after application startup.");
        CompletableFuture.runAsync(() -> {
            log.info("BSE listed companies: performing async initial cache load.");
            refreshCache();
        });
    }

    @Scheduled(cron = "${bse.refresh-cron:0 15 7 * * *}")
    public void scheduledRefresh() {
        log.info("BSE listed companies: running scheduled daily cache refresh.");
        refreshCache();
    }

    // -------------------------------------------------------------------------
    // Core refresh logic
    // -------------------------------------------------------------------------

    void refreshCache() {
        if (!isRefreshing.compareAndSet(false, true)) {
            log.info("BSE cache refresh already in progress — skipping concurrent trigger.");
            return;
        }
        try {
            String rawJson = bseHttpClient.fetchScripDataJson();
            if (rawJson == null || rawJson.isBlank()) {
                log.warn("BSE returned an empty or null body. Cache not updated.");
                return;
            }

            List<BseListedCompany> companies = parseJson(rawJson);
            cache.set(Collections.unmodifiableList(companies));
            lastRefreshedAt = Instant.now();

            log.info("BSE cache refreshed successfully. Total companies loaded: {}", companies.size());

        } catch (Exception ex) {
            log.error("Failed to refresh BSE listed companies cache. Retaining previous data. Cause: {}", ex.getMessage(), ex);
        } finally {
            isRefreshing.set(false);
        }
    }

    private List<BseListedCompany> parseJson(String rawJson) throws Exception {
        return objectMapper.readValue(rawJson, new TypeReference<List<BseListedCompany>>() {});
    }

}
