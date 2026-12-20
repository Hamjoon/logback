package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The {@code trustStore} field can be injected via reflection.</li>
 *   <li>A call to {@code getTrustStore()} returns the injected {@link KeyStoreFactoryBean}.</li>
 *   <li>A second call returns the same cached instance.</li>
 * </ul>
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStoreCachingViaReflection() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a mock KeyStoreFactoryBean that we will inject into the bean.
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Create a real SSLContextFactoryBean instance.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Use reflection to set the private 'trustStore' field to our mock.
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(bean, mockTrustStore);

        // Act ----------------------------------------------------------------
        // First call – should return the mock we injected.
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Assert ---------------------------------------------------------------
        // The result must be the mock we supplied.
        assertSame("First call should return the injected mock trust store",
                mockTrustStore, firstResult);

        // Act again ------------------------------------------------------------
        // Second call – should return the same cached instance.
        KeyStoreFactoryBean secondResult = bean.getTrustStore();

        // Assert again ---------------------------------------------------------
        assertSame("Second call should return the same cached trust store",
                mockTrustStore, secondResult);
    }
}
