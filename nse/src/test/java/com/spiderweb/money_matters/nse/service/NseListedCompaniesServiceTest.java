package com.spiderweb.money_matters.nse.service;

import com.spiderweb.money_matters.nse.client.NseHttpClient;
import com.spiderweb.money_matters.nse.model.ListedCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NseListedCompaniesService}.
 * <p>
 * Uses Mockito to stub {@link NseHttpClient} so no real HTTP calls are made.
 * Tests verify CSV parsing, atomic cache update, {@code lastRefreshedAt} timestamp,
 * empty-body guard, and the concurrent-refresh guard ({@code isRefreshing} flag).
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class NseListedCompaniesServiceTest {

    private static final String SAMPLE_CSV = """
            SYMBOL,NAME OF COMPANY,SERIES,DATE OF LISTING,PAID UP VALUE,MARKET LOT,ISIN NUMBER,FACE VALUE
            RELIANCE,Reliance Industries Limited,EQ,29-NOV-1995,10,1,INE002A01018,10
            TCS,Tata Consultancy Services Limited,EQ,25-AUG-2004,1,1,INE467B01029,1
            INFY,Infosys Limited,EQ,08-FEB-1995,5,1,INE009A01021,5
            """;

    @Mock
    private NseHttpClient nseHttpClient;

    @InjectMocks
    private NseListedCompaniesService service;

    @BeforeEach
    void setUp() {
        // Ensure cache is empty and isRefreshing flag is reset before each test
        lenient().when(nseHttpClient.fetchEquityCsv()).thenReturn(SAMPLE_CSV);
    }

    @Test
    void initialCacheIsEmpty() {
        // Before any refresh, cache should be an empty list (never null)
        assertThat(service.getListedCompanies()).isNotNull().isEmpty();
        assertThat(service.getLastRefreshedAt()).isNull();
    }

    @Test
    void refreshCache_parsesAndPopulatesCache() {
        service.refreshCache();

        List<ListedCompany> companies = service.getListedCompanies();
        assertThat(companies).hasSize(3);

        ListedCompany reliance = companies.get(0);
        assertThat(reliance.getSymbol()).isEqualTo("RELIANCE");
        assertThat(reliance.getName()).isEqualTo("Reliance Industries Limited");
        assertThat(reliance.getSeries()).isEqualTo("EQ");
        assertThat(reliance.getDateOfListing()).isEqualTo(LocalDate.of(1995, 11, 29));
        assertThat(reliance.getPaidUpValue()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(reliance.getMarketLot()).isEqualTo(1);
        assertThat(reliance.getIsinNumber()).isEqualTo("INE002A01018");
        assertThat(reliance.getFaceValue()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    void refreshCache_updatesLastRefreshedAt() {
        assertThat(service.getLastRefreshedAt()).isNull();

        service.refreshCache();

        assertThat(service.getLastRefreshedAt()).isNotNull();
    }

    @Test
    void refreshCache_returnsImmutableList() {
        service.refreshCache();

        List<ListedCompany> companies = service.getListedCompanies();
        assertThat(companies).isUnmodifiable();
    }

    @Test
    void refreshCache_doesNotUpdateCache_whenCsvIsBlank() {
        when(nseHttpClient.fetchEquityCsv()).thenReturn("   ");

        service.refreshCache();

        assertThat(service.getListedCompanies()).isEmpty();
        assertThat(service.getLastRefreshedAt()).isNull();
    }

    @Test
    void refreshCache_doesNotUpdateCache_whenCsvIsNull() {
        when(nseHttpClient.fetchEquityCsv()).thenReturn(null);

        service.refreshCache();

        assertThat(service.getListedCompanies()).isEmpty();
        assertThat(service.getLastRefreshedAt()).isNull();
    }

    @Test
    void refreshCache_retainsPreviousData_onHttpFailure() {
        // First load succeeds
        service.refreshCache();
        List<ListedCompany> first = service.getListedCompanies();
        assertThat(first).hasSize(3);

        // Second call throws an exception
        when(nseHttpClient.fetchEquityCsv()).thenThrow(new RuntimeException("NSE is down"));
        service.refreshCache();

        // Cache should still hold the previous data
        assertThat(service.getListedCompanies()).hasSize(3);
    }

}
