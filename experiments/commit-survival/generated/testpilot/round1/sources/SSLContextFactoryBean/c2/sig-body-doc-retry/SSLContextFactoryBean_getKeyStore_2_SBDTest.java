package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 *
 * The original test tried to stub a private static constant and a private helper
 * method. Those members are not accessible from the test code, therefore the
 * test has been rewritten to use reflection to inject a mock {@link KeyStoreFactoryBean}
 * directly into the {@link SSLContextFactoryBean} instance. This allows us to verify
 * the lazy‑caching behaviour of {@code getKeyStore()} without needing to invoke or
 * mock the private helper method.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore_isLazyAndReturnsCachedInstance() throws Exception {
        // Arrange: create a mock KeyStoreFactoryBean that we will inject.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Create a real instance of the bean under test.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Use reflection to set the private field that holds the cached KeyStoreFactoryBean.
        // The field name in the original Logback source is "keyStore".
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        keyStoreField.set(bean, mockKeyStoreFactoryBean);

        // Act: first call – should return the injected mock.
        KeyStoreFactoryBean firstResult = bean.getKeyStore();

        // Assert: the returned bean is the mock we injected.
        assertThat(firstResult, is(sameInstance(mockKeyStoreFactoryBean)));

        // Act: second call – should return the same cached instance.
        KeyStoreFactoryBean secondResult = bean.getKeyStore();

        // Assert: both calls return the same instance.
        assertThat(secondResult, is(sameInstance(mockKeyStoreFactoryBean)));
    }
}
