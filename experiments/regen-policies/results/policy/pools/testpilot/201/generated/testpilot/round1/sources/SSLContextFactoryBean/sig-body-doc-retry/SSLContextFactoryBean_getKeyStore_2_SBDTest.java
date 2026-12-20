package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SSLContextFactoryBean#getKeyStore()} method.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore() {
        // Arrange: create a mock KeyStoreFactoryBean and inject it via the public setter.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setKeyStore(mockKeyStoreFactoryBean);

        // Act: invoke getKeyStore() for the first time.
        KeyStoreFactoryBean firstCall = bean.getKeyStore();

        // Assert: the returned instance is exactly the mock we supplied.
        assertSame(
                "First call should return the stubbed KeyStoreFactoryBean",
                mockKeyStoreFactoryBean,
                firstCall
        );

        // Act: invoke getKeyStore() a second time – the cached value should be returned.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();

        // Assert: the same instance is returned on subsequent calls (caching behaviour).
        assertSame(
                "Second call should return the same cached KeyStoreFactoryBean",
                mockKeyStoreFactoryBean,
                secondCall
        );
    }
}
