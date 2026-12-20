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
    public void testCreateTrustManagerFactory() throws NoSuchProviderException, NoSuchAlgorithmException {
        // Arrange: create the bean with default configuration
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act: invoke the method under test
        TrustManagerFactory tmf = bean.createTrustManagerFactory();

        // Assert: a non‑null factory is returned and it uses the platform default algorithm
        assertNotNull("The TrustManagerFactory should not be null", tmf);
        String expectedAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("The TrustManagerFactory should use the default algorithm",
                     expectedAlgorithm, tmf.getAlgorithm());
    }
}
