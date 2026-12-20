package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustStore_5_SDTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store
        sslFactoryBean.setTrustStore(mockTrustStore);

        // Assert: the private field "trustStore" must contain the same instance we passed
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object fieldValue = trustStoreField.get(sslFactoryBean);
        assertThat("trustStore field should reference the mock instance",
                fieldValue, Matchers.sameInstance(mockTrustStore));

        // Act again: set a null trust store
        sslFactoryBean.setTrustStore(null);

        // Assert: the field should now be null
        Object nullFieldValue = trustStoreField.get(sslFactoryBean);
        assertNull("trustStore field should be null after setting null", nullFieldValue);
    }
}
