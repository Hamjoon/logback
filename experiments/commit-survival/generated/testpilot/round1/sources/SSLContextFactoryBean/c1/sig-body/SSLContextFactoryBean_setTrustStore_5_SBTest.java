package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SSLContextFactoryBean_setTrustStore_5_SBTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store on the bean
        bean.setTrustStore(mockTrustStore);

        // Assert: the private field 'trustStore' now holds the mock instance
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object actualTrustStore = trustStoreField.get(bean);
        assertSame("The trustStore field should reference the mock instance set via setTrustStore",
                mockTrustStore, actualTrustStore);
    }
}
