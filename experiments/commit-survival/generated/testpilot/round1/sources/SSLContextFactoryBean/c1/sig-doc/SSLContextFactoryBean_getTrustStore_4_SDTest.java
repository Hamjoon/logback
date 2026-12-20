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
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default no trust store should be configured
        assertNull("Trust store should be null before configuration", bean.getTrustStore());

        // Prepare a mock trust store
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Configure the bean with the mock trust store
        bean.setTrustStore(mockTrustStore);

        // Verify that the getter returns exactly the instance we set
        assertSame("Getter should return the configured trust store", mockTrustStore, bean.getTrustStore());
    }
}
