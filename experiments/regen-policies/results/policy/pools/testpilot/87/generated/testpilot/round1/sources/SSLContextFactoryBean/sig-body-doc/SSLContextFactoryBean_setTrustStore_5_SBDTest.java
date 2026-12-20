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
public class SSLContextFactoryBean_setTrustStore_5_SBDTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store on the bean
        bean.setTrustStore(mockTrustStore);

        // Assert: the private field "trustStore" now references the mock instance
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object actual = trustStoreField.get(bean);
        assertSame("The trustStore field should be set to the provided mock instance",
                mockTrustStore, actual);
    }
}
