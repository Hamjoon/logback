package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use a well‑known algorithm that is guaranteed to be present on the JDK
        final String algorithm = "PKIX";

        // -----------------------------------------------------------------
        // 1) No provider set – the factory should be created using the default provider
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm(algorithm);
        // provider is left null

        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is not set", tmfDefault);
        assertEquals("Algorithm should match the one set on the bean", algorithm, tmfDefault.getAlgorithm());

        // -----------------------------------------------------------------
        // 2) Provider set – the factory should be created with the specified provider
        // -----------------------------------------------------------------
        // Obtain a provider name that actually supports the chosen algorithm.
        // This is safe because we just created a TrustManagerFactory with the same algorithm.
        String providerName = TrustManagerFactory.getInstance(algorithm).getProvider().getName();

        bean.setProvider(providerName);
        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertEquals("Algorithm should still match the one set on the bean", algorithm, tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean", providerName,
                tmfWithProvider.getProvider().getName());
    }
}
