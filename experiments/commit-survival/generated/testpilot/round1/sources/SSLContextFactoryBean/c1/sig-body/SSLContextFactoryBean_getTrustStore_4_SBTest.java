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
 * The test verifies that:
 * <ul>
 *   <li>When the {@code trustStore} field is {@code null}, the method
 *       {@code keyStoreFromSystemProperties} is invoked exactly once with the
 *       {@code JSSE_TRUST_STORE_PROPERTY} constant.</li>
 *   <li>The returned {@link KeyStoreFactoryBean} instance is the one produced by
 *       {@code keyStoreFromSystemProperties}.</li>
 *   <li>A second call to {@code getTrustStore()} returns the cached instance and
 *       does not trigger another call to {@code keyStoreFromSystemProperties}.</li>
 * </ul>
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStore() {
        // Arrange ------------------------------------------------------------
        // Create a mock KeyStoreFactoryBean that will be returned by the
        // protected keyStoreFromSystemProperties method.
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Spy on a real SSLContextFactoryBean instance so we can stub the
        // protected method while preserving the rest of the behaviour.
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Stub the protected method to return our mock when the expected
        // property name is used.
        Mockito.doReturn(mockTrustStore)
               .when(bean)
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_TRUST_STORE_PROPERTY);

        // Act ----------------------------------------------------------------
        // First call – should trigger the stubbed method.
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Assert ---------------------------------------------------------------
        // The result must be the mock we supplied.
        assertSame("First call should return the mock trust store", mockTrustStore, firstResult);

        // Verify that the protected method was called exactly once with the
        // correct property name.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_TRUST_STORE_PROPERTY);

        // Act again ------------------------------------------------------------
        // Second call – should return the cached instance without invoking the
        // protected method again.
        KeyStoreFactoryBean secondResult = bean.getTrustStore();

        // Assert again ---------------------------------------------------------
        assertSame("Second call should return the same cached trust store", mockTrustStore, secondResult);

        // Verify no additional invocations.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_TRUST_STORE_PROPERTY);
    }
}
