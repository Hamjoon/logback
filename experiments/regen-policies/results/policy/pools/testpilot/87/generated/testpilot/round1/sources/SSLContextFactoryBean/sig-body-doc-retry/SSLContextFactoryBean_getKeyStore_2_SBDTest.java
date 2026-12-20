package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 *
 * The original test tried to stub a private helper method
 * {@code keyStoreFromSystemProperties(String)} which is not possible with plain
 * Mockito.  Instead we inject a mock {@link KeyStoreFactoryBean} directly into
 * the {@link SSLContextFactoryBean} instance via reflection and verify that the
 * cached value is returned on subsequent calls.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Create a real bean instance.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Mock the KeyStoreFactoryBean that the factory method should return.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Inject the mock into the private 'keyStore' field of the bean.
        // The field name is based on the implementation of SSLContextFactoryBean.
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        keyStoreField.set(bean, mockKeyStoreFactoryBean);

        // First call – should return the injected mock.
        KeyStoreFactoryBean firstCall = bean.getKeyStore();
        assertSame("First call should return the injected KeyStoreFactoryBean",
                mockKeyStoreFactoryBean, firstCall);

        // Second call – should return the same cached instance.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();
        assertSame("Second call should return the same cached KeyStoreFactoryBean",
                mockKeyStoreFactoryBean, secondCall);
    }
}
