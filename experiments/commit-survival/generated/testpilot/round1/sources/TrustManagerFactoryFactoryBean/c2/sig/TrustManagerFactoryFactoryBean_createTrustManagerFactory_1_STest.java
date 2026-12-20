package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_STest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // -------------------------------------------------
        // 1. Default algorithm, no provider
        // -------------------------------------------------
        bean.setAlgorithm(null);
        bean.setProvider(null);
        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();
        assertNotNull("TrustManagerFactory should not be null", tmfDefault);
        assertEquals("Algorithm should be the default one",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmfDefault.getAlgorithm());

        // -------------------------------------------------
        // 2. Custom algorithm, no provider
        // -------------------------------------------------
        bean.setAlgorithm("PKIX");
        bean.setProvider(null);
        TrustManagerFactory tmfCustomAlg = bean.createTrustManagerFactory();
        assertNotNull("TrustManagerFactory with custom algorithm should not be null", tmfCustomAlg);
        assertEquals("Algorithm should be the one that was set", "PKIX", tmfCustomAlg.getAlgorithm());

        // -------------------------------------------------
        // 3. Custom provider (use the provider of the default instance)
        // -------------------------------------------------
        String defaultProviderName = TrustManagerFactory
                .getInstance(TrustManagerFactory.getDefaultAlgorithm())
                .getProvider()
                .getName();

        bean.setAlgorithm(null); // let it fall back to default algorithm
        bean.setProvider(defaultProviderName);
        TrustManagerFactory tmfCustomProv = bean.createTrustManagerFactory();
        assertNotNull("TrustManagerFactory with custom provider should not be null", tmfCustomProv);
        assertEquals("Provider name should match the one that was set",
                defaultProviderName,
                tmfCustomProv.getProvider().getName());
    }
}
