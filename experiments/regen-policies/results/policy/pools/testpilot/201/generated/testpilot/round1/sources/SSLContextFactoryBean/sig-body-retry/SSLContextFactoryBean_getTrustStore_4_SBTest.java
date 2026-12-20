package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 *
 * The method should lazily create a {@link KeyStoreFactoryBean} by delegating to
 * {@code keyStoreFromSystemProperties(JSSE_TRUST_STORE_PROPERTY)} the first time it is called,
 * cache the result, and return the cached instance on subsequent calls.
 *
 * Since {@code keyStoreFromSystemProperties(String)} is private we cannot stub it directly.
 * Instead we verify the lazy‑initialisation and caching behaviour by checking that the
 * returned instance is the same on successive calls and that the internal {@code trustStore}
 * field is populated after the first call.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStore_isLazyAndCached() throws Exception {
        // Arrange ------------------------------------------------------------
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Ensure the private field is null before the first call (sanity check)
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        assertThat(trustStoreField.get(bean), is(nullValue()));

        // Act ----------------------------------------------------------------
        // First call – should trigger the lazy creation.
        KeyStoreFactoryBean firstCallResult = bean.getTrustStore();

        // Second call – should return the cached instance without creating a new one.
        KeyStoreFactoryBean secondCallResult = bean.getTrustStore();

        // Assert ---------------------------------------------------------------
        // The returned object must not be null.
        assertThat(firstCallResult, is(notNullValue()));

        // Both calls must return the exact same instance (caching behaviour).
        assertThat(secondCallResult, is(sameInstance(firstCallResult)));

        // The private field should now hold the same instance.
        Object cachedFieldValue = trustStoreField.get(bean);
        assertThat(cachedFieldValue, is(sameInstance(firstCallResult)));
    }
}
