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
        // Arrange: create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Assert: the default trustStore should be null
        assertNull("Default trustStore should be null", bean.getTrustStore());

        // Arrange: create a mock KeyStoreFactoryBean and set it
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setTrustStore(mockTrustStore);

        // Assert: getter should return the same instance that was set
        assertSame("Getter should return the previously set trustStore", mockTrustStore, bean.getTrustStore());
    }
}
