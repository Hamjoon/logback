package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create a fresh bean – no trust manager factory has been configured yet.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. Default behaviour: a new TrustManagerFactoryFactoryBean should be returned.
        TrustManagerFactoryFactoryBean defaultFactory1 = bean.getTrustManagerFactory();
        assertNotNull("Default factory must not be null", defaultFactory1);

        // A second call should yield a *different* instance (the method creates a new one each time).
        TrustManagerFactoryFactoryBean defaultFactory2 = bean.getTrustManagerFactory();
        assertNotSame("Two default factories should be distinct instances", defaultFactory1, defaultFactory2);

        // 2. Custom behaviour: when a factory is set, the same instance must be returned.
        TrustManagerFactoryFactoryBean customFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(customFactory);

        TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();
        assertSame("The retrieved factory must be the one that was set", customFactory, retrievedFactory);
    }
}
