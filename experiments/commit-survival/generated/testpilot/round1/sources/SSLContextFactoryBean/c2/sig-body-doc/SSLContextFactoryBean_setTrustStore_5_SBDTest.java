package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustStore_5_SBDTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set a non‑null trust store
        bean.setTrustStore(mockTrustStore);

        // Assert: the private field "trustStore" should now reference the mock
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object storedValue = trustStoreField.get(bean);
        assertSame("The trustStore field should contain the supplied KeyStoreFactoryBean",
                mockTrustStore, storedValue);

        // Act: set the trust store to null
        bean.setTrustStore(null);

        // Assert: the private field should now be null
        Object storedAfterNull = trustStoreField.get(bean);
        assertNull("The trustStore field should be null after setting null", storedAfterNull);
    }
}
