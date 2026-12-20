package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.TrustManagerFactory;

/**
 * Fixed test – the original version always used the first security provider
 * (often "SUN") which does not implement the {@code PKIX} algorithm for
 * {@link TrustManagerFactory}.  The test now selects a provider that actually
 * supports the requested algorithm, making the test portable across JDKs.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // -----------------------------------------------------------------
        // Arrange – bean with only algorithm set (no provider)
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");

        // -----------------------------------------------------------------
        // Act – create factory without a provider (uses the default provider)
        // -----------------------------------------------------------------
        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        // -----------------------------------------------------------------
        // Assert – default provider is used and algorithm matches
        // -----------------------------------------------------------------
        assertNotNull("TrustManagerFactory should not be null", tmfDefault);
        assertEquals("Algorithm should be PKIX", "PKIX", tmfDefault.getAlgorithm());

        // -----------------------------------------------------------------
        // Arrange – find a concrete provider that supports the PKIX algorithm
        // -----------------------------------------------------------------
        Provider pkixProvider = null;
        for (Provider p : Security.getProviders()) {
            try {
                // If this call succeeds the provider supports PKIX
                TrustManagerFactory.getInstance("PKIX", p);
                pkixProvider = p;
                break;
            } catch (Exception ignored) {
                // continue searching
            }
        }
        assertNotNull("There must be at least one security provider that supports PKIX", pkixProvider);
        bean.setProvider(pkixProvider.getName());

        // -----------------------------------------------------------------
        // Act – create factory with the explicit provider
        // -----------------------------------------------------------------
        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        // -----------------------------------------------------------------
        // Assert – provider and algorithm are as expected
        // -----------------------------------------------------------------
        assertNotNull("TrustManagerFactory with provider should not be null", tmfWithProvider);
        assertEquals("Algorithm should still be PKIX", "PKIX", tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean",
                pkixProvider.getName(),
                tmfWithProvider.getProvider().getName());
    }
}
