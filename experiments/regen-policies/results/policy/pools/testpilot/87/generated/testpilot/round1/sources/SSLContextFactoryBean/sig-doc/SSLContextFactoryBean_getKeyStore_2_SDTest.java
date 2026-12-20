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

        // By default no key store should be configured
        assertNull("KeyStore should be null when not set", bean.getKeyStore());

        // Prepare a mock KeyStoreFactoryBean
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Set the mock key store on the bean
        bean.setKeyStore(mockKeyStore);

        // Verify that getKeyStore returns the same instance that was set
        assertSame("getKeyStore should return the instance that was set via setKeyStore",
                mockKeyStore, bean.getKeyStore());
    }
}
