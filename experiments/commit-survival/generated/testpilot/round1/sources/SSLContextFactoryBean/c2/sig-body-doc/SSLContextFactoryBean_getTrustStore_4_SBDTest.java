package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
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
            @Override
            protected KeyStoreFactoryBean keyStoreFromSystemProperties(String propertyName) {
                // The method is supposed to read a system property and build a KeyStoreFactoryBean.
                // For the test we simply return the mock, ensuring no external I/O occurs.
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
