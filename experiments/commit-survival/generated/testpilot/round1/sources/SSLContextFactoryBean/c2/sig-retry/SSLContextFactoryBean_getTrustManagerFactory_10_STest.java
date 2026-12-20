package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getTrustManagerFactory_10_STest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // Arrange: create the bean (no additional configuration is required for this test)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: obtain the TrustManagerFactory directly from the bean
        TrustManagerFactory tmFactory = bean.getTrustManagerFactory();

        // Assert: the returned object must be non‑null and use the default algorithm
        assertNotNull("getTrustManagerFactory() should not return null", tmFactory);
        assertEquals("TrustManagerFactory algorithm should be the default algorithm",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmFactory.getAlgorithm());
    }
}
