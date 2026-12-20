package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 * The test covers both the case where a provider is supplied and the case where
 * the provider is {@code null}. It verifies that the returned {@link TrustManagerFactory}
 * is created with the expected algorithm and (when applicable) the expected provider.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // 1) Provider is null – the default provider should be used.
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean beanNoProvider = new TrustManagerFactoryFactoryBean();
        // Use a widely‑available algorithm; "PKIX" is guaranteed to exist on
        // any Java 8+ runtime (via the SunJSSE provider).
        beanNoProvider.setAlgorithm("PKIX");
        beanNoProvider.setProvider(null);

        TrustManagerFactory tmfNoProvider = beanNoProvider.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is null", tmfNoProvider);
        assertEquals("Algorithm should match the one set on the bean", "PKIX", tmfNoProvider.getAlgorithm());
        // When provider is null the factory uses the default provider; we only
        // assert that a provider is present (it may differ between JDKs).
        assertNotNull("Provider should be non‑null for the default case", tmfNoProvider.getProvider());

        // --------------------------------------------------------------------
        // 2) Provider is explicitly set – the factory must be created with that provider.
        // --------------------------------------------------------------------
        // The "SunJSSE" provider is the one that supplies the "PKIX" algorithm for
        // TrustManagerFactory on the reference JDK. If it is not present we fall back
        // to the default‑provider test (the bean should still work without throwing).
        Provider jsseProvider = Security.getProvider("SunJSSE");
        if (jsseProvider != null) {
            TrustManagerFactoryFactoryBean beanWithProvider = new TrustManagerFactoryFactoryBean();
            beanWithProvider.setAlgorithm("PKIX");
            beanWithProvider.setProvider("SunJSSE");

            TrustManagerFactory tmfWithProvider = beanWithProvider.createTrustManagerFactory();

            assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
            assertEquals("Algorithm should match the one set on the bean", "PKIX", tmfWithProvider.getAlgorithm());
            assertThat("Provider name should be the one we set",
                    tmfWithProvider.getProvider().getName(), Matchers.is("SunJSSE"));
        } else {
            // If the "SunJSSE" provider is not available, verify that an unknown
            // provider name results in the expected exception.
            TrustManagerFactoryFactoryBean beanBadProvider = new TrustManagerFactoryFactoryBean();
            beanBadProvider.setAlgorithm("PKIX");
            beanBadProvider.setProvider("NON_EXISTENT_PROVIDER");

            try {
                beanBadProvider.createTrustManagerFactory();
                fail("Expected NoSuchProviderException for an unknown provider");
            } catch (NoSuchProviderException e) {
                // Expected path
                assertThat(e.getMessage(), Matchers.containsString("NON_EXISTENT_PROVIDER"));
            }
        }
    }
}
