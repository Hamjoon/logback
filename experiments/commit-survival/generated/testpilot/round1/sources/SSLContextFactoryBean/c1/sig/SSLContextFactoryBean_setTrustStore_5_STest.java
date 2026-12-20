package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustStore_5_STest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create a mock KeyStoreFactoryBean and the bean under test
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set the trust store
        bean.setTrustStore(mockTrustStore);

        // Assert: the internal field "trustStore" must now reference the mock instance.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            // If a getter is present, use it – this is the cleanest verification.
            assertSame("Getter should return the same instance that was set",
                    mockTrustStore, bean.getTrustStore());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
            trustStoreField.setAccessible(true);
            Object fieldValue = trustStoreField.get(bean);
            assertSame("Private field 'trustStore' should be set to the mock instance",
                    mockTrustStore, fieldValue);
        }
    }
}
