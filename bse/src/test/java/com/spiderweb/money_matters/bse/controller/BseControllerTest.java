package com.spiderweb.money_matters.bse.controller;

import com.spiderweb.money_matters.bse.model.BseListedCompany;
import com.spiderweb.money_matters.bse.service.BseListedCompaniesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BseController.class)
class BseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BseListedCompaniesService bseListedCompaniesService;

    @Test
    void getListedCompanies_returns200_withDataAndHeader() throws Exception {
        BseListedCompany company = new BseListedCompany();
        company.setScripCode("500209");
        company.setScripId("INFY");
        company.setCompanyName("INFOSYS LTD.");
        company.setGroup("A");
        company.setFaceValue(new BigDecimal("5.00"));
        company.setIsinNumber("INE009A01021");

        Instant refreshedAt = Instant.parse("2026-11-29T01:45:00Z");

        when(bseListedCompaniesService.getListedCompanies()).thenReturn(List.of(company));
        when(bseListedCompaniesService.getLastRefreshedAt()).thenReturn(refreshedAt);

        mockMvc.perform(get("/bse/listed-companies"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Cache-Refreshed-At", "2026-11-29T01:45:00Z"))
                .andExpect(jsonPath("$[0].scripCode").value("500209"))
                .andExpect(jsonPath("$[0].scripId").value("INFY"))
                .andExpect(jsonPath("$[0].companyName").value("INFOSYS LTD."));
    }

    @Test
    void getListedCompanies_returns204_whenCacheEmpty() throws Exception {
        when(bseListedCompaniesService.getListedCompanies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/bse/listed-companies"))
                .andExpect(status().isNoContent());
    }

}
