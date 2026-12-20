package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Arrange: create an SSLContextFactoryBean with default configuration
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // Act: obtain the KeyManagerFactoryFactoryBean
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmfBean = sslBean.getKeyManagerFactory();

        // Assert: the factory bean is not null
        assertNotNull("KeyManagerFactoryFactoryBean should not be null", kmfBean);

        // The factory bean should produce a non‑null KeyManagerFactory instance
        KeyManagerFactory kmf = kmfBean.getObject();
        assertNotNull("KeyManagerFactory instance should not be null", kmf);

        // The algorithm used should be the default algorithm
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("KeyManagerFactory algorithm should be the default", defaultAlg, kmf.getAlgorithm());
    }
}
