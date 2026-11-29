package com.spiderweb.money_matters.nse.controller;

import com.spiderweb.money_matters.nse.model.ListedCompany;
import com.spiderweb.money_matters.nse.service.NseListedCompaniesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Slice tests for {@link NseController} using {@code @WebMvcTest}.
 * <p>
 * Verifies:
 * <ul>
 *   <li>{@code 200 OK} with JSON body and {@code X-Cache-Refreshed-At} header when cache is populated.</li>
 *   <li>{@code 204 No Content} when the cache is empty (cold start failure).</li>
 * </ul>
 * No real HTTP calls are made — {@link NseListedCompaniesService} is mocked.
 * </p>
 */
@WebMvcTest(NseController.class)
class NseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NseListedCompaniesService nseListedCompaniesService;

    // -------------------------------------------------------------------------
    // GET /nse/listed-companies
    // -------------------------------------------------------------------------

    @Test
    void getListedCompanies_returns200_withCompaniesAndCacheHeader() throws Exception {
        ListedCompany reliance = new ListedCompany();
        reliance.setSymbol("RELIANCE");
        reliance.setName("Reliance Industries Limited");
        reliance.setSeries("EQ");
        reliance.setDateOfListing(LocalDate.of(1995, 11, 29));
        reliance.setMarketLot(1);
        reliance.setIsinNumber("INE002A01018");

        Instant refreshedAt = Instant.parse("2026-11-29T01:30:00Z");

        when(nseListedCompaniesService.getListedCompanies()).thenReturn(List.of(reliance));
        when(nseListedCompaniesService.getLastRefreshedAt()).thenReturn(refreshedAt);

        mockMvc.perform(get("/nse/listed-companies"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Cache-Refreshed-At", "2026-11-29T01:30:00Z"))
                .andExpect(jsonPath("$[0].symbol").value("RELIANCE"))
                .andExpect(jsonPath("$[0].name").value("Reliance Industries Limited"))
                .andExpect(jsonPath("$[0].series").value("EQ"))
                .andExpect(jsonPath("$[0].isinNumber").value("INE002A01018"))
                .andExpect(jsonPath("$[0].marketLot").value(1));
    }

    @Test
    void getListedCompanies_returns204_whenCacheIsEmpty() throws Exception {
        when(nseListedCompaniesService.getListedCompanies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/nse/listed-companies"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getListedCompanies_returns200_withUnknownHeader_whenRefreshedAtIsNull() throws Exception {
        ListedCompany tcs = new ListedCompany();
        tcs.setSymbol("TCS");
        tcs.setName("Tata Consultancy Services Limited");

        when(nseListedCompaniesService.getListedCompanies()).thenReturn(List.of(tcs));
        when(nseListedCompaniesService.getLastRefreshedAt()).thenReturn(null);

        mockMvc.perform(get("/nse/listed-companies"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Cache-Refreshed-At", "unknown"))
                .andExpect(jsonPath("$[0].symbol").value("TCS"));
    }

}
