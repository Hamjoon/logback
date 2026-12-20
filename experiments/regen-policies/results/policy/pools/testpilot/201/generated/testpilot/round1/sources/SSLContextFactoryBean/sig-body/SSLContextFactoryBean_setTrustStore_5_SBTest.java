package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class SSLContextFactoryBean_setTrustStore_5_SBTest {

    @Test
    public void testSetTrustStore() throws Exception {
        // Arrange: create the bean under test and a mock trust store
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the trust store on the bean
        bean.setTrustStore(mockTrustStore);

        // Assert: the private field 'trustStore' now references the mock we supplied
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        Object actualTrustStore = trustStoreField.get(bean);
        assertSame("The trustStore field should be set to the supplied KeyStoreFactoryBean instance",
                mockTrustStore, actualTrustStore);
    }
}
