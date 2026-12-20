package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test.
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // 1. When no TrustManagerFactoryFactoryBean has been set, a default instance must be returned.
        TrustManagerFactoryFactoryBean defaultFactory = sslBean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);
        assertTrue("Default instance should be of type TrustManagerFactoryFactoryBean",
                defaultFactory instanceof TrustManagerFactoryFactoryBean);

        // 2. When a custom TrustManagerFactoryFactoryBean is supplied, the same instance must be returned.
        TrustManagerFactoryFactoryBean customFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);
        sslBean.setTrustManagerFactory(customFactory);
        TrustManagerFactoryFactoryBean retrievedFactory = sslBean.getTrustManagerFactory();
        assertSame("The bean should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, retrievedFactory);
    }
}
