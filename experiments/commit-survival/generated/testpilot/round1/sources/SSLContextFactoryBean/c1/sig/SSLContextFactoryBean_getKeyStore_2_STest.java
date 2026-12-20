package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() {
        // Create the bean under test
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();

        // 1. The default key store should be created lazily and be non‑null
        KeyStoreFactoryBean defaultKs = sslFactory.getKeyStore();
        assertNotNull("Default KeyStoreFactoryBean should not be null", defaultKs);

        // 2. Subsequent calls must return the same instance (caching behaviour)
        KeyStoreFactoryBean secondCall = sslFactory.getKeyStore();
        assertSame("Subsequent getKeyStore() calls should return the same instance",
                defaultKs, secondCall);

        // 3. When a custom KeyStoreFactoryBean is supplied via the setter,
        //    getKeyStore() must return that exact instance.
        KeyStoreFactoryBean customKs = Mockito.mock(KeyStoreFactoryBean.class);
        sslFactory.setKeyStore(customKs);
        KeyStoreFactoryBean afterSet = sslFactory.getKeyStore();
        assertThat("Custom KeyStoreFactoryBean should be returned after setKeyStore",
                afterSet, Matchers.sameInstance(customKs));
    }
}
