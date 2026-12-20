package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_SDTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactoryFactoryBean has been set, a default instance must be returned
        KeyManagerFactoryFactoryBean defaultFactory = sslBean.getKeyManagerFactory();
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultFactory);
        assertTrue("Returned object should be a KeyManagerFactoryFactoryBean",
                defaultFactory instanceof KeyManagerFactoryFactoryBean);

        // 2. When a custom KeyManagerFactoryFactoryBean is supplied, the same instance must be returned
        @SuppressWarnings("unchecked")
        KeyManagerFactoryFactoryBean customFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);
        sslBean.setKeyManagerFactory(customFactory);

        KeyManagerFactoryFactoryBean retrievedFactory = sslBean.getKeyManagerFactory();
        assertSame("Custom KeyManagerFactoryFactoryBean should be returned after being set",
                customFactory, retrievedFactory);
    }
}
