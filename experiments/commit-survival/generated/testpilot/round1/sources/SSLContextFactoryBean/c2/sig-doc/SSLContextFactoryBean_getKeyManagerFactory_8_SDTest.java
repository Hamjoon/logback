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
        SSLContextFactoryBean sslFactoryBean = new SSLContextFactoryBean();

        // 1. When no explicit KeyManagerFactoryFactoryBean has been set,
        //    the method should return a non‑null default instance.
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null",
                sslFactoryBean.getKeyManagerFactory());

        // 2. Set a custom (mocked) KeyManagerFactoryFactoryBean and verify that
        //    the same instance is returned.
        KeyManagerFactoryFactoryBean mockKmf = Mockito.mock(KeyManagerFactoryFactoryBean.class);
        sslFactoryBean.setKeyManagerFactory(mockKmf);
        assertSame("The bean should return the explicitly set KeyManagerFactoryFactoryBean",
                mockKmf, sslFactoryBean.getKeyManagerFactory());
    }
}
