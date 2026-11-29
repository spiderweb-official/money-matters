package com.spiderweb.money_matters;

import com.spiderweb.money_matters.bse.client.BseHttpClient;
import com.spiderweb.money_matters.nse.client.NseHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class MoneyMattersApplicationTests {

	/**
	 * Mocks NseHttpClient so the ApplicationReadyEvent warm-up does not make
	 * live HTTP calls to NSE during CI or offline builds.
	 */
	@MockitoBean
	NseHttpClient nseHttpClient;

	/**
	 * Mocks BseHttpClient so the ApplicationReadyEvent warm-up does not make
	 * live HTTP calls to BSE during CI or offline builds.
	 */
	@MockitoBean
	BseHttpClient bseHttpClient;

	@Test
	void contextLoads() {
		// Verifies the full Spring application context starts successfully
		// with all modules (NSE, BSE, OpenAPI) wired correctly.
	}

}
