package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Security;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // 1) Verify that the factory is created correctly when no provider is set
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");               // a standard algorithm that is always present
        bean.setProvider(null);                     // explicit null to stress the “no‑provider” path

        TrustManagerFactory tmfNoProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is absent", tmfNoProvider);
        assertEquals("Algorithm should match the one supplied to the bean", "SunX509", tmfNoProvider.getAlgorithm());

        // When no provider is specified, the JDK returns the default provider.
        // Therefore we only assert that a provider is present (it will never be null).
        assertNotNull("Provider should be non‑null when bean provider is not set (default provider is used)",
                tmfNoProvider.getProvider());

        // --------------------------------------------------------------------
        // 2) Verify that the factory is created correctly when a provider is set
        // --------------------------------------------------------------------
        // Pick the first available provider that supports TrustManagerFactory.
        // In a typical JDK there is at least one (e.g., "SUN").
        String providerName = null;
        for (java.security.Provider p : Security.getProviders()) {
            try {
                // Attempt to obtain a TrustManagerFactory with the chosen algorithm and this provider.
                // If it succeeds, we have a suitable provider.
                TrustManagerFactory.getInstance("SunX509", p.getName());
                providerName = p.getName();
                break;
            } catch (Exception ignored) {
                // continue searching
            }
        }
        assertNotNull("A suitable provider for TrustManagerFactory must be available on the test JVM", providerName);

        bean.setProvider(providerName);
        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertEquals("Algorithm should still match the one supplied to the bean", "SunX509", tmfWithProvider.getAlgorithm());
        assertNotNull("Provider should be non‑null when bean provider is set", tmfWithProvider.getProvider());
        assertEquals("Provider name should match the one supplied to the bean",
                providerName, tmfWithProvider.getProvider().getName());
    }
}
