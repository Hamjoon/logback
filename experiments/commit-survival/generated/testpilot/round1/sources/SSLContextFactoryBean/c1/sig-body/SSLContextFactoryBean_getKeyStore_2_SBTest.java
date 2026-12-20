package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    @Test
    public void testGetKeyStore() {
        // Create a spy so we can stub the protected helper method.
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Mock the KeyStoreFactoryBean that the factory method should return.
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Stub the protected method that creates the KeyStoreFactoryBean from system properties.
        Mockito.doReturn(mockKeyStore)
               .when(bean)
               .keyStoreFromSystemProperties(Mockito.anyString());

        // First call – should trigger the lazy creation.
        KeyStoreFactoryBean firstCall = bean.getKeyStore();
        assertSame("First call should return the mocked KeyStoreFactoryBean", mockKeyStore, firstCall);

        // Second call – should return the already cached instance without invoking the helper again.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();
        assertSame("Second call should return the same cached instance", mockKeyStore, secondCall);

        // Verify that the protected helper was invoked exactly once.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(Mockito.anyString());
    }
}
