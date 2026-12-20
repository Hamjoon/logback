package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 *
 * The method should lazily create a {@link KeyStoreFactoryBean} by delegating to
 * {@code keyStoreFromSystemProperties(JSSE_TRUST_STORE_PROPERTY)} the first time it is called,
 * cache the result, and return the cached instance on subsequent calls.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStore() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a mock KeyStoreFactoryBean that will be returned by the protected helper.
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Spy the bean so we can stub the protected method keyStoreFromSystemProperties.
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Stub the protected method to return our mock regardless of the property name.
        Mockito.doReturn(mockTrustStore)
               .when(bean)
               .keyStoreFromSystemProperties(Mockito.anyString());

        // Act ----------------------------------------------------------------
        // First call – should trigger the lazy creation.
        KeyStoreFactoryBean firstCallResult = bean.getTrustStore();

        // Second call – should return the cached instance without invoking the helper again.
        KeyStoreFactoryBean secondCallResult = bean.getTrustStore();

        // Assert ---------------------------------------------------------------
        // The returned object must be the mock we supplied.
        assertThat(firstCallResult, is(sameInstance(mockTrustStore)));

        // The second call must return the exact same instance (caching behaviour).
        assertThat(secondCallResult, is(sameInstance(mockTrustStore)));

        // Verify that the protected helper was invoked exactly once.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(Mockito.anyString());
    }
}
