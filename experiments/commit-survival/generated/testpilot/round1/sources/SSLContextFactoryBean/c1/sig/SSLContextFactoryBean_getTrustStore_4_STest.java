package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 */
public class SSLContextFactoryBean_getTrustStore_4_STest {

    @Test
    public void testGetTrustStore() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the trustStore should be null
        assertNull("trustStore should be null before it is set", bean.getTrustStore());

        // Create a mock KeyStoreFactoryBean to act as the trust store
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Set the mock trust store on the bean
        bean.setTrustStore(mockTrustStore);

        // The getter should now return the same instance that was set
        assertSame("getTrustStore should return the instance that was set via setTrustStore",
                mockTrustStore, bean.getTrustStore());
    }
}
