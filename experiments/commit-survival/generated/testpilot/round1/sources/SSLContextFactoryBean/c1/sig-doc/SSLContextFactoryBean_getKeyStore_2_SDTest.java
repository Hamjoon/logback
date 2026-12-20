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
        // Create the bean under test.
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();

        // By default no KeyStoreFactoryBean is configured, so the getter should return null.
        assertNull("Expected getKeyStore() to return null when no key store is set", sslFactory.getKeyStore());

        // Create a mock KeyStoreFactoryBean and inject it.
        KeyStoreFactoryBean mockKeyStoreFactory = Mockito.mock(KeyStoreFactoryBean.class);
        sslFactory.setKeyStore(mockKeyStoreFactory);

        // The getter should now return the same instance that was set.
        assertSame("Expected getKeyStore() to return the instance that was set via setKeyStore()", 
                   mockKeyStoreFactory, sslFactory.getKeyStore());
    }
}
