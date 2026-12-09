/**
 * Copyright (C) 2004-2012 Repos Mjukvara AB
 */
package se.repos.indexing.fulltext;

import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import io.quarkus.test.common.DevServicesContext;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Both suites clear the entire repositem core after each test. */
abstract class SolrDevServiceTest {

	private static final String REPOSITEM_URL = "quarkus.solr.clients.repositem.url";

	private DevServicesContext devServices;

	@Inject
	@Named("repositem")
	Instance<SolrClient> repositemClient;

	SolrClient repositem;

	@BeforeEach
	void requireManagedRepositemCore() {
		repositem = null;
		String devServiceUrl = devServices.devServicesProperties().get(REPOSITEM_URL);
		assertTrue("These tests require a Dev Services-owned repositem core",
				devServiceUrl != null && !devServiceUrl.isBlank());
		String configuredUrl = ConfigProvider.getConfig().getValue(REPOSITEM_URL, String.class);
		assertTrue("Configured repositem URL differs from the Dev Service", devServiceUrl.equals(configuredUrl));

		// The extension pings the core when it creates the client.
		repositem = repositemClient.get();
	}

	@AfterEach
	void clearRepositemCore() throws SolrServerException, IOException {
		// JUnit also runs teardown when the ownership check in setup fails.
		if (repositem != null) {
			repositem.deleteByQuery("*:*");
			repositem.commit();
		}
	}
}
