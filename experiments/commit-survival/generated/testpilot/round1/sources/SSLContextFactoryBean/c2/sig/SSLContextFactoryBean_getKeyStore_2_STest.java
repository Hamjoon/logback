package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no KeyStoreFactoryBean has been set, getKeyStore() should create a non‑null instance
        KeyStoreFactoryBean defaultKs = bean.getKeyStore();
        assertNotNull("Default KeyStoreFactoryBean should not be null", defaultKs);

        // The default instance should be cached – a second call must return the same object
        assertSame("Subsequent calls should return the same KeyStoreFactoryBean instance",
                defaultKs, bean.getKeyStore());

        // 2. When a custom KeyStoreFactoryBean is supplied, getKeyStore() must return that exact instance
        KeyStoreFactoryBean customKs = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setKeyStore(customKs);
        assertSame("Custom KeyStoreFactoryBean should be returned after being set",
                customKs, bean.getKeyStore());
    }
}
