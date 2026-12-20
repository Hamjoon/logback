package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.assertSame;
import java.lang.reflect.Field;

/**
 * Tests the lazy‑initialisation and caching behaviour of {@link SSLContextFactoryBean#getTrustStore()}.
 * The method should initialise the trust store on the first call and then return the cached
 * instance on subsequent calls.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStoreCaching() throws Exception {
        // Create a fresh bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Access the private 'trustStore' field via reflection so we can inspect and reset it
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);

        // Ensure the cache is cleared before the first call
        trustStoreField.set(bean, null);

        // First invocation – this should initialise the trust store (may be null if no system property is set)
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Capture whatever the bean stored internally after the first call
        Object cachedAfterFirstCall = trustStoreField.get(bean);

        // Second invocation – should return the same instance without re‑initialising
        KeyStoreFactoryBean secondResult = bean.getTrustStore();

        // The returned objects from both calls must be the same (including the case where they are null)
        assertSame("First and second calls should return the identical instance",
                firstResult, secondResult);

        // The internal cache must hold the same reference that getTrustStore() returns
        assertSame("The cached field must match the value returned by getTrustStore()",
                cachedAfterFirstCall, secondResult);
    }
}
