package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 */
public class SSLContextFactoryBean_getTrustStore_4_SDTest {

    @Test
    public void testGetTrustStore() {
        // Create the bean under test
        SSLContextFactoryBean sslFactoryBean = new SSLContextFactoryBean();

        // 1. By default no trust store should be configured
        assertNull("Trust store should be null before any configuration", sslFactoryBean.getTrustStore());

        // 2. Set a mock trust store and verify that the getter returns the same instance
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);
        sslFactoryBean.setTrustStore(mockTrustStore);
        assertSame("Getter should return the trust store that was set", mockTrustStore, sslFactoryBean.getTrustStore());
    }
}
