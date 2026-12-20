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
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act – set a non‑null trust store
        bean.setTrustStore(mockTrustStore);

        // Assert – the private field "trustStore" should now reference the mock
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object fieldValue = trustStoreField.get(bean);
        assertSame("trustStore field should contain the mock instance after setTrustStore", mockTrustStore, fieldValue);

        // Act – set a null trust store
        bean.setTrustStore(null);

        // Assert – the field should now be null
        Object nullFieldValue = trustStoreField.get(bean);
        assertNull("trustStore field should be null after setting null", nullFieldValue);
    }
}
