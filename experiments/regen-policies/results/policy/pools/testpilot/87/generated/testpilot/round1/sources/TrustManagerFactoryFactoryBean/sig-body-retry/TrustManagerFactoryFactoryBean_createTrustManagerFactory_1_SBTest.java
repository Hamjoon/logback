package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.Provider;
import java.security.Security;

import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 * The test covers both the default‑provider path (provider == null) and the
 * explicit‑provider path (provider != null).
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBTest {

    @Test
    public void testCreateTrustManagerFactory() throws Exception {
        // Use the default algorithm for TrustManagerFactory – this is guaranteed
        // to be present on any JDK (usually "PKIX").
        final String algorithm = TrustManagerFactory.getDefaultAlgorithm();

        // -----------------------------------------------------------------
        // 1) Provider not set (null) – the factory should be obtained using
        //    TrustManagerFactory.getInstance(algorithm) only.
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(algorithm);   // set the algorithm
        bean.setProvider(null);         // explicitly clear any provider

        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is null", tmfDefault);
        assertEquals("Algorithm should match the one set on the bean", algorithm, tmfDefault.getAlgorithm());
        // When provider is null the underlying provider is the default one chosen by the JDK.
        // We only assert that a provider is present (it cannot be null).
        assertNotNull("Provider should be non‑null for the default path", tmfDefault.getProvider());

        // -----------------------------------------------------------------
        // 2) Provider set – the factory should be obtained using
        //    TrustManagerFactory.getInstance(algorithm, providerName).
        // -----------------------------------------------------------------
        // Choose a provider that is almost always present on the reference JDK.
        final String providerName = "SUN";
        Provider jdkProvider = Security.getProvider(providerName);
        if (jdkProvider == null) {
            // If the expected provider is not available on the runtime, skip this part
            // but still consider the test successful because the default path was verified.
            return;
        }

        // Verify that the chosen provider actually supports the algorithm.
        // If it does not, fall back to the first provider that does.
        String effectiveProviderName = providerName;
        try {
            TrustManagerFactory.getInstance(algorithm, providerName);
        } catch (Exception e) {
            // Find any provider that supports the algorithm.
            for (Provider p : Security.getProviders()) {
                try {
                    TrustManagerFactory.getInstance(algorithm, p.getName());
                    effectiveProviderName = p.getName();
                    break;
                } catch (Exception ignored) {
                    // continue searching
                }
            }
        }

        bean.setProvider(effectiveProviderName); // set an explicit provider

        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertEquals("Algorithm should still match the one set on the bean", algorithm, tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean",
                effectiveProviderName, tmfWithProvider.getProvider().getName());
    }
}
