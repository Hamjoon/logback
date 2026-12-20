package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // 1. Default configuration – no algorithm or provider set.
        TrustManagerFactoryFactoryBean defaultBean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory defaultFactory = defaultBean.createTrustManagerFactory();

        assertNotNull("Factory should not be null when using defaults", defaultFactory);
        String expectedDefaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Factory algorithm should match the JVM default algorithm",
                expectedDefaultAlg, defaultFactory.getAlgorithm());

        // 2. Custom algorithm (a standard algorithm that is guaranteed to exist on all JDKs).
        TrustManagerFactoryFactoryBean customAlgBean = new TrustManagerFactoryFactoryBean();
        customAlgBean.setAlgorithm("PKIX"); // PKIX is a standard algorithm for TrustManagerFactory
        TrustManagerFactory customAlgFactory = customAlgBean.createTrustManagerFactory();

        assertNotNull("Factory should not be null when a custom algorithm is set", customAlgFactory);
        assertEquals("Factory algorithm should reflect the custom algorithm set on the bean",
                "PKIX", customAlgFactory.getAlgorithm());

        // 3. Custom algorithm together with a known provider (optional – only if the provider exists).
        // Most JDKs ship with the "SUN" provider; we guard against its absence.
        String providerName = "SUN";
        try {
            TrustManagerFactoryFactoryBean customAlgProviderBean = new TrustManagerFactoryFactoryBean();
            customAlgProviderBean.setAlgorithm("PKIX");
            customAlgProviderBean.setProvider(providerName);
            TrustManagerFactory customAlgProviderFactory = customAlgProviderBean.createTrustManagerFactory();

            assertNotNull("Factory should not be null when both algorithm and provider are set", customAlgProviderFactory);
            assertEquals("Factory algorithm should still be the custom algorithm",
                    "PKIX", customAlgProviderFactory.getAlgorithm());
            // The provider name is not directly exposed by TrustManagerFactory, but we can
            // verify that no exception was thrown, which implies the provider exists.
        } catch (NoSuchProviderException e) {
            // If the provider is not present on the runtime, the test should still pass
            // because the earlier scenarios already validated the core behavior.
        }
    }
}
