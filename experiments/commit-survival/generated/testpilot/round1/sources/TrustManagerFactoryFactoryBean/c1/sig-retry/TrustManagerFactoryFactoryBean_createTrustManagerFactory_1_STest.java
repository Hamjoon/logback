package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;
import java.security.Provider;
import java.security.Security;
import java.util.Objects;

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
        // Use the default algorithm if PKIX is not available on the default provider.
        String customAlg = "PKIX";
        try {
            // Verify that the default provider actually supports PKIX
            TrustManagerFactory.getInstance(customAlg);
        } catch (Exception e) {
            // Fallback to the JDK default algorithm if PKIX is not supported
            customAlg = TrustManagerFactory.getDefaultAlgorithm();
        }

        TrustManagerFactoryFactoryBean beanAlg = new TrustManagerFactoryFactoryBean();
        beanAlg.setAlgorithm(customAlg);
        TrustManagerFactory algFactory = beanAlg.createTrustManagerFactory();
        assertNotNull("Factory should not be null when a custom algorithm is set", algFactory);
        assertEquals("Algorithm should match the one set on the bean", customAlg, algFactory.getAlgorithm());

        // 3. Custom provider – use the first provider that actually offers a TrustManagerFactory service.
        Provider[] providers = Security.getProviders();
        if (providers.length > 0) {
            Provider chosenProvider = null;
            String providerAlgorithm = null;

            // Find a provider that supplies at least one TrustManagerFactory algorithm
            outer:
            for (Provider p : providers) {
                for (Provider.Service s : p.getServices()) {
                    if ("TrustManagerFactory".equals(s.getType())) {
                        chosenProvider = p;
                        providerAlgorithm = s.getAlgorithm();
                        break outer;
                    }
                }
            }

            // If none of the providers expose a TrustManagerFactory service, skip this part.
            if (chosenProvider != null && providerAlgorithm != null) {
                TrustManagerFactoryFactoryBean beanProv = new TrustManagerFactoryFactoryBean();
                beanProv.setAlgorithm(providerAlgorithm);
                beanProv.setProvider(chosenProvider.getName());

                TrustManagerFactory provFactory = beanProv.createTrustManagerFactory();

                assertNotNull("Factory should not be null when a custom provider is set", provFactory);
                assertEquals("Provider name should match the one set on the bean",
                        chosenProvider.getName(),
                        provFactory.getProvider().getName());
                assertEquals("Algorithm should match the one set on the bean",
                        providerAlgorithm,
                        provFactory.getAlgorithm());
            }
        }
    }
}
