package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    /**
     * This test verifies the lazy‑caching behaviour of {@link SSLContextFactoryBean#getKeyStore()}.
     * Because the helper method {@code keyStoreFromSystemProperties(String)} and the constant
     * {@code JSSE_KEY_STORE_PROPERTY} are private, we cannot stub or reference them directly.
     * Instead we use reflection to inject a mock {@link KeyStoreFactoryBean} into the
     * {@code SSLContextFactoryBean} instance and then assert that the same instance is returned
     * on subsequent calls.
     */
    @Test
    public void testGetKeyStoreCachingViaReflection() throws Exception {
        // Create the bean under test.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Prepare a mock KeyStoreFactoryBean that we will inject.
        KeyStoreFactoryBean mockedKeyStore = org.mockito.Mockito.mock(KeyStoreFactoryBean.class);

        // --------------------------------------------------------------------
        // Use reflection to access the private field that holds the cached key store.
        // The field name in the original Logback source is "keyStore".
        // --------------------------------------------------------------------
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);

        // Ensure the field is initially null (lazy initialisation).
        assertNull("keyStore field should be null before first use", keyStoreField.get(bean));

        // Inject our mock into the private field.
        keyStoreField.set(bean, mockedKeyStore);

        // --------------------------------------------------------------------
        // First call – should return the injected mock without invoking any
        // private helper method.
        // --------------------------------------------------------------------
        KeyStoreFactoryBean firstResult = bean.getKeyStore();
        assertThat("First call should return the injected mock",
                firstResult, is(sameInstance(mockedKeyStore)));

        // --------------------------------------------------------------------
        // Second call – should return the same cached instance.
        // --------------------------------------------------------------------
        KeyStoreFactoryBean secondResult = bean.getKeyStore();
        assertThat("Second call should return the same cached instance",
                secondResult, is(sameInstance(mockedKeyStore)));

        // Verify that the private field still holds the mock (i.e. caching worked).
        assertThat("Private field should still contain the mock",
                keyStoreField.get(bean), is(sameInstance(mockedKeyStore)));
    }
}
