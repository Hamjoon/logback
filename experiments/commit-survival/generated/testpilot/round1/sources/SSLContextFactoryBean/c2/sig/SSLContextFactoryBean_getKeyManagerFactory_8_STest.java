package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Arrange: create an SSLContextFactoryBean and configure a minimal keystore
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // Mock a ContextAware just to satisfy the bean (no logging needed for the test)
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        sslBean.setContext(mockContext);

        // Create an empty in‑memory keystore
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise empty keystore

        // Configure the bean with the keystore and a password (password may be null for an empty keystore)
        sslBean.setKeyStore(ks);
        sslBean.setKeyStorePassword("changeit".toCharArray());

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
