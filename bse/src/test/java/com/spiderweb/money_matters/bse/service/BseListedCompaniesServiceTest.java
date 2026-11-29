package com.spiderweb.money_matters.bse.service;

import com.spiderweb.money_matters.bse.client.BseHttpClient;
import com.spiderweb.money_matters.bse.model.BseListedCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BseListedCompaniesServiceTest {

    private static final String SAMPLE_JSON = """
            [
              {
                "SCRIP_CD": "500002",
                "Scrip_Name": "ABB",
                "SCRIP_NAME": "ABB India Limited",
                "Status": "Active",
                "Group": "A",
                "Face_Value": "2.00",
                "ISIN_NUMBER": "INE117A01022",
                "Industry": "Heavy Electrical Equipment",
                "Segment": "Equity"
              },
              {
                "SCRIP_CD": "500209",
                "Scrip_Name": "INFY",
                "SCRIP_NAME": "INFOSYS LTD.",
                "Status": "Active",
                "Group": "A",
                "Face_Value": "5.00",
                "ISIN_NUMBER": "INE009A01021",
                "Industry": "Computers - Software",
                "Segment": "Equity"
              }
            ]
            """;

    @Mock
    private BseHttpClient bseHttpClient;

    @InjectMocks
    private BseListedCompaniesService service;

    @BeforeEach
    void setUp() {
        lenient().when(bseHttpClient.fetchScripDataJson()).thenReturn(SAMPLE_JSON);
    }

    @Test
    void initialCacheIsEmpty() {
        assertThat(service.getListedCompanies()).isNotNull().isEmpty();
        assertThat(service.getLastRefreshedAt()).isNull();
    }

    @Test
    void refreshCache_parsesAndPopulatesCache() {
        service.refreshCache();

        List<BseListedCompany> companies = service.getListedCompanies();
        assertThat(companies).hasSize(2);

        BseListedCompany abb = companies.get(0);
        assertThat(abb.getScripCode()).isEqualTo("500002");
        assertThat(abb.getScripId()).isEqualTo("ABB");
        assertThat(abb.getCompanyName()).isEqualTo("ABB India Limited");
        assertThat(abb.getGroup()).isEqualTo("A");
        assertThat(abb.getFaceValue()).isEqualByComparingTo(new BigDecimal("2.00"));
        assertThat(abb.getIsinNumber()).isEqualTo("INE117A01022");
        assertThat(abb.getIndustry()).isEqualTo("Heavy Electrical Equipment");
        assertThat(abb.getSegment()).isEqualTo("Equity");
        assertThat(abb.getStatus()).isEqualTo("Active");

        BseListedCompany infy = companies.get(1);
        assertThat(infy.getScripCode()).isEqualTo("500209");
        assertThat(infy.getScripId()).isEqualTo("INFY");
    }

    @Test
    void refreshCache_updatesTimestamp() {
        assertThat(service.getLastRefreshedAt()).isNull();
        service.refreshCache();
        assertThat(service.getLastRefreshedAt()).isNotNull();
    }

    @Test
    void refreshCache_returnsImmutableList() {
        service.refreshCache();
        assertThat(service.getListedCompanies()).isUnmodifiable();
    }

    @Test
    void refreshCache_doesNotUpdateCache_whenBodyIsBlank() {
        when(bseHttpClient.fetchScripDataJson()).thenReturn("   ");
        service.refreshCache();
        assertThat(service.getListedCompanies()).isEmpty();
    }

    @Test
    void refreshCache_retainsPreviousData_onFailure() {
        service.refreshCache();
        assertThat(service.getListedCompanies()).hasSize(2);

        when(bseHttpClient.fetchScripDataJson()).thenThrow(new RuntimeException("BSE API down"));
        service.refreshCache();

        assertThat(service.getListedCompanies()).hasSize(2);
    }

}
