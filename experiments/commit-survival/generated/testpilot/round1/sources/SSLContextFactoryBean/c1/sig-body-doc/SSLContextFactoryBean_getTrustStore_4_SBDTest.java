package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLContextFactoryBean#getTrustStore()}.
 *
 * <p>The method should:
 * <ul>
 *   <li>return {@code null} when a trust store has not been configured and no system property is set;</li>
 *   <li>obtain a {@link KeyStoreFactoryBean} from {@code keyStoreFromSystemProperties} the first time it is called
 *       when {@code trustStore} is {@code null};</li>
 *   <li>cache the result so that subsequent calls do not invoke {@code keyStoreFromSystemProperties} again.</li>
 * </ul>
 *
 * <p>This test uses a Mockito spy to stub the protected {@code keyStoreFromSystemProperties} method
 * and reflection to guarantee that the internal {@code trustStore} field starts as {@code null}.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    @Test
    public void testGetTrustStore() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create a mock KeyStoreFactoryBean that will be returned by the stub.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // 2. Create a real SSLContextFactoryBean instance and spy on it.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SSLContextFactoryBean spy = Mockito.spy(bean);

        // 3. Force the private 'trustStore' field to be null (it is null by default,
        //    but we set it explicitly to make the test robust against future changes).
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(spy, null);

        // 4. Stub the protected method that reads the system property.
        //    The constant name used inside SSLContextFactoryBean is
        //    "javax.net.ssl.trustStore" (exposed as JSSE_TRUST_STORE_PROPERTY).
        Mockito.doReturn(mockKeyStoreFactoryBean)
               .when(spy)
               .keyStoreFromSystemProperties(eq("javax.net.ssl.trustStore"));

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        // First call – should trigger the stubbed method.
        KeyStoreFactoryBean firstResult = spy.getTrustStore();

        // Second call – should return the cached instance without invoking the stub again.
        KeyStoreFactoryBean secondResult = spy.getTrustStore();

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The returned objects must be the mock we prepared.
        assertSame("First call should return the stubbed KeyStoreFactoryBean", mockKeyStoreFactoryBean, firstResult);
        assertSame("Second call should return the same cached instance", mockKeyStoreFactoryBean, secondResult);

        // Verify that the protected helper was called exactly once.
        Mockito.verify(spy, Mockito.times(1))
               .keyStoreFromSystemProperties(eq("javax.net.ssl.trustStore"));

        // Additionally, ensure that the internal field now holds the cached value.
        Object cached = trustStoreField.get(spy);
        assertSame("Internal trustStore field should be cached after first call", mockKeyStoreFactoryBean, cached);
    }
}
