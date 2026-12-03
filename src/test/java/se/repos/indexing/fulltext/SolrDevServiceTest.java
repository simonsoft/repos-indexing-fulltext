/**
 * Copyright (C) 2004-2012 Repos Mjukvara AB
 */
package se.repos.indexing.fulltext;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import io.quarkus.test.common.DevServicesContext;

/** Both suites clear the entire repositem core after each test. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class SolrDevServiceTest {

	private static final String REPOSITEM_URL = "quarkus.solr.clients.repositem.url";

	private DevServicesContext devServices;

	@BeforeAll
	void requireManagedRepositemCore() {
		String devServiceUrl = devServices.devServicesProperties().get(REPOSITEM_URL);
		assertTrue(devServiceUrl != null && !devServiceUrl.isBlank(),
				"These tests require a Dev Services-owned repositem core");

		String configuredUrl = ConfigProvider.getConfig().getValue(REPOSITEM_URL, String.class);
		assertTrue(devServiceUrl.equals(configuredUrl), "Configured repositem URL differs from the Dev Service");
	}
}
