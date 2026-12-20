package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() {
        // Create the factory bean under test
        SSLContextFactoryBean factory = new SSLContextFactoryBean();

        // By default the keyStore property is not initialised, so the getter must return null
        assertNull("getKeyStore() should return null before a KeyStoreFactoryBean is set",
                factory.getKeyStore());

        // Supply a custom KeyStoreFactoryBean via the setter
        KeyStoreFactoryBean custom = new KeyStoreFactoryBean();
        factory.setKeyStore(custom);

        // The getter must now return exactly the instance we supplied
        assertSame("After setting a custom KeyStoreFactoryBean, getKeyStore() should return it",
                custom, factory.getKeyStore());

        // Subsequent calls must keep returning the same instance (no new objects created)
        KeyStoreFactoryBean firstInstance = factory.getKeyStore();
        KeyStoreFactoryBean secondInstance = factory.getKeyStore();
        assertSame("Subsequent getKeyStore() calls should return the same instance",
                firstInstance, secondInstance);
    }
}
