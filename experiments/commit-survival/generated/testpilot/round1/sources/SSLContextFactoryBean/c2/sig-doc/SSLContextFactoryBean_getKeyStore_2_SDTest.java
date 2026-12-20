package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SDTest {

    @Test
    public void testGetKeyStore() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. By default no KeyStoreFactoryBean is configured → should be null
        assertNull("Expected getKeyStore() to return null when no key store is set", bean.getKeyStore());

        // 2. Set a mock KeyStoreFactoryBean and verify that the same instance is returned
        KeyStoreFactoryBean mockKeyStoreFactory = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setKeyStore(mockKeyStoreFactory);

        assertSame("Expected getKeyStore() to return the instance that was set via setKeyStore",
                mockKeyStoreFactory, bean.getKeyStore());
    }
}
