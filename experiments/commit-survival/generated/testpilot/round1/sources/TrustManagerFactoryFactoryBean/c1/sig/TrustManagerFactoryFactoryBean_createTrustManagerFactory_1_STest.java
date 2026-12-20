package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;
import java.security.Provider;
import java.security.Security;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_STest {

    @Test
    public void testCreateTrustManagerFactory() throws Exception {
        // 1. No algorithm set – should fall back to the JDK default algorithm.
        TrustManagerFactoryFactoryBean beanDefault = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory defaultFactory = beanDefault.createTrustManagerFactory();
        assertNotNull("Factory should not be null when using default algorithm", defaultFactory);
        assertEquals("Algorithm should be the JDK default",
                TrustManagerFactory.getDefaultAlgorithm(),
                defaultFactory.getAlgorithm());

        // 2. Custom algorithm (PKIX) – provider left as null (default provider).
        TrustManagerFactoryFactoryBean beanAlg = new TrustManagerFactoryFactoryBean();
        beanAlg.setAlgorithm("PKIX");
        TrustManagerFactory algFactory = beanAlg.createTrustManagerFactory();
        assertNotNull("Factory should not be null when a custom algorithm is set", algFactory);
        assertEquals("Algorithm should match the one set on the bean", "PKIX", algFactory.getAlgorithm());

        // 3. Custom provider – use the first provider available on the platform.
        Provider[] providers = Security.getProviders();
        if (providers.length > 0) {
            String providerName = providers[0].getName();

            TrustManagerFactoryFactoryBean beanProv = new TrustManagerFactoryFactoryBean();
            beanProv.setAlgorithm("PKIX");
            beanProv.setProvider(providerName);
            TrustManagerFactory provFactory = beanProv.createTrustManagerFactory();

            assertNotNull("Factory should not be null when a custom provider is set", provFactory);
            assertEquals("Provider name should match the one set on the bean",
                    providerName,
                    provFactory.getProvider().getName());
        }
    }
}
