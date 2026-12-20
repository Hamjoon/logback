package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLContextFactoryBean#getTrustStore()}.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    @Test
    public void testGetTrustStore() {
        // Arrange: a mock KeyStoreFactoryBean that will be returned by the overridden helper method.
        final KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // A concrete subclass that overrides the protected helper used for lazy loading.
        class TestableSSLContextFactoryBean extends SSLContextFactoryBean {
            /**
             * The original {@code SSLContextFactoryBean} defines a helper method that reads a
             * system property and creates a {@link KeyStoreFactoryBean}.  In the current
             * Logback version the method is called {@code keyStoreFromSystemProperty}
             * (singular).  Overriding it allows us to inject a mock without touching the
             * file‑system.
             */
            @Override
            protected KeyStoreFactoryBean keyStoreFromSystemProperty(String propertyName) {
                // For the purpose of the test we simply return the mock, ensuring no external I/O.
                return mockTrustStore;
            }
        }

        // Act: create the bean and invoke getTrustStore() twice.
        TestableSSLContextFactoryBean bean = new TestableSSLContextFactoryBean();

        // First call – should trigger the lazy initialisation.
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Assert: the returned instance is the mock we supplied.
        assertThat(firstResult, Matchers.sameInstance(mockTrustStore));

        // Second call – should return the cached instance without invoking the helper again.
        KeyStoreFactoryBean secondResult = bean.getTrustStore();
        assertThat(secondResult, Matchers.sameInstance(mockTrustStore));
    }
}
