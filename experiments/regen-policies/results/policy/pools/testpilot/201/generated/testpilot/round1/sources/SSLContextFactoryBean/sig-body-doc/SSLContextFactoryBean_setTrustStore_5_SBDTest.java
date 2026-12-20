package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link SSLContextFactoryBean#setTrustStore(KeyStoreFactoryBean)}.
 * <p>
 * The test verifies that the supplied {@link KeyStoreFactoryBean} instance is
 * stored inside the {@link SSLContextFactoryBean}. Because the field is
 * package‑private in the original Logback source, we access it via reflection
 * to keep the test independent of the bean's public API.
 * </p>
 */
public class SSLContextFactoryBean_setTrustStore_5_SBDTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store
        sslContextFactoryBean.setTrustStore(mockTrustStore);

        // Assert: the internal 'trustStore' field now references the mock instance
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object actualTrustStore = trustStoreField.get(sslContextFactoryBean);

        assertSame("The trustStore field should reference the instance passed to setTrustStore",
                mockTrustStore, actualTrustStore);
    }
}
