package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean.KeyManagerFactoryFactoryBean;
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
        SSLContextFactoryBean sslFactoryBean = new SSLContextFactoryBean();

        // 1. When no explicit KeyManagerFactoryFactoryBean has been set,
        //    getKeyManagerFactory() must return a non‑null default instance.
        KeyManagerFactoryFactoryBean defaultKmf = sslFactoryBean.getKeyManagerFactory();
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultKmf);
        // The default instance should be of the expected inner type.
        assertTrue("Default instance must be of type KeyManagerFactoryFactoryBean",
                defaultKmf instanceof SSLContextFactoryBean.KeyManagerFactoryFactoryBean);

        // 2. When a custom KeyManagerFactoryFactoryBean is supplied,
        //    getKeyManagerFactory() must return the same instance.
        KeyManagerFactoryFactoryBean customKmf = Mockito.mock(KeyManagerFactoryFactoryBean.class);
        sslFactoryBean.setKeyManagerFactory(customKmf);

        KeyManagerFactoryFactoryBean retrievedKmf = sslFactoryBean.getKeyManagerFactory();
        assertSame("Custom KeyManagerFactoryFactoryBean should be returned after being set",
                customKmf, retrievedKmf);
    }
}
