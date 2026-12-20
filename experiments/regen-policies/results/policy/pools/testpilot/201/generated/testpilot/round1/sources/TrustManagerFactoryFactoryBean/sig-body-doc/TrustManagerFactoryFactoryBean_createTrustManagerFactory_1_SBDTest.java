package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // 1) Without a provider – the factory should be created using only the
        //    algorithm.
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use a standard algorithm that is guaranteed to exist on the JDK.
        bean.setAlgorithm("PKIX");
        bean.setProvider(null); // explicit null to be clear

        TrustManagerFactory tmfNoProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is not set", tmfNoProvider);
        assertEquals("Algorithm should match the one set on the bean", "PKIX", tmfNoProvider.getAlgorithm());
        // When no provider is set, the provider name may be the default provider.
        // We only assert that a provider is present.
        assertNotNull("Provider should be non‑null even when not explicitly set", tmfNoProvider.getProvider());

        // --------------------------------------------------------------------
        // 2) With a provider – the factory should be created using both the
        //    algorithm and the provider.
        // --------------------------------------------------------------------
        // Choose a provider that is guaranteed to be present on the reference JDK.
        // "SUN" is a typical default provider; if it is not present the test will
        // fail, which is acceptable because the environment does not meet the
        // assumptions of the test.
        bean.setProvider("SUN");

        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertEquals("Algorithm should still match the one set on the bean", "PKIX", tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean", "SUN", tmfWithProvider.getProvider().getName());
    }
}
