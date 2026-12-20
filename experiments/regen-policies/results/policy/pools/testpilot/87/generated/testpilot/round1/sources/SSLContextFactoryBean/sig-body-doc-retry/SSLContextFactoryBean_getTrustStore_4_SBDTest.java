package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    /**
     * Subclass that overrides the system‑property lookup so we can control the
     * returned {@link KeyStoreFactoryBean} and count how many times the lookup
     * method is invoked.
     */
    private static class TestableSSLContextFactoryBean extends SSLContextFactoryBean {
        private final KeyStoreFactoryBean stub;
        int lookupInvocationCount = 0;

        TestableSSLContextFactoryBean(KeyStoreFactoryBean stub) {
            this.stub = stub;
        }

        /**
         * In the original {@link SSLContextFactoryBean} the method that reads a
         * {@link KeyStoreFactoryBean} from a system property is named
         * {@code keyStoreFromSystemProperty}.  The test overrides this method
         * (instead of the non‑existent {@code keyStoreFromSystemProperties}) to
         * inject a stub and to count invocations.
         */
        @Override
        protected KeyStoreFactoryBean keyStoreFromSystemProperty(String propertyName) {
            lookupInvocationCount++;
            return stub;
        }
    }

    @Test
    public void testGetTrustStore() {
        // Arrange: a mock KeyStoreFactoryBean that will be returned by the overridden method
        KeyStoreFactoryBean mockStore = Mockito.mock(KeyStoreFactoryBean.class);
        TestableSSLContextFactoryBean bean = new TestableSSLContextFactoryBean(mockStore);

        // Act: first call – should trigger the lazy initialization
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Assert: the returned instance is the mock and the lookup was performed once
        assertSame("First call should return the stubbed KeyStoreFactoryBean", mockStore, firstResult);
        assertEquals("keyStoreFromSystemProperty should have been invoked exactly once", 1, bean.lookupInvocationCount);

        // Act: second call – should return the cached instance without invoking the lookup again
        KeyStoreFactoryBean secondResult = bean.getTrustStore();

        // Assert: same instance is returned and no additional lookup occurred
        assertSame("Second call should return the same cached KeyStoreFactoryBean", mockStore, secondResult);
        assertEquals("keyStoreFromSystemProperty should not be invoked again", 1, bean.lookupInvocationCount);
    }
}
