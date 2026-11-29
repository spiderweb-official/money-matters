package com.spiderweb.money_matters.bse.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalized configuration properties for the BSE data integration module.
 * <p>
 * All properties are prefixed with {@code bse} in {@code application.yaml}.
 * </p>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "bse")
public class BseProperties {

    /**
     * BSE India homepage base URL.
     * Default: {@code https://www.bseindia.com}
     */
    private String baseUrl = "https://www.bseindia.com";

    /**
     * BSE API endpoint URL for active equity securities.
     * Default: {@code https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active}
     */
    private String apiUrl = "https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active";

    /**
     * Browser User-Agent string sent with BSE requests to avoid CDN blocks.
     */
    private String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

    /**
     * Cron expression for scheduled daily cache refresh (default: every day at 07:15 AM IST).
     */
    private String refreshCron = "0 15 7 * * *";

}
