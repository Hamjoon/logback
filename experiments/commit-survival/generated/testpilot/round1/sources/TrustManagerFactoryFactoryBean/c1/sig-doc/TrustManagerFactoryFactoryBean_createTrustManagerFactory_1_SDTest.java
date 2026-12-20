package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests the {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()} method.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange: create the bean and configure it with a known algorithm.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // Use the default algorithm if none is set; explicitly set a common one for clarity.
        String algorithm = "SunX509";
        bean.setAlgorithm(algorithm);

        // Act: invoke the method under test.
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        // Assert: the returned factory should be non‑null and configured with the requested algorithm.
        assertNotNull("TrustManagerFactory should not be null", tmf);
        assertEquals("TrustManagerFactory algorithm should match the configured value",
                algorithm, tmf.getAlgorithm());

        // Additionally verify that the provider is the default one (i.e., not explicitly set).
        // The default provider name varies across JREs, but it must be non‑null.
        assertNotNull("Provider name should not be null", tmf.getProvider().getName());
    }
}
