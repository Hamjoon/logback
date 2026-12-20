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
        // -----------------------------------------------------------------
        // 1) No provider configured – the default provider should be used.
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");               // a standard algorithm that is always present with the default provider
        bean.setProvider(null);                  // explicitly clear any provider

        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when no provider is set", tmfDefault);
        assertEquals("Algorithm should be the one we set", "PKIX", tmfDefault.getAlgorithm());
        // The provider is platform‑dependent; we only assert that it is non‑null.
        assertNotNull("Provider should be non‑null when using the default provider", tmfDefault.getProvider());

        // -----------------------------------------------------------------
        // 2) Specific provider configured – the returned factory must come
        //    from that provider.
        // -----------------------------------------------------------------
        // The SUN provider does not support the PKIX algorithm for TrustManagerFactory,
        // but it does support the SunX509 algorithm, which is guaranteed to be present.
        bean.setAlgorithm("SunX509");
        bean.setProvider("SUN");

        TrustManagerFactory tmfSun = bean.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when a provider is set", tmfSun);
        assertEquals("Algorithm should match the one we set for the SUN provider", "SunX509", tmfSun.getAlgorithm());
        assertEquals("Provider name should match the one we configured", "SUN", tmfSun.getProvider().getName());
    }
}
