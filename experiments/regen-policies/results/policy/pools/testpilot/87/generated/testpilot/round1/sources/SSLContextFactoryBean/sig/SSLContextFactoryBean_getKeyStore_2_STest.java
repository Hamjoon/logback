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

        // The first call should lazily create a non‑null KeyStoreFactoryBean
        assertNotNull("getKeyStore() should not return null on first call", factory.getKeyStore());

        // Subsequent calls must return the same instance (no new objects created)
        KeyStoreFactoryBean firstInstance = factory.getKeyStore();
        KeyStoreFactoryBean secondInstance = factory.getKeyStore();
        assertSame("Subsequent getKeyStore() calls should return the same instance",
                firstInstance, secondInstance);

        // If a custom KeyStoreFactoryBean is supplied via the setter,
        // the getter must return that exact instance.
        KeyStoreFactoryBean custom = new KeyStoreFactoryBean();
        factory.setKeyStore(custom);
        assertSame("After setting a custom KeyStoreFactoryBean, getKeyStore() should return it",
                custom, factory.getKeyStore());
    }
}
