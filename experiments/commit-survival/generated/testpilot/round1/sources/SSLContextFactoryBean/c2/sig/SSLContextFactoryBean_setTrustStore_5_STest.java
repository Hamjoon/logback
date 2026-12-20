package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code setTrustStore(KeyStoreFactoryBean)} method of {@link SSLContextFactoryBean}.
 * The method is expected to store the supplied {@link KeyStoreFactoryBean} in the private
 * {@code trustStore} field.
 */
public class SSLContextFactoryBean_setTrustStore_5_STest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = org.mockito.Mockito.mock(KeyStoreFactoryBean.class);

        // Act: invoke the method under test
        sslContextFactoryBean.setTrustStore(mockTrustStore);

        // Assert: the private field "trustStore" now references the mock we passed
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object actualTrustStore = trustStoreField.get(sslContextFactoryBean);

        assertSame("The trustStore field should contain the exact instance passed to setTrustStore",
                mockTrustStore, actualTrustStore);
    }
}
