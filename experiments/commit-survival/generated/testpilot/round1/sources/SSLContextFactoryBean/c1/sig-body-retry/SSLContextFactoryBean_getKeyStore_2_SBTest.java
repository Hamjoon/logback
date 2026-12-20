package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the lazy‑initialisation and caching behaviour of {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    @Test
    public void testGetKeyStore_isLazyAndCached() {
        // Create a fresh bean instance.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // First call – triggers the lazy creation (or returns null if no keystore is configured).
        KeyStoreFactoryBean firstCall = bean.getKeyStore();

        // Second call – must return the same instance that was created on the first call.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();

        assertSame(
                "Subsequent calls must return the same cached KeyStoreFactoryBean",
                firstCall,
                secondCall
        );
    }
}
