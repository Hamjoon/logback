package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SSLContextFactoryBean#getKeyStore()} method.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    /**
     * A test‑specific subclass that overrides the protected
     * {@code keyStoreFromSystemProperties} method so we can control the
     * {@link KeyStoreFactoryBean} that is returned when the bean lazily
     * creates its key‑store configuration.
     */
    private static class TestableSSLContextFactoryBean extends SSLContextFactoryBean {
        private final KeyStoreFactoryBean stubKeyStoreFactoryBean;

        TestableSSLContextFactoryBean(KeyStoreFactoryBean stub) {
            this.stubKeyStoreFactoryBean = stub;
        }

        @Override
        protected KeyStoreFactoryBean keyStoreFromSystemProperties(String property) {
            // Return the stub instead of trying to read real system properties.
            return stubKeyStoreFactoryBean;
        }
    }

    @Test
    public void testGetKeyStore() {
        // Arrange: create a mock KeyStoreFactoryBean that will be returned by the overridden method.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Create the testable bean instance.
        TestableSSLContextFactoryBean bean = new TestableSSLContextFactoryBean(mockKeyStoreFactoryBean);

        // Act: invoke getKeyStore() for the first time – it should lazily initialise the field.
        KeyStoreFactoryBean firstCall = bean.getKeyStore();

        // Assert: the returned instance is exactly the mock we supplied.
        assertSame("First call should return the stubbed KeyStoreFactoryBean", mockKeyStoreFactoryBean, firstCall);

        // Act: invoke getKeyStore() a second time – the cached value should be returned.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();

        // Assert: the same instance is returned on subsequent calls (caching behaviour).
        assertSame("Second call should return the same cached KeyStoreFactoryBean", mockKeyStoreFactoryBean, secondCall);
    }
}
