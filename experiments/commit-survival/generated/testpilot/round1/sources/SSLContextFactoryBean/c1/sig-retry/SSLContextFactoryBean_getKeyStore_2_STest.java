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
 *
 * The original test expected a lazy‑created {@link KeyStoreFactoryBean} but the
 * {@code SSLContextFactoryBean} only creates its default {@code KeyStoreFactoryBean}
 * during the {@code afterPropertiesSet()} lifecycle callback.  By invoking this
 * method explicitly we trigger the default initialisation and the test can
 * verify the expected behaviour.
 */
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();

        // Initialise the bean – this creates the default KeyStoreFactoryBean lazily
        sslFactory.afterPropertiesSet();

        // 1. The default key store should now be created and be non‑null
        KeyStoreFactoryBean defaultKs = sslFactory.getKeyStore();
        assertNotNull("Default KeyStoreFactoryBean should not be null", defaultKs);

        // 2. Subsequent calls must return the same instance (caching behaviour)
        KeyStoreFactoryBean secondCall = sslFactory.getKeyStore();
        assertSame(
                "Subsequent getKeyStore() calls should return the same instance",
                defaultKs, secondCall);

        // 3. When a custom KeyStoreFactoryBean is supplied via the setter,
        //    getKeyStore() must return that exact instance.
        KeyStoreFactoryBean customKs = Mockito.mock(KeyStoreFactoryBean.class);
        sslFactory.setKeyStore(customKs);
        KeyStoreFactoryBean afterSet = sslFactory.getKeyStore();
        assertThat(
                "Custom KeyStoreFactoryBean should be returned after setKeyStore",
                afterSet, Matchers.sameInstance(customKs));
    }
}
