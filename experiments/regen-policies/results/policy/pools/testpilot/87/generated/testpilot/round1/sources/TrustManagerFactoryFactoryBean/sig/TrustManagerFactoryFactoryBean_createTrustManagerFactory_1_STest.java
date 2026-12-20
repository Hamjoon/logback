package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 * The test verifies that the factory is created with the default algorithm
 * when no algorithm is configured and with a custom algorithm when it is set.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_STest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // 1. Verify default behaviour (no algorithm set)
        TrustManagerFactoryFactoryBean defaultBean = new TrustManagerFactoryFactoryBean();
        TrustManagerFactory defaultFactory = defaultBean.createTrustManagerFactory();
        assertNotNull("Factory should not be null when created with defaults", defaultFactory);
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Factory should use the default algorithm when none is configured",
                defaultAlg, defaultFactory.getAlgorithm());

        // 2. Verify custom algorithm handling
        // Most JDKs provide the "PKIX" algorithm for TrustManagerFactory.
        TrustManagerFactoryFactoryBean customBean = new TrustManagerFactoryFactoryBean();
        // Assume the bean follows the JavaBean convention for setting the algorithm.
        // If the actual setter name differs, adjust accordingly.
        try {
            customBean.getClass()
                      .getMethod("setAlgorithm", String.class)
                      .invoke(customBean, "PKIX");
        } catch (ReflectiveOperationException e) {
            fail("Unable to set algorithm via reflection: " + e);
        }

        TrustManagerFactory customFactory = customBean.createTrustManagerFactory();
        assertNotNull("Factory should not be null when created with a custom algorithm", customFactory);
        assertEquals("Factory should use the custom algorithm that was set",
                "PKIX", customFactory.getAlgorithm());
    }
}
