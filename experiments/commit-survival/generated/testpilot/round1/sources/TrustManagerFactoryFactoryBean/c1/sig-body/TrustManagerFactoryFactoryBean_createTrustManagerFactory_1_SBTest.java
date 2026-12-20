package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 * The test verifies that the method correctly creates a {@link TrustManagerFactory}
 * using the configured algorithm and (optionally) provider.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBTest {

    /**
     * Sets a private field on the given object via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testCreateTrustManagerFactory() throws Exception {
        // --------------------------------------------------------------------
        // 1) No provider configured – the default provider should be used.
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // configure the algorithm (PKIX is a standard algorithm present on all JDKs)
        setField(bean, "algorithm", "PKIX");
        // explicitly set provider to null
        setField(bean, "provider", null);

        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is null", tmfDefault);
        assertEquals("Algorithm should be the one we set", "PKIX", tmfDefault.getAlgorithm());
        // The provider name is JDK‑dependent; we only assert that a provider is present.
        assertNotNull("A provider must be associated with the TrustManagerFactory", tmfDefault.getProvider());

        // --------------------------------------------------------------------
        // 2) A specific provider is configured – the returned factory must use it.
        // --------------------------------------------------------------------
        // Most JDKs ship a provider named "SUN". Use it if available; otherwise the test
        // will be skipped rather than fail.
        String providerName = "SUN";
        try {
            // Verify that the provider actually exists on the current runtime.
            TrustManagerFactory.getInstance("PKIX", providerName);
        } catch (Exception e) {
            // Provider not available – skip the provider‑specific part of the test.
            return;
        }

        setField(bean, "provider", providerName);
        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when a provider is set", tmfWithProvider);
        assertEquals("Algorithm should still be the one we set", "PKIX", tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one we configured", providerName,
                tmfWithProvider.getProvider().getName());
    }
}
