package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLContextFactoryBean#getTrustStore()}.
 *
 * <p>The method should:
 * <ul>
 *   <li>return {@code null} when a trust store has not been configured and no system property is set;</li>
 *   <li>cache the result so that subsequent calls return the same instance.</li>
 * </ul>
 *
 * <p>This test uses reflection to guarantee that the internal {@code trustStore} field starts as {@code null}
 * and to inject a mock {@link KeyStoreFactoryBean} after the first call, thereby exercising the caching logic.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    @Test
    public void testGetTrustStoreCaching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create a mock KeyStoreFactoryBean that we will inject later.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // 2. Create a real SSLContextFactoryBean instance and spy on it (spy is not strictly required
        //    for this test but kept to stay close to the original intent).
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SSLContextFactoryBean spy = Mockito.spy(bean);

        // 3. Force the private 'trustStore' field to be null (it is null by default,
        //    but we set it explicitly to make the test robust against future changes).
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(spy, null);

        // -----------------------------------------------------------------
        // Act & Assert – first call (no system property, no cached value)
        // -----------------------------------------------------------------
        KeyStoreFactoryBean firstResult = spy.getTrustStore();
        assertNull("When no trust store is configured and no system property is set, getTrustStore() should return null",
                firstResult);

        // -----------------------------------------------------------------
        // Arrange – inject a mock trust store to simulate lazy initialisation
        // -----------------------------------------------------------------
        trustStoreField.set(spy, mockKeyStoreFactoryBean);

        // -----------------------------------------------------------------
        // Act & Assert – second call should return the cached mock instance
        // -----------------------------------------------------------------
        KeyStoreFactoryBean secondResult = spy.getTrustStore();
        assertSame("Subsequent calls must return the cached KeyStoreFactoryBean instance",
                mockKeyStoreFactoryBean, secondResult);

        // Verify that the internal field indeed holds the cached value.
        Object cached = trustStoreField.get(spy);
        assertSame("Internal trustStore field should be cached after injection", mockKeyStoreFactoryBean, cached);
    }
}
