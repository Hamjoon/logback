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
public class SSLContextFactoryBean_setTrustStore_5_STest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store
        sslFactory.setTrustStore(mockTrustStore);

        // Assert: the private field "trustStore" must contain the mock we passed
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object storedValue = trustStoreField.get(sslFactory);
        assertSame("The trustStore field should reference the supplied bean", mockTrustStore, storedValue);

        // Act again: set the trust store to null
        sslFactory.setTrustStore(null);

        // Assert: the field should now be null
        assertNull("The trustStore field should be null after setting null", trustStoreField.get(sslFactory));
    }
}
