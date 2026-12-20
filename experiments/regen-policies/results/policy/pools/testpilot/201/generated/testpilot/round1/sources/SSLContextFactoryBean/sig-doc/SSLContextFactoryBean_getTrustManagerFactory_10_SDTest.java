package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no TrustManagerFactoryFactoryBean has been set, a non‑null default
        // instance must be returned.
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);

        // 2. When a custom TrustManagerFactoryFactoryBean is supplied, the same instance
        // must be returned by the getter.
        @SuppressWarnings("unchecked")
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean customFactory =
                Mockito.mock(SSLContextFactoryBean.TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(customFactory);
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();

        assertSame("Getter should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, retrievedFactory);

        // 3. The custom instance must be different from the default one obtained earlier.
        assertNotSame("Custom factory should be different from the default factory",
                defaultFactory, retrievedFactory);
    }
}
